/* eslint-disable @typescript-eslint/prefer-nullish-coalescing */
/* eslint-disable @typescript-eslint/no-unnecessary-condition */
/* eslint-disable @typescript-eslint/member-ordering */
import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { HttpResponse } from '@angular/common/http';

import { TranslateModule } from '@ngx-translate/core';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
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
  private readonly modalService = inject(NgbModal);
  private readonly accountService = inject(AccountService);
  private readonly cursoService = inject(CursoService);
  private readonly tareaService = inject(TareaService);
  private readonly entregaService = inject(EntregaService);
  private readonly temaService = inject(TemaService);
  private readonly userManagementService = inject(UserManagementService);

  readonly isLoading = signal(true);

  readonly misCursosAlumno = signal<ICurso[]>([]);
  readonly tareasPendientes = signal<ITarea[]>([]);
  // Cada fila lleva la entrega + el login del profe que corrigió (resuelto client-side
  // siguiendo la cadena tarea → tema → curso → profesor).
  readonly ultimasNotas = signal<(IEntrega & { nombreProfesor?: string | null })[]>([]);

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

  openUpdateModal(): void {
    const modalRef = this.modalService.open(UserManagementUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') this.cargarDatosAdmin();
    });
  }

  openNuevoCursoModal(): void {
    const modalRef = this.modalService.open(CursoUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') this.cargarDatosAdmin();
    });
  }

  private cargarDatosDashboard(): void {
    this.isLoading.set(true);
    if (this.isAdmin()) this.cargarDatosAdmin();
    else if (this.isProfesor()) this.cargarDatosProfesor();
    else if (this.isAlumno()) this.cargarDatosAlumno();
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
    // Pedimos TODOS los cursos de la mochila (le ponemos size 100 por asegurar)
    this.cursoService.getMiMochila({ size: 100, sort: ['id,desc'] }).subscribe({
      next: resCursos => {
        const todosMisCursos = resCursos.body ?? [];

        // 🔥 1. ENFOQUE HÍBRIDO PARA EL ALUMNO
        const recents: number[] = JSON.parse(localStorage.getItem('recent_courses_alumno') || '[]');
        const cursosHibridos: ICurso[] = [];

        // Metemos primero los recientes que coincidan
        for (const id of recents) {
          const c = todosMisCursos.find(curso => curso.id === id);
          if (c) cursosHibridos.push(c);
        }

        // Rellenamos hasta llegar a 3 con el resto
        for (const curso of todosMisCursos) {
          if (cursosHibridos.length >= 3) break;
          if (!cursosHibridos.some(c => c.id === curso.id)) {
            cursosHibridos.push(curso);
          }
        }

        // 2. Pintamos en pantalla SOLO los 3 híbridos
        this.misCursosAlumno.set(cursosHibridos);

        // 3. ATENCIÓN: Para las tareas usamos TODOS mis cursos (no solo los 3 de portada)
        const todosMisCursosIds = todosMisCursos.map(c => c.id);

        if (todosMisCursosIds.length === 0) {
          this.isLoading.set(false);
          return;
        }

        // Cargamos los temas y luego las tareas activas de TODOS mis cursos
        this.temaService.query({ size: 500 }).subscribe({
          next: resTemas => {
            const todosLosTemas = resTemas.body ?? [];
            const misTemasIds = todosLosTemas.filter(tema => tema.curso && todosMisCursosIds.includes(tema.curso.id)).map(tema => tema.id);

            this.tareaService.query({ size: 100, sort: ['fechaLimite,asc'], eagerload: true }).subscribe({
              next: resTareas => {
                const todasLasTareas = resTareas.body ?? [];
                const haceDosSemanas = dayjs().subtract(14, 'day');

                const tareasActivas = todasLasTareas.filter(
                  t => t.fechaLimite && dayjs(t.fechaLimite).isAfter(haceDosSemanas) && t.tema && misTemasIds.includes(t.tema.id),
                );

                // 🔥 FIX últimas notas: usamos /api/entregas/mis-entregas (backend filtra por
                // alumno autenticado) y resolvemos el nombre del profe cruzando tarea→tema→curso
                // con los datos que ya tenemos cargados arriba, sin llamadas extra.
                this.entregaService.queryMisEntregas({ size: 200, sort: 'fechaEntrega,desc' }).subscribe({
                  next: resMisEntregas => {
                    const misEntregas = resMisEntregas.body ?? [];

                    // Lookup tareaId → cursoId (vía tema)
                    const tareaToCurso = new Map<number, number | undefined>();
                    for (const t of todasLasTareas) {
                      if (t.id != null && t.tema?.id != null) {
                        const tema = todosLosTemas.find(tm => tm.id === t.tema!.id);
                        tareaToCurso.set(t.id, tema?.curso?.id);
                      }
                    }
                    // Lookup cursoId → profesor login
                    const cursoToProfesor = new Map<number, string | null | undefined>();
                    for (const c of todosMisCursos) {
                      if (c.id != null) cursoToProfesor.set(c.id, c.profesor?.login);
                    }

                    // Filtrar calificadas, enriquecer con profesor, y quedarnos con las 3 más recientes
                    const ultimas = misEntregas
                      .filter(e => e.estado === 'CALIFICADO' && e.nota != null)
                      .slice(0, 3)
                      .map(e => {
                        const cursoId = e.tarea?.id != null ? tareaToCurso.get(e.tarea.id) : undefined;
                        const nombreProfesor = cursoId != null ? cursoToProfesor.get(cursoId) : undefined;
                        return { ...e, nombreProfesor: nombreProfesor ?? null };
                      });

                    this.ultimasNotas.set(ultimas);

                    // Tareas pendientes: las tareas activas que no tienen entrega mía todavía
                    const tareasSinEntregar = tareasActivas.filter(tarea => !misEntregas.some(entrega => entrega.tarea?.id === tarea.id));
                    this.tareasPendientes.set(tareasSinEntregar.slice(0, 5));

                    this.isLoading.set(false);
                  },
                  error: () => this.isLoading.set(false),
                });
              },
            });
          },
        });
      },
    });
  }

  // 🔥 AQUÍ ESTÁ EL ENFOQUE HÍBRIDO
  private cargarDatosProfesor(): void {
    // Pedimos hasta 50 cursos a la BD para tener un buen catálogo donde buscar
    this.cursoService.queryMisCursos({ size: 50, sort: ['id,desc'] }).subscribe({
      next: (res: HttpResponse<ICurso[]>) => {
        const todosMisCursos = res.body ?? [];

        // 1. Leemos los IDs recientes de la memoria
        const recents: number[] = JSON.parse(localStorage.getItem('recent_courses_profe') || '[]');

        // 2. Extraemos los cursos que coincidan con esos IDs
        const cursosHibridos: ICurso[] = [];
        for (const id of recents) {
          const c = todosMisCursos.find(curso => curso.id === id);
          if (c) cursosHibridos.push(c);
        }

        // 3. Rellenamos los huecos restantes hasta llegar a 3 con los cursos normales
        for (const curso of todosMisCursos) {
          if (cursosHibridos.length >= 3) break;
          // Si el curso no estaba ya en la lista híbrida, lo metemos
          if (!cursosHibridos.some(c => c.id === curso.id)) {
            cursosHibridos.push(curso);
          }
        }

        this.misCursosProfesor.set(cursosHibridos);
      },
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

  // ========================================================================
  // HELPERS DE TARJETA DE CURSO (imagen + fallback iniciales + color)
  // ========================================================================

  /** IDs de cursos cuya imagen ha fallado al cargar -> caemos al placeholder. */
  private readonly imagenesRotas = signal<Set<number>>(new Set());

  /** URL absoluta de la imagen del curso, o null si no tiene o falló al cargar. */
  cursoImagenUrl(curso: ICurso): string | null {
    if (!curso.rutaImagen) return null;
    if (curso.id != null && this.imagenesRotas().has(curso.id)) return null;
    return `/api/content/cursos/${curso.rutaImagen}`;
  }

  /** Marca la imagen de un curso como rota para forzar el fallback al placeholder. */
  marcarImagenRota(curso: ICurso): void {
    if (curso.id == null) return;
    const next = new Set(this.imagenesRotas());
    next.add(curso.id);
    this.imagenesRotas.set(next);
  }

  /** Hasta 3 caracteres con las iniciales del nombre del curso. */
  cursoIniciales(curso: ICurso): string {
    const nombre = (curso.nombre ?? '').trim();
    if (!nombre) return '?';
    const palabras = nombre.split(/\s+/).filter(p => p.length > 0);
    const letras = palabras
      .slice(0, 3)
      .map(p => p[0].toUpperCase())
      .join('');
    return letras || nombre[0].toUpperCase();
  }

  /** Gradiente de fondo estable para el curso (hash del id contra una paleta fija). */
  cursoColor(curso: ICurso): string {
    const paleta = [
      'linear-gradient(135deg, #667eea, #764ba2)',
      'linear-gradient(135deg, #f093fb, #f5576c)',
      'linear-gradient(135deg, #4facfe, #00f2fe)',
      'linear-gradient(135deg, #43e97b, #38f9d7)',
      'linear-gradient(135deg, #fa709a, #fee140)',
      'linear-gradient(135deg, #30cfd0, #330867)',
      'linear-gradient(135deg, #11998e, #38ef7d)',
      'linear-gradient(135deg, #ee0979, #ff6a00)',
    ];
    const id = curso.id ?? 0;
    return paleta[id % paleta.length];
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
