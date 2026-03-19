import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ITarea, NewTarea } from '../tarea.model';

export type PartialUpdateTarea = Partial<ITarea> & Pick<ITarea, 'id'>;

type RestOf<T extends ITarea | NewTarea> = Omit<T, 'fechaLimite'> & {
  fechaLimite?: string | null;
};

export type RestTarea = RestOf<ITarea>;

export type NewRestTarea = RestOf<NewTarea>;

export type PartialUpdateRestTarea = RestOf<PartialUpdateTarea>;

@Injectable()
export class TareasService {
  readonly tareasParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly tareasResource = httpResource<RestTarea[]>(() => {
    const params = this.tareasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of tarea that have been fetched. It is updated when the tareasResource emits a new value.
   * In case of error while fetching the tareas, the signal is set to an empty array.
   */
  readonly tareas = computed(() =>
    (this.tareasResource.hasValue() ? this.tareasResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/tareas');

  protected convertValueFromServer(restTarea: RestTarea): ITarea {
    return {
      ...restTarea,
      fechaLimite: restTarea.fechaLimite ? dayjs(restTarea.fechaLimite) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class TareaService extends TareasService {
  protected readonly http = inject(HttpClient);

  create(tarea: NewTarea): Observable<ITarea> {
    const copy = this.convertValueFromClient(tarea);
    return this.http.post<RestTarea>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(tarea: ITarea): Observable<ITarea> {
    const copy = this.convertValueFromClient(tarea);
    return this.http
      .put<RestTarea>(`${this.resourceUrl}/${encodeURIComponent(this.getTareaIdentifier(tarea))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(tarea: PartialUpdateTarea): Observable<ITarea> {
    const copy = this.convertValueFromClient(tarea);
    return this.http
      .patch<RestTarea>(`${this.resourceUrl}/${encodeURIComponent(this.getTareaIdentifier(tarea))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ITarea> {
    return this.http.get<RestTarea>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ITarea[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTarea[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getTareaIdentifier(tarea: Pick<ITarea, 'id'>): number {
    return tarea.id;
  }

  compareTarea(o1: Pick<ITarea, 'id'> | null, o2: Pick<ITarea, 'id'> | null): boolean {
    return o1 && o2 ? this.getTareaIdentifier(o1) === this.getTareaIdentifier(o2) : o1 === o2;
  }

  addTareaToCollectionIfMissing<Type extends Pick<ITarea, 'id'>>(
    tareaCollection: Type[],
    ...tareasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const tareas: Type[] = tareasToCheck.filter(isPresent);
    if (tareas.length > 0) {
      const tareaCollectionIdentifiers = tareaCollection.map(tareaItem => this.getTareaIdentifier(tareaItem));
      const tareasToAdd = tareas.filter(tareaItem => {
        const tareaIdentifier = this.getTareaIdentifier(tareaItem);
        if (tareaCollectionIdentifiers.includes(tareaIdentifier)) {
          return false;
        }
        tareaCollectionIdentifiers.push(tareaIdentifier);
        return true;
      });
      return [...tareasToAdd, ...tareaCollection];
    }
    return tareaCollection;
  }

  protected convertValueFromClient<T extends ITarea | NewTarea | PartialUpdateTarea>(tarea: T): RestOf<T> {
    return {
      ...tarea,
      fechaLimite: tarea.fechaLimite?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestTarea): ITarea {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestTarea[]): ITarea[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
