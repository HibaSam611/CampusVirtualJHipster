/* eslint-disable @typescript-eslint/no-unnecessary-condition */
/* eslint-disable prettier/prettier */
/* eslint-disable @typescript-eslint/member-ordering */
import { HttpHeaders } from '@angular/common/http';
import { Component, OnInit, effect, inject, signal, untracked, OnDestroy } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { NgbPagination } from '@ng-bootstrap/ng-bootstrap/pagination';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { ITEMS_PER_PAGE, PAGE_HEADER, TOTAL_COUNT_RESPONSE_HEADER } from 'app/config/pagination.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { Filter, FilterOptions, IFilterOption, IFilterOptions } from 'app/shared/filter';
import { TranslateDirective } from 'app/shared/language';
import { ItemCount } from 'app/shared/pagination';
import { SortByDirective, SortDirective, SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { ICurso } from '../curso.model';
import { CursoDeleteDialog } from '../delete/curso-delete-dialog';
import { CursoService } from '../service/curso.service';
import { CursoUpdate } from '../update/curso-update';
import { AccountService } from 'app/core/auth/account.service';
import TopbarComponent from 'app/layouts/topbar/topbar';

@Component({
  selector: 'jhi-otros-cursos',
  templateUrl: './otros-cursos.html',
  standalone: true,
  styleUrl: './otros-cursos.scss',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    SortDirective,
    SortByDirective,
    TranslateDirective,
    TranslateModule,
    FormatMediumDatetimePipe,
    Filter,
    NgbPagination,
    ItemCount,
    TopbarComponent,
  ],
})
export class OtrosCursos implements OnInit, OnDestroy {
  subscription: Subscription | null = null;
  readonly cursos = signal<ICurso[]>([]);

  sortState = sortStateSignal({});
  filters: IFilterOptions = new FilterOptions();

  readonly itemsPerPage = signal(ITEMS_PER_PAGE);
  readonly totalItems = signal(0);
  readonly page = signal(1);

  readonly cursoSeleccionado = signal<ICurso | null>(null);
  readonly contrasenaInput = signal('');
  readonly errorContrasena = signal('');
  readonly modalAbierto = signal(false);
  readonly matriculacionExitosa = signal('');

  readonly router = inject(Router);
  protected readonly cursoService = inject(CursoService);
  protected readonly translateService = inject(TranslateService);
  readonly isLoading = this.cursoService.cursosDisponiblesResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected readonly filterOptions = toSignal(this.filters.filterChanges);
  protected modalService = inject(NgbModal);
  protected readonly accountService = inject(AccountService);

