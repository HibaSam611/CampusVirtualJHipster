import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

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

@Component({
  selector: 'jhi-tarea-update',
  templateUrl: './tarea-update.html',
  styleUrl: './tarea-update.scss', // <-- Estilos nuevos
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, RouterLink, QuillEditorComponent],
})
export class TareaUpdate implements OnInit {
  readonly isSaving = signal(false);
  readonly temaFijo = signal(false); // <-- Señal para ocultar el selector
  tarea: ITarea | null = null;

  temasSharedCollection = signal<ITema[]>([]);

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected tareaService = inject(TareaService);
  protected tareaFormService = inject(TareaFormService);
  protected temaService = inject(TemaService);
  protected activatedRoute = inject(ActivatedRoute);

  editForm: TareaFormGroup = this.tareaFormService.createTareaFormGroup();

  compareTema = (o1: ITema | null, o2: ITema | null): boolean => this.temaService.compareTema(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ tarea }) => {
      this.tarea = tarea;
      if (tarea) {
        this.updateForm(tarea);
      }

      this.loadRelationshipsOptions();
      this.preseleccionarTemaDesdeQueryParam(); // <-- Llamamos a la nueva función
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(
          new EventWithContent<AlertErrorModel>('campusVirtualMelitApp.error', { ...err, key: `error.file.${err.key}` }),
        ),
    });
  }

  previousState(): void {
    globalThis.history.back();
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
    this.previousState();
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

  // --- NUEVA FUNCIÓN PARA ATRAPAR EL TEMA DE LA URL ---
  protected preseleccionarTemaDesdeQueryParam(): void {
    if (this.tarea?.id !== null && this.tarea?.id !== undefined) {
      return;
    }

    const temaIdParam = this.activatedRoute.snapshot.queryParamMap.get('temaId');
    if (!temaIdParam) {
      return;
    }

    const temaId = Number(temaIdParam);
    if (Number.isNaN(temaId)) {
      return;
    }

    this.temaService.find(temaId).subscribe({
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
