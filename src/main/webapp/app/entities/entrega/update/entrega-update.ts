import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { EstadoEntrega } from 'app/entities/enumerations/estado-entrega.model';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IEntrega } from '../entrega.model';
import { EntregaService } from '../service/entrega.service';

import { EntregaFormGroup, EntregaFormService } from './entrega-form.service';
import { AlertErrorModel } from 'app/shared/alert/alert-error.model';
import { UserService } from 'app/entities/user/service/user.service';

@Component({
  selector: 'jhi-entrega-update',
  templateUrl: './entrega-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class EntregaUpdate implements OnInit {
  readonly isSaving = signal(false);
  entrega: IEntrega | null = null;
  estadoEntregaValues = Object.keys(EstadoEntrega);

  tareasSharedCollection = signal<ITarea[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected entregaService = inject(EntregaService);
  protected entregaFormService = inject(EntregaFormService);
  protected tareaService = inject(TareaService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EntregaFormGroup = this.entregaFormService.createEntregaFormGroup();

  compareTarea = (o1: ITarea | null, o2: ITarea | null): boolean => this.tareaService.compareTarea(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ entrega }) => {
      this.entrega = entrega;
      if (entrega) {
        this.updateForm(entrega);
      }

      this.loadRelationshipsOptions();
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
    const entrega = this.entregaFormService.getEntrega(this.editForm);
    if (entrega.id === null) {
      this.subscribeToSaveResponse(this.entregaService.create(entrega));
    } else {
      this.subscribeToSaveResponse(this.entregaService.update(entrega));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEntrega | null>): void {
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

  protected updateForm(entrega: IEntrega): void {
    this.entrega = entrega;
    this.entregaFormService.resetForm(this.editForm, entrega);

    this.tareasSharedCollection.update(tareas => this.tareaService.addTareaToCollectionIfMissing<ITarea>(tareas, entrega.tarea));
    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, entrega.alumno));
  }

  protected loadRelationshipsOptions(): void {
    this.tareaService
      .query()
      .pipe(map((res: HttpResponse<ITarea[]>) => res.body ?? []))
      .pipe(map((tareas: ITarea[]) => this.tareaService.addTareaToCollectionIfMissing<ITarea>(tareas, this.entrega?.tarea)))
      .subscribe((tareas: ITarea[]) => this.tareasSharedCollection.set(tareas));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.entrega?.alumno)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
