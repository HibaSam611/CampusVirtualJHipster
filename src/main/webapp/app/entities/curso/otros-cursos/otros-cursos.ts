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
import { TranslateModule } from '@ngx-translate/core';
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
  readonly isLoading = this.cursoService.cursosResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected readonly filterOptions = toSignal(this.filters.filterChanges);
  protected modalService = inject(NgbModal);
  protected readonly accountService = inject(AccountService);

  constructor() {
    // Sincronizar headers (total de items para paginación)
    effect(() => {
      const headers = this.cursoService.cursosResource.headers();
      if (headers) {
        untracked(() => this.fillComponentAttributesFromResponseHeader(headers));
      }
    });

    // Sincronizar lista de cursos
    effect(() => {
      const data = this.cursoService.cursos();
      untracked(() => this.cursos.set(this.fillComponentAttributesFromResponseBody([...data])));
    });

    // Reaccionar a cambios en filtros laterales
    effect(() => {
      const filterOptions = this.filterOptions();
      if (filterOptions) {
        untracked(() => {
          this.handleNavigation(1, this.sortState(), filterOptions);
        });
      }
    });

    // ✅ CORRECCIÓN BUCLE: Reaccionar al buscador de forma segura
    effect(() => {
      // Escuchamos la señal del buscador
      this.cursoService.cursosParams();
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
    // Limpiamos el buscador al salir para que otras pantallas no hereden el filtro
    untracked(() => {
      this.cursoService.cursosParams.set(undefined);
    });
  }

  load(): void {
    this.queryBackend();
  }

  protected queryBackend(): void {
    const pageToLoad: number = this.page();

    // 1. Obtenemos lo que haya en el buscador actualmente
    // Usamos untracked aquí para que queryBackend no se vuelva una dependencia circular
    const currentTopbarParams = untracked(() => this.cursoService.cursosParams()) ?? {};

    const queryObject: any = {
      ...currentTopbarParams, // Mezclamos el nombre.contains si existe
      page: pageToLoad - 1,
      size: this.itemsPerPage(),
      eagerload: true,
      sort: this.sortService.buildSortParam(this.sortState()),
    };

    for (const filterOption of this.filters.filterOptions) {
      queryObject[filterOption.name] = filterOption.values;
    }

    // 2. IMPORTANTE: Solo actualizamos la señal si los valores han cambiado de verdad
    // para evitar que el resource se refresque infinitamente.
    const currentParamsJson = JSON.stringify(untracked(() => this.cursoService.cursosParams()));
    const nextParamsJson = JSON.stringify(queryObject);

    if (currentParamsJson !== nextParamsJson) {
      this.cursoService.cursosParams.set(queryObject);
    }
  }

  // --- MÉTODOS DE APOYO Y MATRICULACIÓN (SIN CAMBIOS) ---

  matricular(curso: ICurso): void {
    if (curso.esPublico) {
      this.cursoService.matricular(curso.id).subscribe({
        next: () => {
          this.matriculacionExitosa.set(`✅ Te has matriculado en "${curso.nombre}" correctamente`);
          setTimeout(() => this.matriculacionExitosa.set(''), 4000);
        },
        error: () => this.errorContrasena.set('Error al matricularse. Inténtalo de nuevo.'),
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
        this.matriculacionExitosa.set(`✅ Te has matriculado en "${curso.nombre}" correctamente`);
        setTimeout(() => this.matriculacionExitosa.set(''), 4000);
      },
      error: () => this.errorContrasena.set('❌ Contraseña incorrecta. Inténtalo de nuevo.'),
    });
  }

  cerrarModal(): void {
    this.modalAbierto.set(false);
    this.cursoSeleccionado.set(null);
    this.contrasenaInput.set('');
    this.errorContrasena.set('');
  }

  delete(curso: ICurso): void {
    const modalRef = this.modalService.open(CursoDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.curso = curso;
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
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
}
