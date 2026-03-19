import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { TemaService } from 'app/entities/tema/service/tema.service';
import { ITema } from 'app/entities/tema/tema.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IMaterial } from '../material.model';
import { MaterialService } from '../service/material.service';

import { MaterialFormGroup, MaterialFormService } from './material-form.service';

@Component({
  selector: 'jhi-material-update',
  templateUrl: './material-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class MaterialUpdate implements OnInit {
  readonly isSaving = signal(false);
  material: IMaterial | null = null;

  temasSharedCollection = signal<ITema[]>([]);

  protected materialService = inject(MaterialService);
  protected materialFormService = inject(MaterialFormService);
  protected temaService = inject(TemaService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: MaterialFormGroup = this.materialFormService.createMaterialFormGroup();

  compareTema = (o1: ITema | null, o2: ITema | null): boolean => this.temaService.compareTema(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ material }) => {
      this.material = material;
      if (material) {
        this.updateForm(material);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const material = this.materialFormService.getMaterial(this.editForm);
    if (material.id === null) {
      this.subscribeToSaveResponse(this.materialService.create(material));
    } else {
      this.subscribeToSaveResponse(this.materialService.update(material));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IMaterial | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(material: IMaterial): void {
    this.material = material;
    this.materialFormService.resetForm(this.editForm, material);

    this.temasSharedCollection.update(temas => this.temaService.addTemaToCollectionIfMissing<ITema>(temas, material.tema));
  }

  protected loadRelationshipsOptions(): void {
    this.temaService
      .query()
      .pipe(map((res: HttpResponse<ITema[]>) => res.body ?? []))
      .pipe(map((temas: ITema[]) => this.temaService.addTemaToCollectionIfMissing<ITema>(temas, this.material?.tema)))
      .subscribe((temas: ITema[]) => this.temasSharedCollection.set(temas));
  }
}
