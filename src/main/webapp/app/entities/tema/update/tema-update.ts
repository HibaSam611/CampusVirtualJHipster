import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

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
  styleUrl: './tema-update.scss', // <-- Añadimos los estilos
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, RouterLink],
})
export class TemaUpdate implements OnInit {
  readonly isSaving = signal(false);
  readonly cursoFijo = signal(false); // <-- NUEVA SEÑAL: ¿Viene el curso por URL?
  tema: ITema | null = null;

  cursosSharedCollection = signal<ICurso[]>([]);

  protected temaService = inject(TemaService);
  protected temaFormService = inject(TemaFormService);
  protected cursoService = inject(CursoService);
  protected activatedRoute = inject(ActivatedRoute);

  editForm: TemaFormGroup = this.temaFormService.createTemaFormGroup();

  compareCurso = (o1: ICurso | null, o2: ICurso | null): boolean => this.cursoService.compareCurso(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ tema }) => {
      this.tema = tema;
      if (tema) {
        this.updateForm(tema);
      }

      this.loadRelationshipsOptions();
      this.preseleccionarCursoDesdeQueryParam();
    });
  }

  previousState(): void {
    globalThis.history.back();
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
    this.previousState();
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

  protected preseleccionarCursoDesdeQueryParam(): void {
    // Si estamos editando un tema que ya existe, no hacemos nada
    if (this.tema?.id !== null && this.tema?.id !== undefined) {
      return;
    }

    const cursoIdParam = this.activatedRoute.snapshot.queryParamMap.get('cursoId');
    if (!cursoIdParam) {
      return;
    }

    const cursoId = Number(cursoIdParam);
    if (Number.isNaN(cursoId)) {
      return;
    }

    // Aquí estaba el fallo, sacamos el res.body en lugar de inyectar toda la respuesta
    // Como la respuesta ya es el Curso directo, no usamos .body
    this.cursoService.find(cursoId).subscribe({
      next: curso => {
        if (curso) {
          this.editForm.patchValue({ curso });
          this.cursosSharedCollection.update(cursos => this.cursoService.addCursoToCollectionIfMissing<ICurso>(cursos, curso));
          // Activamos la bandera para ocultar el selector en el HTML
          this.cursoFijo.set(true);
        }
      },
    });
  }
}
