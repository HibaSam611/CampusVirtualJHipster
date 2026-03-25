import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date'; // <-- 1. IMPORTAMOS EL FORMATO DE FECHA
import { ICurso } from '../curso.model';
import { CursoService } from '../service/curso.service';
import { CursoFormGroup, CursoFormService } from './curso-form.service';
import { AccountService } from 'app/core/auth/account.service';

@Component({
  selector: 'jhi-curso-update',
  templateUrl: './curso-update.html',
  standalone: true,
  // 2. AÑADIMOS EL PIPE A LOS IMPORTS DEL COMPONENTE
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, FormatMediumDatetimePipe],
})
export class CursoUpdate implements OnInit {
  readonly isSaving = signal(false);
  curso: ICurso | null = null;

  usersSharedCollection = signal<IUser[]>([]);

  protected cursoService = inject(CursoService);
  protected cursoFormService = inject(CursoFormService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);
  protected accountService = inject(AccountService);

  editForm: CursoFormGroup = this.cursoFormService.createCursoFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ curso }) => {
      this.curso = curso;
      if (curso) {
        this.updateForm(curso);
      }

      this.configurePublicoPrivadoBehavior();
      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);

    if (this.editForm.get('esPublico')?.value === true) {
      this.editForm.get('contrasenaAcceso')?.setValue(null);
    }

    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      this.isSaving.set(false);
      return;
    }

    const curso = this.cursoFormService.getCurso(this.editForm);
    if (curso.id === null) {
      this.subscribeToSaveResponse(this.cursoService.create(curso));
    } else {
      this.subscribeToSaveResponse(this.cursoService.update(curso));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ICurso | null>): void {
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

  protected updateForm(curso: ICurso): void {
    this.curso = curso;
    this.cursoFormService.resetForm(this.editForm, curso);

    this.usersSharedCollection.update(users =>
      this.userService.addUserToCollectionIfMissing<IUser>(users, curso.profesor, ...(curso.alumnoses ?? [])),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.curso?.profesor, ...(this.curso?.alumnoses ?? [])),
        ),
      )
      .subscribe((users: IUser[]) => {
        this.usersSharedCollection.set(users);

        // LÓGICA DE NEGOCIO PARA NUEVOS CURSOS
        if (!this.curso?.id) {
          // 3. FORMATEAMOS LA FECHA A TEXTO PARA QUE EL FORMULARIO NO EXPLOTE
          this.editForm.patchValue({ fechaCreacion: dayjs().format('YYYY-MM-DDTHH:mm') });

          this.accountService.identity().subscribe(account => {
            if (account && !this.editForm.get('profesor')?.value) {
              const currentUser = users.find(u => u.login === account.login);
              if (currentUser) {
                this.editForm.get('profesor')?.setValue(currentUser);
              }
            }
          });
        }
      });
  }

  private configurePublicoPrivadoBehavior(): void {
    const esPublicoControl = this.editForm.get('esPublico');
    const contrasenaControl = this.editForm.get('contrasenaAcceso');

    this.updateContrasenaValidators(esPublicoControl?.value);

    esPublicoControl?.valueChanges.subscribe(esPublico => {
      this.updateContrasenaValidators(esPublico);

      if (esPublico === true) {
        contrasenaControl?.setValue(null);
      }
    });
  }

  private updateContrasenaValidators(esPublico: boolean | null | undefined): void {
    const contrasenaControl = this.editForm.get('contrasenaAcceso');

    if (!contrasenaControl) {
      return;
    }

    if (esPublico === false) {
      contrasenaControl.setValidators([Validators.required]);
    } else {
      contrasenaControl.clearValidators();
    }

    contrasenaControl.updateValueAndValidity({ emitEvent: false });
  }
}
