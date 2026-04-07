/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable @typescript-eslint/no-unnecessary-condition */
import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, effect, inject, signal, untracked, ChangeDetectorRef } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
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

// 1. IMPORTAMOS EL MODAL DE CURSO
import { CursoUpdate } from '../update/curso-update';

@Component({
  selector: 'jhi-mis-cursos',
  templateUrl: './mis-cursos.html',
  styleUrl: './mis-cursos.scss',
  standalone: true,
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
export class MisCursos implements OnInit {
  subscription: Subscription | null = null;
  readonly cursos = signal<ICurso[]>([]);

  sortState = sortStateSignal({});
  filters: IFilterOptions = new FilterOptions();

  readonly itemsPerPage = signal(ITEMS_PER_PAGE);
  readonly totalItems = signal(0);
  readonly page = signal(1);
  readonly isLoading = signal(false);

  protected readonly router = inject(Router);
  protected readonly cursoService = inject(CursoService);
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected readonly filterOptions = toSignal(this.filters.filterChanges);
  protected readonly modalService = inject(NgbModal);
  protected readonly accountService = inject(AccountService);
  protected readonly cdr = inject(ChangeDetectorRef);

  constructor() {
    effect(() => {
      const filterOptions = this.filterOptions();
      if (filterOptions) {
        untracked(() => {
          this.handleNavigation(1, this.sortState(), filterOptions);
        });
      }
    });

    effect(() => {
      const params = this.cursoService.cursosParams();
      untracked(() => {
        this.page.set(1);
        this.load();
      });
    });
  }

  trackId = (item: ICurso): number => this.cursoService.getCursoIdentifier(item);

  ngOnInit(): void {
    this.accountService.identity().subscribe(() => {
      this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
        .pipe(
          tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
          tap(() => this.load()),
        )
        .subscribe();
    });
  }

  load(): void {
    if (this.accountService.hasAnyAuthority(['ROLE_PROFESOR', 'ROLE_ADMIN'])) {
      this.queryBackend();
    } else {
      this.cargarMiMochila();
    }
  }

  /**
   * 2. MÉTODO PARA CREAR CURSO (MODAL)
   */
  openNuevoCursoModal(): void {
    const modalRef = this.modalService.open(CursoUpdate, {
      size: 'lg',
      backdrop: 'static',
      centered: true,
    });

    modalRef.componentInstance.curso = null;

    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        this.load();
      }
    });
  }

  /**
   * 3. MÉTODO PARA EDITAR CURSO (MODAL)
   */
  openEditarCursoModal(curso: ICurso): void {
    const modalRef = this.modalService.open(CursoUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.curso = curso; // Pasamos el objeto curso para edición
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        this.load();
      }
    });
  }

  cargarMiMochila(): void {
    this.isLoading.set(true);
    const topbarParams = this.cursoService.cursosParams() ?? {};

    const queryObject: any = {
      ...topbarParams,
      page: this.page() - 1,
      size: this.itemsPerPage(),
      sort: this.sortService.buildSortParam(this.sortState()),
    };

    for (const filterOption of this.filters.filterOptions) {
      queryObject[filterOption.name] = filterOption.values;
    }

    this.cursoService.getMiMochila(queryObject).subscribe({
      next: (res: HttpResponse<ICurso[]>) => this.onSuccess(res),
      error: () => this.onError(),
    });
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

  navigateToPage(page: number): void {
    this.handleNavigation(page, this.sortState(), this.filters.filterOptions);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    const page = params.get(PAGE_HEADER);
    this.page.set(+(page ?? 1));
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
    this.filters.initializeFromParams(params);
  }

  protected queryBackend(): void {
    this.isLoading.set(true);
    const topbarParams = this.cursoService.cursosParams() ?? {};

    const queryObject: any = {
      ...topbarParams,
      page: this.page() - 1,
      size: this.itemsPerPage(),
      eagerload: true,
      sort: this.sortService.buildSortParam(this.sortState()),
    };

    for (const filterOption of this.filters.filterOptions) {
      queryObject[filterOption.name] = filterOption.values;
    }

    this.cursoService.queryMisCursos(queryObject).subscribe({
      next: (res: HttpResponse<ICurso[]>) => this.onSuccess(res),
      error: () => this.onError(),
    });
  }

  protected onSuccess(res: HttpResponse<ICurso[]>): void {
    this.isLoading.set(false);
    this.cursos.set(res.body ?? []);
    if (res.headers) {
      this.totalItems.set(Number(res.headers.get(TOTAL_COUNT_RESPONSE_HEADER)));
    }
    this.cdr.detectChanges();
  }

  protected onError(): void {
    this.isLoading.set(false);
    this.cursos.set([]);
    this.cdr.detectChanges();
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

    this.router.navigate(['./'], {
      relativeTo: this.activatedRoute,
      queryParams: queryParamsObj,
    });
  }

  hasAnyAuthority(authorities: string[]): boolean {
    return this.accountService.hasAnyAuthority(authorities);
  }
}
