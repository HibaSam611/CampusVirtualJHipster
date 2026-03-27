/* eslint-disable no-console */
/* eslint-disable @typescript-eslint/prefer-nullish-coalescing */
/* eslint-disable @typescript-eslint/no-unsafe-return */
/* eslint-disable @typescript-eslint/member-ordering */
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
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

@Component({
  selector: 'jhi-calificaciones',
  templateUrl: './calificaciones.html',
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

    // Si es alumno usamos el nuevo endpoint, si no, el de cursos
    const endpoint = esAlumno ? 'api/cursos/mi-mochila' : 'api/cursos';
    const url = this.applicationConfigService.getEndpointFor(endpoint);

    const options = {
      page: 0,
      size: 200,
      sort: ['id,asc'],
    };

    this.http.get<any[]>(url, { params: options }).subscribe({
      next: res => {
        this.accountService.identity().subscribe(user => {
          const miLogin = user?.login;

          if (esAdmin) {
            this.cursos.set(res);
          } else if (esProfe) {
            // Filtramos cursos donde yo soy el profesor
            const misCursosProfe = res.filter(curso => curso.profesor?.login === miLogin || curso.usuario?.login === miLogin);
            this.cursos.set(misCursosProfe);
          } else if (esAlumno) {
            // En mi-mochila normalmente ya vienen solo TUS cursos,
            // pero si viniera la lista de matrículas, mapeamos para sacar el curso
            // Asumiendo que res es una lista de Cursos. Si es lista de Matrículas, usa:
            // res.map(m => m.curso)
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
}
export default Calificaciones;
