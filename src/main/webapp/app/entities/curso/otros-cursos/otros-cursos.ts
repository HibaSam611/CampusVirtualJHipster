/* eslint-disable prettier/prettier */
/* eslint-disable @typescript-eslint/member-ordering */
import { HttpHeaders } from '@angular/common/http';
import { Component, OnInit, effect, inject, signal, untracked } from '@angular/core';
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

@Component({
  selector: 'jhi-otros-cursos',
  templateUrl: './otros-cursos.html',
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
  ],
})
export class OtrosCursos implements OnInit {
  subscription: Subscription | null = null;
  readonly cursos = signal<ICurso[]>([]);

  sortState = sortStateSignal({});
  filters: IFilterOptions = new FilterOptions();

  readonly itemsPerPage = signal(ITEMS_PER_PAGE);
  readonly totalItems = signal(0);
  readonly page = signal(1);

  // ✅ NUEVO: signals para la matriculación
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
    effect(() => {
      const headers = this.cursoService.cursosResource.headers();
      if (headers) {
        this.fillComponentAttributesFromResponseHeader(headers);
      }
    });
    effect(() => {
      this.cursos.set(this.fillComponentAttributesFromResponseBody([...this.cursoService.cursos()]));
    });
    effect(() => {
      const filterOptions = this.filterOptions();
      if (filterOptions) {
        untracked(() => {
          this.handleNavigation(1, this.sortState(), filterOptions);
        });
      }
    });
  }

  trackId = (item: ICurso): number => this.cursoService.getCursoIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => this.load()),
      )
      .subscribe();
  }

  // ✅ NUEVO: lógica de matriculación
  matricular(curso: ICurso): void {
    if (curso.esPublico) {
      // Curso público: matriculamos directo sin contraseña
      this.cursoService.matricular(curso.id).subscribe({
        next: () => {
          this.matriculacionExitosa.set(`✅ Te has matriculado en "${curso.nombre}" correctamente`);
          setTimeout(() => this.matriculacionExitosa.set(''), 4000);
        },
        error: () => {
          this.errorContrasena.set('Error al matricularse. Inténtalo de nuevo.');
        },
      });
    } else {
      // Curso privado: abrimos el modal de contraseña
      this.cursoSeleccionado.set(curso);
      this.contrasenaInput.set('');
      this.errorContrasena.set('');
      this.modalAbierto.set(true);
    }
  }

  // ✅ NUEVO: confirmar matrícula con contraseña
  confirmarMatriculaPrivada(): void {
    const curso = this.cursoSeleccionado();
    if (!curso) return;

    this.cursoService.matricular(curso.id, this.contrasenaInput()).subscribe({
      next: () => {
        this.modalAbierto.set(false);
        this.matriculacionExitosa.set(`✅ Te has matriculado en "${curso.nombre}" correctamente`);
        setTimeout(() => this.matriculacionExitosa.set(''), 4000);
      },
      error: () => {
        this.errorContrasena.set('❌ Contraseña incorrecta. Inténtalo de nuevo.');
      },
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

  load(): void {
    this.queryBackend();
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

  protected queryBackend(): void {
    const pageToLoad: number = this.page();
    const queryObject: any = {
      page: pageToLoad - 1,
      size: this.itemsPerPage(),
      eagerload: true,
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    for (const filterOption of this.filters.filterOptions) {
      queryObject[filterOption.name] = filterOption.values;
    }
    this.cursoService.cursosParams.set(queryObject);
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
    const result = this.accountService.hasAnyAuthority(authorities);
    // eslint-disable-next-line no-console
    console.log('hasAnyAuthority', authorities, result);
    return result;
  }
}
