import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IMensaje, NewMensaje } from '../mensaje.model';

export type PartialUpdateMensaje = Partial<IMensaje> & Pick<IMensaje, 'id'>;

type RestOf<T extends IMensaje | NewMensaje> = Omit<T, 'fechaEnvio'> & {
  fechaEnvio?: string | null;
};

export type RestMensaje = RestOf<IMensaje>;

export type NewRestMensaje = RestOf<NewMensaje>;

export type PartialUpdateRestMensaje = RestOf<PartialUpdateMensaje>;

export type EntityResponseType = HttpResponse<IMensaje>;

@Injectable()
export class MensajesService {
  readonly mensajesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly mensajesResource = httpResource<RestMensaje[]>(() => {
    const params = this.mensajesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of mensaje that have been fetched. It is updated when the mensajesResource emits a new value.
   * In case of error while fetching the mensajes, the signal is set to an empty array.
   */
  readonly mensajes = computed(() =>
    (this.mensajesResource.hasValue() ? this.mensajesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/mensajes');

  protected convertValueFromServer(restMensaje: RestMensaje): IMensaje {
    return {
      ...restMensaje,
      fechaEnvio: restMensaje.fechaEnvio ? dayjs(restMensaje.fechaEnvio) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class MensajeService extends MensajesService {
  protected readonly http = inject(HttpClient);

  create(mensaje: NewMensaje): Observable<IMensaje> {
    const copy = this.convertValueFromClient({
      ...mensaje,
      fechaEnvio: dayjs(),
    });
    return this.http.post<RestMensaje>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(mensaje: IMensaje): Observable<IMensaje> {
    const copy = this.convertValueFromClient(mensaje);
    return this.http
      .put<RestMensaje>(`${this.resourceUrl}/${encodeURIComponent(this.getMensajeIdentifier(mensaje))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(mensaje: PartialUpdateMensaje): Observable<IMensaje> {
    const copy = this.convertValueFromClient(mensaje);
    return this.http
      .patch<RestMensaje>(`${this.resourceUrl}/${encodeURIComponent(this.getMensajeIdentifier(mensaje))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IMensaje> {
    return this.http
      .get<RestMensaje>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IMensaje[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestMensaje[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getMensajeIdentifier(mensaje: Pick<IMensaje, 'id'>): number {
    return mensaje.id;
  }

  compareMensaje(o1: Pick<IMensaje, 'id'> | null, o2: Pick<IMensaje, 'id'> | null): boolean {
    return o1 && o2 ? this.getMensajeIdentifier(o1) === this.getMensajeIdentifier(o2) : o1 === o2;
  }

  marcarComoLeidos(chatId: number): Observable<HttpResponse<{}>> {
    return this.http.patch<{}>(`${this.resourceUrl}/marcar-leidos/${chatId}`, {}, { observe: 'response' });
  }

  addMensajeToCollectionIfMissing<Type extends Pick<IMensaje, 'id'>>(
    mensajeCollection: Type[],
    ...mensajesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const mensajes: Type[] = mensajesToCheck.filter(isPresent);
    if (mensajes.length > 0) {
      const mensajeCollectionIdentifiers = mensajeCollection.map(mensajeItem => this.getMensajeIdentifier(mensajeItem));
      const mensajesToAdd = mensajes.filter(mensajeItem => {
        const mensajeIdentifier = this.getMensajeIdentifier(mensajeItem);
        if (mensajeCollectionIdentifiers.includes(mensajeIdentifier)) {
          return false;
        }
        mensajeCollectionIdentifiers.push(mensajeIdentifier);
        return true;
      });
      return [...mensajesToAdd, ...mensajeCollection];
    }
    return mensajeCollection;
  }

  protected convertValueFromClient<T extends IMensaje | NewMensaje | PartialUpdateMensaje>(mensaje: T): RestOf<T> {
    return {
      ...mensaje,
      fechaEnvio: mensaje.fechaEnvio?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestMensaje): IMensaje {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestMensaje[]): IMensaje[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
