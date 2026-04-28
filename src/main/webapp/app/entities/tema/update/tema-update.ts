/* eslint-disable @typescript-eslint/no-empty-function */
/* eslint-disable @typescript-eslint/no-unnecessary-condition */
/* eslint-disable @typescript-eslint/member-ordering */
import { HttpResponse } from '@angular/common/http';
import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ICurso } from 'app/entities/curso/curso.model';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { TemaService } from '../service/tema.service';
import { ITema } from '../tema.model';

import { TemaFormGroup, TemaFormService } from './tema-form.service';

@Component({
  selector: 'jhi-tema-update',
  templateUrl: './tema-update.html',
  imports: [TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class TemaUpdate implements OnInit {
  @Input() tema: ITema | null = null;
  @Input() cursoId: number | null = null;

  readonly isSaving = signal(false);
  readonly cursoFijo = signal(false);

  cursosSharedCollection = signal<ICurso[]>([]);

  protected temaService = inject(TemaService);
  protected temaFormService = inject(TemaFormService);
  protected cursoService = inject(CursoService);
  protected activeModal = inject(NgbActiveModal);

  editForm: TemaFormGroup = this.temaFormService.createTemaFormGroup();

  compareCurso = (o1: ICurso | null, o2: ICurso | null): boolean => this.cursoService.compareCurso(o1, o2);

  ngOnInit(): void {
    if (this.tema) {
      this.updateForm(this.tema);
    }
    this.loadRelationshipsOptions();
    this.preseleccionarCurso();
  }

  cancel(): void {
    this.activeModal.dismiss();
  }

  save(): void {
    this.isSaving.set(true);
    const tema = this.temaFormService.getTema(this.editForm);
    if (tema.id === null) {
      this.subscribeToSaveResponse(this.temaService.create(tema));
    } else {
      this.subscribeToSaveResponse(this.temaService.update(tema));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITema | null>): void {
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

  protected updateForm(tema: ITema): void {
    this.tema = tema;
    this.temaFormService.resetForm(this.editForm, tema);
    this.cursosSharedCollection.update(cursos => this.cursoService.addCursoToCollectionIfMissing<ICurso>(cursos, tema.curso));
  }

  protected loadRelationshipsOptions(): void {
    this.cursoService
      .query()
      .pipe(map((res: HttpResponse<ICurso[]>) => res.body ?? []))
      .pipe(map((cursos: ICurso[]) => this.cursoService.addCursoToCollectionIfMissing<ICurso>(cursos, this.tema?.curso)))
      .subscribe((cursos: ICurso[]) => this.cursosSharedCollection.set(cursos));
  }

  protected preseleccionarCurso(): void {
    if (this.tema?.id) return;
    if (!this.cursoId) return;

    this.cursoService.find(this.cursoId).subscribe({
      next: curso => {
        if (curso) {
          this.editForm.patchValue({ curso });
          this.cursosSharedCollection.update(cursos => this.cursoService.addCursoToCollectionIfMissing<ICurso>(cursos, curso));
          this.cursoFijo.set(true);
        }
      },
    });
  }
}
