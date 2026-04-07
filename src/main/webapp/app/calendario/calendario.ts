import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { FullCalendarModule } from '@fullcalendar/angular';
import { CalendarOptions } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import esLocale from '@fullcalendar/core/locales/es';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { TranslateDirective } from 'app/shared/language';
import enLocale from '@fullcalendar/core/locales/en-gb';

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
  };

  ngOnInit(): void {
    this.loadEvents();
  }

  loadEvents(): void {
    const url = this.applicationConfigService.getEndpointFor('api/tareas/mis-tareas-calendario');

    this.http.get<any[]>(url).subscribe({
      next: tareas => {
        const eventos = tareas
          .filter(t => t.fechaLimite)
          .map(t => ({
            id: t.id,
            title: t.titulo ?? this.translateService.instant('campusVirtualMelitApp.calendario.taskDefault'),
            date: typeof t.fechaLimite === 'string' ? t.fechaLimite.substring(0, 10) : t.fechaLimite,
            backgroundColor: '#1a73e8',
            borderColor: '#0d47a1',
            textColor: '#fff',
          }));

        this.calendarOptions = { ...this.calendarOptions, events: eventos };
        this.cdr.detectChanges();
      },
      error: () => {
        // eslint-disable-next-line no-alert
        alert(this.translateService.instant('campusVirtualMelitApp.calendario.errorLoading'));
      },
    });
  }

  irADetalleTarea(info: any): void {
    const tareaId = info.event.id;
    // Asumiendo que la ruta es /tema/:temaId/view y necesitas el ID del tema,
    // o tienes una ruta directa para tareas. Ajusta según tu routing:
    this.router.navigate(['/tarea', tareaId, 'view']);
  }
}
