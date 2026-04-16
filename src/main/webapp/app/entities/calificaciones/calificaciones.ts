/* eslint-disable @typescript-eslint/no-unnecessary-condition */
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import dayjs from 'dayjs/esm';

import { AccountService } from 'app/core/auth/account.service';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';

export interface ICalificacionTarea {
  tareaId?: number;
  tituloTarea: string;
  nota: number | null;
  estado: string;
  fechaEntrega: dayjs.Dayjs | string | null;
}

export interface ICalificacionCurso {
  cursoId: number;
  nombreCurso: string;
  nombreAlumno?: string;
  tareas: ICalificacionTarea[];
  notaMedia: number;
}

// Paleta rotativa para el acento de cada tarjeta de curso
const CURSO_ACCENTS = ['#0d6efd', '#8b5cf6', '#ec4899', '#10b981', '#f59e0b', '#06b6d4', '#ef4444', '#6366f1'];

@Component({
  selector: 'jhi-calificaciones',
  templateUrl: './calificaciones.html',
  styleUrls: ['./calificaciones.scss'],
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    TranslateDirective,
    TranslateModule,
    FormatMediumDatetimePipe,
  ],
})
export class Calificaciones implements OnInit {
  readonly currentView = signal<'CURSOS' | 'ALUMNOS' | 'NOTAS'>('CURSOS');
  readonly cursos = signal<any[]>([]);
  readonly cursoSeleccionado = signal<any>(null);

  readonly notasAlumno = signal<ICalificacionCurso | null>(null);
  readonly listaNotasProfesor = signal<ICalificacionCurso[]>([]);
  readonly alumnoDetalle = signal<ICalificacionCurso | null>(null);

  /** Recuento aprobadas / suspensas / pendientes del boletín actual */
  readonly statsNotas = computed(() => {
    const data = this.alumnoDetalle() || this.notasAlumno();
    const tareas = data?.tareas ?? [];
    let aprobadas = 0;
    let suspensas = 0;
    let pendientes = 0;
    for (const t of tareas) {
      if (t.nota === null || t.nota === undefined) pendientes++;
      else if (t.nota >= 5) aprobadas++;
      else suspensas++;
    }
    return { aprobadas, suspensas, pendientes };
  });

  protected readonly http = inject(HttpClient);
  protected readonly router = inject(Router);
  protected readonly accountService = inject(AccountService);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    const esProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);
    const esAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
    const esAlumno = this.accountService.hasAnyAuthority(['ROLE_USER']) && !esProfe && !esAdmin;

    const endpoint = esAlumno ? 'api/cursos/mi-mochila' : 'api/cursos';
    const url = this.applicationConfigService.getEndpointFor(endpoint);

    const options = { page: 0, size: 200, sort: ['id,asc'] };

    this.http.get<any[]>(url, { params: options }).subscribe({
      next: res => {
        this.accountService.identity().subscribe(user => {
          const miLogin = user?.login;

          if (esAdmin) {
            this.cursos.set(res);
          } else if (esProfe) {
            const misCursosProfe = res.filter(c => c.profesor?.login === miLogin || c.usuario?.login === miLogin);
            this.cursos.set(misCursosProfe);
          } else if (esAlumno) {
            this.cursos.set(res);
          }
        });
      },
      error: err => console.error('Error cargando datos:', err),
    });
  }

  seleccionarCurso(curso: any): void {
    this.cursoSeleccionado.set(curso);

    if (this.isProfesor()) {
      const url = this.applicationConfigService.getEndpointFor(`api/calificaciones/profesor/curso/${curso.id}`);
      this.http.get<ICalificacionCurso[]>(url).subscribe(res => {
        this.listaNotasProfesor.set(res);
        this.currentView.set('ALUMNOS');
      });
    } else {
      const url = this.applicationConfigService.getEndpointFor(`api/calificaciones/alumno/curso/${curso.id}`);
      this.http.get<ICalificacionCurso>(url).subscribe(res => {
        this.notasAlumno.set(res);
        this.currentView.set('NOTAS');
      });
    }
  }

  verDetalleAlumno(boletin: ICalificacionCurso): void {
    this.alumnoDetalle.set(boletin);
    this.currentView.set('NOTAS');
  }

  volver(): void {
    if (this.currentView() === 'NOTAS' && this.isProfesor()) {
      this.currentView.set('ALUMNOS');
    } else {
      this.currentView.set('CURSOS');
    }
  }

  isProfesor(): boolean {
    return this.accountService.hasAnyAuthority(['ROLE_PROFESOR', 'ROLE_ADMIN']);
  }

  // ================= HELPERS de presentación =================

  /** Inicial en mayúscula para el avatar del alumno */
  inicialDe(nombre: string | null | undefined): string {
    if (!nombre) return '?';
    return nombre.trim().charAt(0).toUpperCase();
  }

  /** Color de acento rotativo para cada tarjeta de curso */
  cursoAccent(i: number): string {
    return CURSO_ACCENTS[i % CURSO_ACCENTS.length];
  }

  /** Texto descriptivo para la nota media (en el hero) */
  calificacionTexto(media: number): string {
    if (media >= 9) return 'Sobresaliente';
    if (media >= 7) return 'Notable';
    if (media >= 6) return 'Bien';
    if (media >= 5) return 'Suficiente';
    return 'Insuficiente';
  }
}

export default Calificaciones;
