/* eslint-disable @typescript-eslint/member-ordering */
import { Component, OnInit, inject, ChangeDetectorRef, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import dayjs from 'dayjs/esm';

import { FullCalendarModule } from '@fullcalendar/angular';
import { CalendarOptions } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import esLocale from '@fullcalendar/core/locales/es';
import enLocale from '@fullcalendar/core/locales/en-gb';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { TranslateDirective } from 'app/shared/language';
import { AccountService } from 'app/core/auth/account.service';
import { EntregaService } from 'app/entities/entrega/service/entrega.service';

type EstadoTareaCalendario = 'ENTREGADA' | 'PENDIENTE' | 'RETRASADA';
type FiltroCalendario = 'TODAS' | EstadoTareaCalendario;

interface PaletaEstado {
  bg: string;
  border: string;
  text: string;
  emoji: string;
}

@Component({
  selector: 'jhi-calendario',
  templateUrl: './calendario.html',
  styleUrl: './calendario.scss',
  standalone: true,
  imports: [CommonModule, FullCalendarModule, FontAwesomeModule, TranslateModule, TranslateDirective],
})
export class Calendario implements OnInit {
  private readonly translateService = inject(TranslateService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);
  private readonly entregaService = inject(EntregaService);

  readonly esAlumno = signal(false);
  readonly cargando = signal(true);
  readonly filtroActivo = signal<FiltroCalendario>('TODAS');

  // Buffer con TODOS los eventos cargados (sin filtrar). Cuando el usuario
  // pulsa un chip de la leyenda, calculamos qué subconjunto pintar.
  private todosLosEventos: any[] = [];

  // Paleta visual de cada estado (para la vista de alumno).
  private readonly paleta: Record<EstadoTareaCalendario, PaletaEstado> = {
    ENTREGADA: { bg: '#28a745', border: '#1e7e34', text: '#ffffff', emoji: '✅' },
    PENDIENTE: { bg: '#fd7e14', border: '#c8580c', text: '#ffffff', emoji: '⏳' },
    RETRASADA: { bg: '#dc3545', border: '#a71d2a', text: '#ffffff', emoji: '⚠️' },
  };

  // Color único para la vista de profesor: tono morado del hero, sin emoji.
  private readonly paletaProfesor: PaletaEstado = {
    bg: '#667eea',
    border: '#5568d3',
    text: '#ffffff',
    emoji: '',
  };

  calendarOptions: CalendarOptions = {
    plugins: [dayGridPlugin, interactionPlugin],
    initialView: 'dayGridMonth',
    locale: this.translateService.currentLang === 'es' ? esLocale : enLocale,
    headerToolbar: {
      left: 'prev,next today',
      center: 'title',
      right: 'dayGridMonth,dayGridWeek',
    },
    buttonText: {
      today: this.translateService.instant('campusVirtualMelitApp.calendario.views.today'),
      month: this.translateService.instant('campusVirtualMelitApp.calendario.views.month'),
      week: this.translateService.instant('campusVirtualMelitApp.calendario.views.week'),
    },
    events: [],
    eventClick: this.irADetalleTarea.bind(this),
    height: 'auto',
    fixedWeekCount: false,
    dayMaxEvents: 3,
    eventDisplay: 'block',
  };

  ngOnInit(): void {
    this.esAlumno.set(!this.accountService.hasAnyAuthority(['ROLE_ADMIN', 'ROLE_PROFESOR']));
    this.loadEvents();
  }

  loadEvents(): void {
    this.cargando.set(true);

    const tareasUrl = this.applicationConfigService.getEndpointFor('api/tareas/mis-tareas-calendario');
    const tareas$ = this.http.get<any[]>(tareasUrl);

    if (this.esAlumno()) {
      // Alumno: necesitamos sus entregas para diferenciar entregada/pendiente/retrasada
      forkJoin({
        tareas: tareas$,
        entregas: this.entregaService.queryMisEntregas({ size: 500 }),
      }).subscribe({
        next: ({ tareas, entregas }) => {
          const misEntregasPorTarea = new Map<number, any>();
          for (const e of entregas.body ?? []) {
            if (e.tarea?.id != null) misEntregasPorTarea.set(e.tarea.id, e);
          }
          this.construirEventosAlumno(tareas, misEntregasPorTarea);
        },
        error: () => this.onError(),
      });
    } else {
      // Profesor / Admin: sin entregas, sin distinción de estado, color único.
      tareas$.subscribe({
        next: tareas => this.construirEventosProfesor(tareas),
        error: () => this.onError(),
      });
    }
  }

  private construirEventosAlumno(tareas: any[], misEntregasPorTarea: Map<number, any>): void {
    const ahora = dayjs();

    this.todosLosEventos = tareas
      .filter(t => t.fechaLimite)
      .map(t => {
        const entrega = misEntregasPorTarea.get(t.id);
        let estado: EstadoTareaCalendario;
        if (entrega) {
          estado = 'ENTREGADA';
        } else if (dayjs(t.fechaLimite).isBefore(ahora)) {
          estado = 'RETRASADA';
        } else {
          estado = 'PENDIENTE';
        }

        const colores = this.paleta[estado];
        const titulo = t.titulo ?? this.translateService.instant('campusVirtualMelitApp.calendario.taskDefault');

        return {
          id: String(t.id),
          title: `${colores.emoji} ${titulo}`,
          start: typeof t.fechaLimite === 'string' ? t.fechaLimite.substring(0, 10) : t.fechaLimite,
          allDay: true,
          backgroundColor: colores.bg,
          borderColor: colores.border,
          textColor: colores.text,
          classNames: [`evento-${estado.toLowerCase()}`],
          extendedProps: { estado },
        };
      });

    this.aplicarFiltro(this.filtroActivo());
  }

  private construirEventosProfesor(tareas: any[]): void {
    const colores = this.paletaProfesor;

    this.todosLosEventos = tareas
      .filter(t => t.fechaLimite)
      .map(t => {
        const titulo = t.titulo ?? this.translateService.instant('campusVirtualMelitApp.calendario.taskDefault');
        return {
          id: String(t.id),
          title: titulo,
          start: typeof t.fechaLimite === 'string' ? t.fechaLimite.substring(0, 10) : t.fechaLimite,
          allDay: true,
          backgroundColor: colores.bg,
          borderColor: colores.border,
          textColor: colores.text,
          classNames: ['evento-profesor'],
          extendedProps: {},
        };
      });

    // El profesor no tiene chips, así que siempre se muestran todas.
    this.calendarOptions = { ...this.calendarOptions, events: this.todosLosEventos };
    this.cargando.set(false);
    this.cdr.detectChanges();
  }

  /** Aplica un filtro a la lista de eventos y refresca el calendario. */
  aplicarFiltro(filtro: FiltroCalendario): void {
    this.filtroActivo.set(filtro);
    const eventosVisibles =
      filtro === 'TODAS' ? this.todosLosEventos : this.todosLosEventos.filter(e => e.extendedProps?.estado === filtro);

    this.calendarOptions = { ...this.calendarOptions, events: eventosVisibles };
    this.cargando.set(false);
    this.cdr.detectChanges();
  }

  private onError(): void {
    this.cargando.set(false);
    // eslint-disable-next-line no-alert
    alert(this.translateService.instant('campusVirtualMelitApp.calendario.errorLoading'));
  }

  irADetalleTarea(info: any): void {
    const tareaId = info.event.id;
    this.router.navigate(['/tarea', tareaId, 'view']);
  }
}
