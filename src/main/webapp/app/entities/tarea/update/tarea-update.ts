/* eslint-disable @typescript-eslint/no-unnecessary-condition */
/* eslint-disable @typescript-eslint/no-empty-function */
/* eslint-disable @typescript-eslint/member-ordering */
import { HttpResponse } from '@angular/common/http';
import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { TemaService } from 'app/entities/tema/service/tema.service';
import { ITema } from 'app/entities/tema/tema.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { AlertErrorModel } from 'app/shared/alert/alert-error.model';
import { TranslateDirective } from 'app/shared/language';
import { TareaService } from '../service/tarea.service';
import { ITarea } from '../tarea.model';

import { TareaFormGroup, TareaFormService } from './tarea-form.service';
import { QuillEditorComponent } from 'ngx-quill';

import dayjs from 'dayjs/esm';

@Component({
  selector: 'jhi-tarea-update',
  templateUrl: './tarea-update.html',
  imports: [TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, QuillEditorComponent],
})
export class TareaUpdate implements OnInit {
  @Input() tarea: ITarea | null = null;
  @Input() temaId: number | null = null;

  readonly isSaving = signal(false);
  readonly temaFijo = signal(false);

  temasSharedCollection = signal<ITema[]>([]);

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected tareaService = inject(TareaService);
  protected tareaFormService = inject(TareaFormService);
  protected temaService = inject(TemaService);
  protected activeModal = inject(NgbActiveModal);

  editForm: TareaFormGroup = this.tareaFormService.createTareaFormGroup();

  fechaMinima = dayjs().format('YYYY-MM-DDTHH:mm');

  compareTema = (o1: ITema | null, o2: ITema | null): boolean => this.temaService.compareTema(o1, o2);

  ngOnInit(): void {
    if (this.tarea) {
      this.updateForm(this.tarea);
    }
    this.loadRelationshipsOptions();
    this.preseleccionarTema();
  }

  cancel(): void {
    this.activeModal.dismiss();
  }

  save(): void {
    this.isSaving.set(true);
    const tarea = this.tareaFormService.getTarea(this.editForm);
    if (tarea.id === null) {
      this.subscribeToSaveResponse(this.tareaService.create(tarea));
    } else {
      this.subscribeToSaveResponse(this.tareaService.update(tarea));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITarea | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.activeModal.close('saved');
  }

  protected onSaveError(): void {}

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(tarea: ITarea): void {
    this.tarea = tarea;
    this.tareaFormService.resetForm(this.editForm, tarea);
    this.temasSharedCollection.update(temas => this.temaService.addTemaToCollectionIfMissing<ITema>(temas, tarea.tema));
  }

  protected loadRelationshipsOptions(): void {
    this.temaService
      .query()
      .pipe(map((res: HttpResponse<ITema[]>) => res.body ?? []))
      .pipe(map((temas: ITema[]) => this.temaService.addTemaToCollectionIfMissing<ITema>(temas, this.tarea?.tema)))
      .subscribe((temas: ITema[]) => this.temasSharedCollection.set(temas));
  }

  protected preseleccionarTema(): void {
    if (this.tarea?.id) return;
    if (!this.temaId) return;

    this.temaService.find(this.temaId).subscribe({
      next: tema => {
        if (tema) {
          this.editForm.patchValue({ tema });
          this.temasSharedCollection.update(temas => this.temaService.addTemaToCollectionIfMissing<ITema>(temas, tema));
          this.temaFijo.set(true);
        }
      },
    });
  }
}
