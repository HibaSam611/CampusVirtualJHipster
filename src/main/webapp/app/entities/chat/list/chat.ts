/* eslint-disable @typescript-eslint/member-ordering */
import { HttpHeaders } from '@angular/common/http';
import { Component, OnInit, effect, inject, signal, untracked, computed } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap'; // Importación simplificada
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
import { IChat } from '../chat.model';
import { ChatDeleteDialog } from '../delete/chat-delete-dialog';
import { ChatService } from '../service/chat.service';
import { NotificacionService } from 'app/core/util/notificacion.service';
import { AccountService } from 'app/core/auth/account.service';

// 1. Importamos el componente de actualización para el modal
import { ChatUpdate } from '../update/chat-update';

@Component({
  selector: 'jhi-chat',
  templateUrl: './chat.html',
  styleUrl: './chat.scss',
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
  ],
})
export class Chat implements OnInit {
  subscription: Subscription | null = null;
  readonly chats = signal<IChat[]>([]);

  // 🔍 Variables para el buscador instantáneo
  readonly searchTerm = signal('');
  readonly filteredChats = computed(() => {
    const term = this.searchTerm().toLowerCase().trim();
    if (!term) return this.chats();
    return this.chats().filter(chat => this.getChatDisplayName(chat).toLowerCase().includes(term));
  });

  sortState = sortStateSignal({});
  filters: IFilterOptions = new FilterOptions();

  readonly itemsPerPage = signal(ITEMS_PER_PAGE);
  readonly totalItems = signal(0);
  readonly page = signal(1);

  readonly router = inject(Router);
  protected readonly chatService = inject(ChatService);
  protected readonly accountService = inject(AccountService);

  readonly isLoading = this.chatService.chatsResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected readonly filterOptions = toSignal(this.filters.filterChanges);
  protected modalService = inject(NgbModal);
  public notificacionService = inject(NotificacionService);

  constructor() {
    effect(() => {
      const headers = this.chatService.chatsResource.headers();
      if (headers) {
        this.fillComponentAttributesFromResponseHeader(headers);
      }
    });

    effect(() => {
      const chatsPrivados = this.chatService.chats().filter(chat => !chat.curso);
      this.chats.set(this.fillComponentAttributesFromResponseBody([...chatsPrivados]));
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

  // 2. Nueva función para abrir el modal de creación
  openNewChat(): void {
    const modalRef = this.modalService.open(ChatUpdate, { size: 'lg', backdrop: 'static' });

    // Al cerrarse el modal (si se guardó con éxito), recargamos los datos
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        this.load();
      }
    });
  }

  getChatDisplayName(chat: IChat): string {
    if (chat.curso) {
      return chat.nombre ?? chat.curso.nombre ?? 'Foro de Curso';
    }
    const myLogin = this.accountService.account()?.login;
    if (chat.admin?.login === myLogin) {
      const otroUsuario = chat.usuarioses?.find(u => u.login !== myLogin);
      return otroUsuario?.login ?? 'Usuario';
    }
    return chat.admin?.login ?? 'Usuario';
  }

  getChatDisplayImage(chat: IChat): string | undefined | null {
    if (chat.curso) return null;
    const myLogin = this.accountService.account()?.login;
    if (chat.admin?.login === myLogin) {
      const otroUsuario = chat.usuarioses?.find((u: any) => u.login !== myLogin);
      return otroUsuario?.imageUrl;
    }
    return (chat.admin as any)?.imageUrl;
  }

  trackId = (item: IChat): number => this.chatService.getChatIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => this.load()),
      )
      .subscribe();
  }

  delete(chat: IChat): void {
    const modalRef = this.modalService.open(ChatDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.chat = chat;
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

  protected fillComponentAttributesFromResponseBody(data: IChat[]): IChat[] {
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
    this.chatService.chatsParams.set(queryObject);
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
}