  constructor() {
    effect(() => {
      const headers = this.cursoService.cursosDisponiblesResource.headers();
      if (headers) {
        untracked(() => this.fillComponentAttributesFromResponseHeader(headers));
      }
    });

    effect(() => {
      const data = this.cursoService.cursosDisponibles();
      untracked(() => this.cursos.set(this.fillComponentAttributesFromResponseBody([...data])));
    });

    effect(() => {
      const filterOptions = this.filterOptions();
      if (filterOptions) {
        untracked(() => {
          this.handleNavigation(1, this.sortState(), filterOptions);
        });
      }
    });

    effect(() => {
      this.cursoService.cursosDisponiblesParams();
      untracked(() => {
        this.load();
      });
    });
  }

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => this.load()),
      )
      .subscribe();
  }

  ngOnDestroy(): void {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
    untracked(() => {
      this.cursoService.cursosDisponiblesParams.set(undefined);
    });
  }

  load(): void {
    this.cursos.set([]);
    this.cursoService.cursosDisponiblesResource.reload();
    this.queryBackend();
  }

  protected queryBackend(): void {
    const pageToLoad: number = this.page();

    const currentTopbarParams = untracked(() => this.cursoService.cursosDisponiblesParams()) ?? {};

    const queryObject: any = {
      ...currentTopbarParams,
      page: pageToLoad - 1,
      size: this.itemsPerPage(),
      sort: this.sortService.buildSortParam(this.sortState()),
    };

    for (const filterOption of this.filters.filterOptions) {
      queryObject[filterOption.name] = filterOption.values;
    }

    const currentParamsJson = JSON.stringify(untracked(() => this.cursoService.cursosDisponiblesParams()));
    const nextParamsJson = JSON.stringify(queryObject);

    if (currentParamsJson !== nextParamsJson) {
      this.cursoService.cursosDisponiblesParams.set(queryObject);
    }
  }

  matricular(curso: ICurso): void {
    if (curso.esPublico) {
      this.cursoService.matricular(curso.id).subscribe({
        next: () => {
          this.matriculacionExitosa.set(this.translateService.instant('curso.mensajes.matriculaExito', { curso: curso.nombre }));
          setTimeout(() => this.matriculacionExitosa.set(''), 4000);
          this.load();
        },
        error: () => this.errorContrasena.set(this.translateService.instant('curso.mensajes.errorMatricula')),
      });
    } else {
      this.cursoSeleccionado.set(curso);
      this.contrasenaInput.set('');
      this.errorContrasena.set('');
      this.modalAbierto.set(true);
    }
  }

  confirmarMatriculaPrivada(): void {
    const curso = this.cursoSeleccionado();
    if (!curso) return;
    this.cursoService.matricular(curso.id, this.contrasenaInput()).subscribe({
      next: () => {
        this.modalAbierto.set(false);
        this.matriculacionExitosa.set(this.translateService.instant('curso.mensajes.matriculaExito', { curso: curso.nombre }));
        setTimeout(() => this.matriculacionExitosa.set(''), 4000);
        this.load();
      },
      error: () => this.errorContrasena.set(this.translateService.instant('curso.mensajes.errorContrasena')),
    });
  }

  cerrarModal(): void {
    this.modalAbierto.set(false);
    this.cursoSeleccionado.set(null);
    this.contrasenaInput.set('');
    this.errorContrasena.set('');
  }

  delete(curso: ICurso): void {
    const modalRef = this.modalService.open(CursoDeleteDialog, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.curso = curso;

    modalRef.closed.subscribe(reason => {
      if (reason === ITEM_DELETED_EVENT) {
        this.cursoService.cursosDisponiblesResource.reload();
      }
    });
  }

  openNuevoCursoModal(): void {
    const modalRef = this.modalService.open(CursoUpdate, {
      size: 'lg',
      backdrop: 'static',
      centered: true,
    });

    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        this.load();
      }
    });
  }

  navigateToWithComponentValues(event: SortState): void {
    this.handleNavigation(this.page(), event, this.filters.filterOptions);
  }

  navigateToPage(page: number): void {
    this.handleNavigation(page, this.sortState(), this.filters.filterOptions);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    const page = params.get(PAGE_HEADER);
    this.page.set(+(page ?? 1));
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
    this.filters.initializeFromParams(params);
  }

  protected fillComponentAttributesFromResponseBody(data: ICurso[]): ICurso[] {
    return data;
  }

  protected fillComponentAttributesFromResponseHeader(headers: HttpHeaders): void {
    this.totalItems.set(Number(headers.get(TOTAL_COUNT_RESPONSE_HEADER)));
  }

  protected handleNavigation(page: number, sortState: SortState, filterOptions?: IFilterOption[]): void {
    const queryParamsObj: any = {
      page,
      size: this.itemsPerPage(),
      sort: this.sortService.buildSortParam(sortState),
    };
    if (filterOptions) {
      for (const filterOption of filterOptions) {
        queryParamsObj[filterOption.nameAsQueryParam()] = filterOption.values;
      }
    }
    this.router.navigate(['/cursos/otros-cursos'], {
      relativeTo: this.activatedRoute,
      queryParams: queryParamsObj,
    });
  }

  hasAnyAuthority(authorities: string[]): boolean {
    return this.accountService.hasAnyAuthority(authorities);
  }

  trackId = (item: ICurso): number => this.cursoService.getCursoIdentifier(item);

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
}
