import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IMaterial, NewMaterial } from '../material.model';

export type PartialUpdateMaterial = Partial<IMaterial> & Pick<IMaterial, 'id'>;

@Injectable()
export class MaterialsService {
  readonly materialsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly materialsResource = httpResource<IMaterial[]>(() => {
    const params = this.materialsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of material that have been fetched. It is updated when the materialsResource emits a new value.
   * In case of error while fetching the materials, the signal is set to an empty array.
   */
  readonly materials = computed(() => (this.materialsResource.hasValue() ? this.materialsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/materials');
}

@Injectable({ providedIn: 'root' })
export class MaterialService extends MaterialsService {
  protected readonly http = inject(HttpClient);

  create(material: NewMaterial): Observable<IMaterial> {
    return this.http.post<IMaterial>(this.resourceUrl, material);
  }

  update(material: IMaterial): Observable<IMaterial> {
    return this.http.put<IMaterial>(`${this.resourceUrl}/${encodeURIComponent(this.getMaterialIdentifier(material))}`, material);
  }

  partialUpdate(material: PartialUpdateMaterial): Observable<IMaterial> {
    return this.http.patch<IMaterial>(`${this.resourceUrl}/${encodeURIComponent(this.getMaterialIdentifier(material))}`, material);
  }

  find(id: number): Observable<IMaterial> {
    return this.http.get<IMaterial>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IMaterial[]>> {
    const options = createRequestOption(req);
    return this.http.get<IMaterial[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getMaterialIdentifier(material: Pick<IMaterial, 'id'>): number {
    return material.id;
  }

  compareMaterial(o1: Pick<IMaterial, 'id'> | null, o2: Pick<IMaterial, 'id'> | null): boolean {
    return o1 && o2 ? this.getMaterialIdentifier(o1) === this.getMaterialIdentifier(o2) : o1 === o2;
  }

  addMaterialToCollectionIfMissing<Type extends Pick<IMaterial, 'id'>>(
    materialCollection: Type[],
    ...materialsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const materials: Type[] = materialsToCheck.filter(isPresent);
    if (materials.length > 0) {
      const materialCollectionIdentifiers = materialCollection.map(materialItem => this.getMaterialIdentifier(materialItem));
      const materialsToAdd = materials.filter(materialItem => {
        const materialIdentifier = this.getMaterialIdentifier(materialItem);
        if (materialCollectionIdentifiers.includes(materialIdentifier)) {
          return false;
        }
        materialCollectionIdentifiers.push(materialIdentifier);
        return true;
      });
      return [...materialsToAdd, ...materialCollection];
    }
    return materialCollection;
  }

  uploadFile(file: File, temaId: number, titulo: string): Observable<HttpResponse<IMaterial>> {
    const formData: FormData = new FormData();
    formData.append('file', file);
    formData.append('temaId', temaId.toString());
    formData.append('titulo', titulo);

    return this.http.post<IMaterial>(`${this.resourceUrl}/upload`, formData, { observe: 'response' });
  }

  downloadFile(id: number): Observable<Blob> {
    return this.http.get(`${this.resourceUrl}/download/${id}`, { responseType: 'blob' });
  }
}
