import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ICurso, NewCurso } from '../curso.model';

export type PartialUpdateCurso = Partial<ICurso> & Pick<ICurso, 'id'>;

type RestOf<T extends ICurso | NewCurso> = Omit<T, 'fechaCreacion'> & {
  fechaCreacion?: string | null;
};

export type RestCurso = RestOf<ICurso>;
export type NewRestCurso = RestOf<NewCurso>;
export type PartialUpdateRestCurso = RestOf<PartialUpdateCurso>;

@Injectable()
export class CursosService {
  readonly cursosParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly cursosResource = httpResource<RestCurso[]>(() => {
    const params = this.cursosParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  readonly cursos = computed(() =>
    (this.cursosResource.hasValue() ? this.cursosResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  readonly cursosDisponiblesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );

  readonly cursosDisponiblesResource = httpResource<RestCurso[]>(() => {
    const params = this.cursosDisponiblesParams();
    if (!params) return undefined;
    return { url: `${this.resourceUrl}/disponibles`, params };
  });

  readonly cursosDisponibles = computed(() =>
    (this.cursosDisponiblesResource.hasValue() ? this.cursosDisponiblesResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/cursos');

  protected convertValueFromServer(restCurso: RestCurso): ICurso {
    return {
      ...restCurso,
      fechaCreacion: restCurso.fechaCreacion ? dayjs(restCurso.fechaCreacion) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class CursoService extends CursosService {
  protected readonly http = inject(HttpClient);

  create(curso: NewCurso): Observable<ICurso> {
    const copy = this.convertValueFromClient(curso);
    return this.http.post<RestCurso>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(curso: ICurso): Observable<ICurso> {
    const copy = this.convertValueFromClient(curso);
    return this.http
      .put<RestCurso>(`${this.resourceUrl}/${encodeURIComponent(this.getCursoIdentifier(curso))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(curso: PartialUpdateCurso): Observable<ICurso> {
    const copy = this.convertValueFromClient(curso);
    return this.http
      .patch<RestCurso>(`${this.resourceUrl}/${encodeURIComponent(this.getCursoIdentifier(curso))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ICurso> {
    return this.http.get<RestCurso>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ICurso[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCurso[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }
  queryMisCursos(req?: any): Observable<HttpResponse<ICurso[]>> {
    const options = createRequestOption(req);
    return this.http.get<ICurso[]>(this.applicationConfigService.getEndpointFor('api/cursos/profesor/mis-cursos'), {
      params: options,
      observe: 'response',
    });
  }

  getMiMochila(req?: any): Observable<HttpResponse<ICurso[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCurso[]>(`${this.resourceUrl}/mi-mochila`, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  matricular(id: number, contrasena?: string): Observable<ICurso> {
    const body = contrasena ? { contrasena } : {};
    return this.http
      .post<RestCurso>(`${this.resourceUrl}/${encodeURIComponent(id)}/matricular`, body)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getCursoIdentifier(curso: Pick<ICurso, 'id'>): number {
    return curso.id;
  }

  compareCurso(o1: Pick<ICurso, 'id'> | null, o2: Pick<ICurso, 'id'> | null): boolean {
    return o1 && o2 ? this.getCursoIdentifier(o1) === this.getCursoIdentifier(o2) : o1 === o2;
  }

  expulsarAlumno(cursoId: number, alumnoId: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.applicationConfigService.getEndpointFor('api/cursos')}/${cursoId}/alumnos/${alumnoId}`, {
      observe: 'response',
    });
  }

  addCursoToCollectionIfMissing<Type extends Pick<ICurso, 'id'>>(
    cursoCollection: Type[],
    ...cursosToCheck: (Type | null | undefined)[]
  ): Type[] {
    const cursos: Type[] = cursosToCheck.filter(isPresent);
    if (cursos.length > 0) {
      const cursoCollectionIdentifiers = cursoCollection.map(cursoItem => this.getCursoIdentifier(cursoItem));
      const cursosToAdd = cursos.filter(cursoItem => {
        const cursoIdentifier = this.getCursoIdentifier(cursoItem);
        if (cursoCollectionIdentifiers.includes(cursoIdentifier)) {
          return false;
        }
        cursoCollectionIdentifiers.push(cursoIdentifier);
        return true;
      });
      return [...cursosToAdd, ...cursoCollection];
    }
    return cursoCollection;
  }

  protected convertValueFromClient<T extends ICurso | NewCurso | PartialUpdateCurso>(curso: T): RestOf<T> {
    return {
      ...curso,
      fechaCreacion: curso.fechaCreacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestCurso): ICurso {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestCurso[]): ICurso[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
