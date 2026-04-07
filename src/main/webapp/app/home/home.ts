/* eslint-disable @typescript-eslint/member-ordering */
import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { HttpResponse } from '@angular/common/http';

import { TranslateModule } from '@ngx-translate/core';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap'; // Importado para los modales
import dayjs from 'dayjs/esm';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';

import { CursoService } from 'app/entities/curso/service/curso.service';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { EntregaService } from 'app/entities/entrega/service/entrega.service';
import { TemaService } from 'app/entities/tema/service/tema.service';
import { ICurso } from 'app/entities/curso/curso.model';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { IEntrega } from 'app/entities/entrega/entrega.model';
import { UserManagementService } from 'app/entities/admin/user-management/service/user-management.service';

// Importamos los componentes de los modales
import { UserManagementUpdate } from 'app/entities/admin/user-management/update/user-management-update';
import { CursoUpdate } from 'app/entities/curso/update/curso-update';

@Component({
  selector: 'jhi-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  standalone: true,
  imports: [CommonModule, TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule, FormatMediumDatetimePipe],
})
export default class Home implements OnInit {
  public readonly account = inject(AccountService).account;

  private readonly router = inject(Router);
  private readonly modalService = inject(NgbModal); // Inyectado
  private readonly accountService = inject(AccountService);
  private readonly cursoService = inject(CursoService);
  private readonly tareaService = inject(TareaService);
  private readonly entregaService = inject(EntregaService);
  private readonly temaService = inject(TemaService);
  private readonly userManagementService = inject(UserManagementService);

  readonly isLoading = signal(true);

  readonly misCursosAlumno = signal<ICurso[]>([]);
  readonly tareasPendientes = signal<ITarea[]>([]);
  readonly ultimasNotas = signal<IEntrega[]>([]);

  readonly misCursosProfesor = signal<ICurso[]>([]);
  readonly entregasParaCorregir = signal<IEntrega[]>([]);

  readonly totalUsuarios = signal<number>(0);
  readonly totalCursos = signal<number>(0);
  readonly totalProfesores = signal<number>(0);
  readonly alertasCursosSinProfe = signal<ICurso[]>([]);
  readonly recientesUsuarios = signal<any[]>([]);
  readonly alertasUsuariosSinRol = signal<any[]>([]);

  ngOnInit(): void {
    this.accountService.identity().subscribe(account => {
      if (!account) {
        this.router.navigate(['/login']);
        return;
      }
      this.cargarDatosDashboard();
    });
  }

