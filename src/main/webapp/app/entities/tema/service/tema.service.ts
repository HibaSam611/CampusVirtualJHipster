import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ITema, NewTema } from '../tema.model';

export type PartialUpdateTema = Partial<ITema> & Pick<ITema, 'id'>;

@Injectable()
export class TemasService {
  readonly temasParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly temasResource = httpResource<ITema[]>(() => {
    const params = this.temasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of tema that have been fetched. It is updated when the temasResource emits a new value.
   * In case of error while fetching the temas, the signal is set to an empty array.
   */
  readonly temas = computed(() => (this.temasResource.hasValue() ? this.temasResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/temas');
}

@Injectable({ providedIn: 'root' })
export class TemaService extends TemasService {
  protected readonly http = inject(HttpClient);

  create(tema: NewTema): Observable<ITema> {
    return this.http.post<ITema>(this.resourceUrl, tema);
  }

  update(tema: ITema): Observable<ITema> {
    return this.http.put<ITema>(`${this.resourceUrl}/${encodeURIComponent(this.getTemaIdentifier(tema))}`, tema);
  }

  partialUpdate(tema: PartialUpdateTema): Observable<ITema> {
    return this.http.patch<ITema>(`${this.resourceUrl}/${encodeURIComponent(this.getTemaIdentifier(tema))}`, tema);
  }

  find(id: number): Observable<ITema> {
    return this.http.get<ITema>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ITema[]>> {
    const options = createRequestOption(req);
    return this.http.get<ITema[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getTemaIdentifier(tema: Pick<ITema, 'id'>): number {
    return tema.id;
  }

  compareTema(o1: Pick<ITema, 'id'> | null, o2: Pick<ITema, 'id'> | null): boolean {
    return o1 && o2 ? this.getTemaIdentifier(o1) === this.getTemaIdentifier(o2) : o1 === o2;
  }

  addTemaToCollectionIfMissing<Type extends Pick<ITema, 'id'>>(
    temaCollection: Type[],
    ...temasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const temas: Type[] = temasToCheck.filter(isPresent);
    if (temas.length > 0) {
      const temaCollectionIdentifiers = temaCollection.map(temaItem => this.getTemaIdentifier(temaItem));
      const temasToAdd = temas.filter(temaItem => {
        const temaIdentifier = this.getTemaIdentifier(temaItem);
        if (temaCollectionIdentifiers.includes(temaIdentifier)) {
          return false;
        }
        temaCollectionIdentifiers.push(temaIdentifier);
        return true;
      });
      return [...temasToAdd, ...temaCollection];
    }
    return temaCollection;
  }
}
