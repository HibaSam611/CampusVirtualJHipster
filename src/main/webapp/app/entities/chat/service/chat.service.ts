import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import dayjs from 'dayjs/esm';
import { Observable, Subject, map } from 'rxjs';
import { take, switchMap } from 'rxjs/operators';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IChat, NewChat } from '../chat.model';
import { IMensaje } from 'app/entities/mensaje/mensaje.model'; // Verifica esta ruta

import { AccountService } from 'app/core/auth/account.service';
import { UserService } from 'app/entities/user/service/user.service';
import { TrackerService } from 'app/core/tracker/tracker.service';

export type PartialUpdateChat = Partial<IChat> & Pick<IChat, 'id'>;

type RestOf<T extends IChat | NewChat> = Omit<T, 'fechaCreacion'> & {
  fechaCreacion?: string | null;
};

export type RestChat = RestOf<IChat>;
export type NewRestChat = RestOf<NewChat>;
export type PartialUpdateRestChat = RestOf<PartialUpdateChat>;

@Injectable()
export class ChatsService {
  readonly chatsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);

  readonly chatsResource = httpResource<RestChat[]>(() => {
    const params = this.chatsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });

  readonly chats = computed(() =>
    (this.chatsResource.hasValue() ? this.chatsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );

  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/chats');
  protected accountService = inject(AccountService);
  protected userService = inject(UserService);

  protected convertValueFromServer(restChat: RestChat): IChat {
    return {
      ...restChat,
      fechaCreacion: restChat.fechaCreacion ? dayjs(restChat.fechaCreacion) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class ChatService extends ChatsService {
  protected readonly http = inject(HttpClient);
  protected readonly trackerService = inject(TrackerService);

  // Subject para manejar los mensajes entrantes por WebSocket
  private messageSubject = new Subject<IMensaje>();

  // --- LÓGICA DE WEBSOCKETS ---

  /** Suscribirse a la cola de un chat específico */
  subscribeToChat(chatId: number): void {
    const destination = `/topic/chat/${chatId}`;
    this.trackerService.stompClient?.watch(destination).subscribe((data: any) => {
      const message: IMensaje = JSON.parse(data.body);
      this.messageSubject.next(message);
    });
  }

  /** Observable para que el componente escuche nuevos mensajes en tiempo real */
  onNewMessage(): Observable<IMensaje> {
    return this.messageSubject.asObservable();
  }

  /** Enviar mensaje mediante el protocolo STOMP */
  sendMessage(chatId: number, mensaje: any): void {
    const stomp = this.trackerService.stompClient;
    if (stomp) {
      stomp.publish({
        destination: `/topic/chat/${chatId}`,
        body: JSON.stringify(mensaje),
      });
      console.log(`📡 Mensaje emitido por WebSocket a la sala ${chatId}`);
    } else {
      console.warn('⚠️ WebSocket no está listo. El mensaje se guardó, pero no se emitió en tiempo real.');
    }
  }

  /** Desvincularse del canal al cerrar el chat */
  unsubscribeFromChat(chatId: number): void {
    // Para RxStomp la desuscripción suele manejarse cerrando el observable,
    // pero mantenemos la firma para compatibilidad.
  }

  // --- MÉTODOS DE API REST ---

  /** Obtener o crear un chat privado con otro usuario */
  getOrCreatePrivateChat(otherUserLogin: string): Observable<IChat> {
    return this.http
      .post<RestChat>(`${this.resourceUrl}/get-or-create`, otherUserLogin)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  create(chat: NewChat): Observable<IChat> {
    const copy = this.convertValueFromClient(chat);
    return this.http.post<RestChat>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(chat: IChat): Observable<IChat> {
    const copy = this.convertValueFromClient(chat);
    return this.http
      .put<RestChat>(`${this.resourceUrl}/${encodeURIComponent(this.getChatIdentifier(chat))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(chat: PartialUpdateChat): Observable<IChat> {
    const copy = this.convertValueFromClient(chat);
    return this.http
      .patch<RestChat>(`${this.resourceUrl}/${encodeURIComponent(this.getChatIdentifier(chat))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IChat> {
    return this.http.get<RestChat>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IChat[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestChat[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  // --- UTILIDADES ---

  getChatIdentifier(chat: Pick<IChat, 'id'>): number {
    return chat.id;
  }

  compareChat(o1: Pick<IChat, 'id'> | null, o2: Pick<IChat, 'id'> | null): boolean {
    return o1 && o2 ? this.getChatIdentifier(o1) === this.getChatIdentifier(o2) : o1 === o2;
  }

  addChatToCollectionIfMissing<Type extends Pick<IChat, 'id'>>(
    chatCollection: Type[],
    ...chatsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const chats: Type[] = chatsToCheck.filter(isPresent);
    if (chats.length > 0) {
      const chatCollectionIdentifiers = chatCollection.map(chatItem => this.getChatIdentifier(chatItem));
      const chatsToAdd = chats.filter(chatItem => {
        const chatIdentifier = this.getChatIdentifier(chatItem);
        if (chatCollectionIdentifiers.includes(chatIdentifier)) {
          return false;
        }
        chatCollectionIdentifiers.push(chatIdentifier);
        return true;
      });
      return [...chatsToAdd, ...chatCollection];
    }
    return chatCollection;
  }

  protected convertValueFromClient<T extends IChat | NewChat | PartialUpdateChat>(chat: T): RestOf<T> {
    return {
      ...chat,
      fechaCreacion: chat.fechaCreacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestChat): IChat {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestChat[]): IChat[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