  /**
   * Abre el modal de creación de usuario directamente desde las acciones rápidas
   */
  openUpdateModal(): void {
    const modalRef = this.modalService.open(UserManagementUpdate, {
      size: 'lg',
      backdrop: 'static',
      centered: true,
    });

    // Al cerrar el modal, si se guardó, refrescamos los contadores de Admin
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        this.cargarDatosAdmin();
      }
    });
  }

  /**
   * Abre el modal de creación de curso desde las acciones rápidas
   */
  openNuevoCursoModal(): void {
    const modalRef = this.modalService.open(CursoUpdate, {
      size: 'lg',
      backdrop: 'static',
      centered: true,
    });

    // Al cerrar el modal, si se guardó, refrescamos la lista de cursos del dashboard
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        this.cargarDatosAdmin();
      }
    });
  }

  private cargarDatosDashboard(): void {
    this.isLoading.set(true);

    if (this.isAdmin()) {
      this.cargarDatosAdmin();
    } else if (this.isProfesor()) {
      this.cargarDatosProfesor();
    } else if (this.isAlumno()) {
      this.cargarDatosAlumno();
    }
  }

  private cargarDatosAdmin(): void {
    this.cursoService.query({ size: 1000, eagerload: true }).subscribe((res: HttpResponse<ICurso[]>) => {
      const cursos = res.body ?? [];
      this.totalCursos.set(cursos.length);
      this.alertasCursosSinProfe.set(cursos.filter(c => !c.profesor));
    });

    this.userManagementService.query({ page: 0, size: 1000, sort: ['id,desc'] } as any).subscribe((res: HttpResponse<any[]>) => {
      const usuarios = res.body ?? [];
      this.totalUsuarios.set(usuarios.length);
      this.totalProfesores.set(usuarios.filter(u => u.authorities?.includes('ROLE_PROFESOR')).length);
      this.recientesUsuarios.set(usuarios.sort((a, b) => (b.id as number) - (a.id as number)).slice(0, 5));
      this.alertasUsuariosSinRol.set(usuarios.filter(u => !u.authorities || u.authorities.length === 0));
      this.isLoading.set(false);
    });
  }

  private cargarDatosAlumno(): void {
    this.cursoService.getMiMochila({ size: 100, sort: ['id,desc'] }).subscribe({
      next: resCursos => {
        const misCursos = resCursos.body ?? [];
        this.misCursosAlumno.set(misCursos.slice(0, 3));
        const misCursosIds = misCursos.map(c => c.id);

        if (misCursosIds.length === 0) {
          this.isLoading.set(false);
          return;
        }

        this.temaService.query({ size: 500 }).subscribe({
          next: resTemas => {
            const todosLosTemas = resTemas.body ?? [];
            const misTemasIds = todosLosTemas.filter(tema => tema.curso && misCursosIds.includes(tema.curso.id)).map(tema => tema.id);

            this.tareaService.query({ size: 100, sort: ['fechaLimite,asc'], eagerload: true }).subscribe({
              next: resTareas => {
                const todasLasTareas = resTareas.body ?? [];
                const haceDosSemanas = dayjs().subtract(14, 'day');

                const tareasActivas = todasLasTareas.filter(
                  t => t.fechaLimite && dayjs(t.fechaLimite).isAfter(haceDosSemanas) && t.tema && misTemasIds.includes(t.tema.id),
                );

                this.entregaService.query({ eagerload: true, size: 200 }).subscribe({
                  next: resEntregas => {
                    const entregasTotales = resEntregas.body ?? [];
                    const miLogin = this.account()?.login;
                    const misEntregas = entregasTotales.filter(e => e.alumno?.login === miLogin);

                    const tareasSinEntregar = tareasActivas.filter(tarea => !misEntregas.some(entrega => entrega.tarea?.id === tarea.id));
                    this.tareasPendientes.set(tareasSinEntregar.slice(0, 5));
                  },
                });
              },
            });
          },
        });
      },
    });

    this.entregaService.query({ 'estado.equals': 'CALIFICADO', size: 3, sort: ['fechaEntrega,desc'] }).subscribe({
      next: res => {
        this.ultimasNotas.set(res.body ?? []);
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false),
    });
  }

  private cargarDatosProfesor(): void {
    this.cursoService.queryMisCursos({ size: 4, sort: ['id,desc'] }).subscribe({
      next: (res: HttpResponse<ICurso[]>) => this.misCursosProfesor.set(res.body ?? []),
    });

    this.entregaService.query({ 'estado.equals': 'ENTREGADO', eagerload: true, size: 5, sort: ['fechaEntrega,asc'] }).subscribe({
      next: (res: HttpResponse<IEntrega[]>) => {
        this.entregasParaCorregir.set(res.body ?? []);
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false),
    });
  }

  esRetrasada(fechaLimite: any): boolean {
    if (!fechaLimite) return false;
    return dayjs(fechaLimite).isBefore(dayjs());
  }

  login(): void {
    this.router.navigate(['/login']);
  }

  isAdmin(): boolean {
    return this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
  }

  isProfesor(): boolean {
    return this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);
  }

  isAlumno(): boolean {
    return !this.accountService.hasAnyAuthority(['ROLE_ADMIN', 'ROLE_PROFESOR']);
  }
}
