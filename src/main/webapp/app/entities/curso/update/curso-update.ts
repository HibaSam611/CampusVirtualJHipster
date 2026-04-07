/* eslint-disable @typescript-eslint/member-ordering */
import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal, Input } from '@angular/core';
import { ReactiveFormsModule, Validators } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ICurso } from '../curso.model';
import { CursoService } from '../service/curso.service';
import { CursoFormGroup, CursoFormService } from './curso-form.service';
import { AccountService } from 'app/core/auth/account.service';
import { NgClass, UpperCasePipe } from '@angular/common';

@Component({
  selector: 'jhi-curso-update',
  templateUrl: './curso-update.html',
  standalone: true,
  imports: [
    TranslateDirective,
    TranslateModule,
    FontAwesomeModule,
    AlertError,
    ReactiveFormsModule,
    FormatMediumDatetimePipe,
    NgClass,
    UpperCasePipe,
  ],
})
// ... (mismos imports de antes)
export class CursoUpdate implements OnInit {
  @Input() curso: ICurso | null = null;

  readonly isSaving = signal(false);
  usersSharedCollection = signal<IUser[]>([]);

  protected activeModal = inject(NgbActiveModal);
  protected cursoService = inject(CursoService);
  protected cursoFormService = inject(CursoFormService);
  protected userService = inject(UserService);
  protected accountService = inject(AccountService);

  editForm: CursoFormGroup = this.cursoFormService.createCursoFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    if (this.curso) {
      this.updateForm(this.curso);
    } else {
      // ✅ CORRECCIÓN 1: Formateamos Dayjs a string para que el FormControl no se queje
      // El formato 'YYYY-MM-DDTHH:mm' es el que espera el input datetime-local
      this.editForm.patchValue({
        fechaCreacion: dayjs().format('YYYY-MM-DDTHH:mm'),
      });
    }

    this.configurePublicoPrivadoBehavior();
    this.loadRelationshipsOptions();
  }

  cancel(): void {
    this.activeModal.dismiss();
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
    // eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
    if (curso.id === null || curso.id === undefined) {
      this.subscribeToSaveResponse(this.cursoService.create(curso));
    } else {
      this.subscribeToSaveResponse(this.cursoService.update(curso));
    }
  }

  // ✅ CORRECCIÓN 2: Cambiamos el tipo esperado de Observable<HttpResponse<ICurso>> a Observable<ICurso>
  // Tu cursoService.create/update devuelve el objeto directamente (ICurso), no el Response completo.
  protected subscribeToSaveResponse(result: Observable<ICurso>): void {
    result.pipe(finalize(() => this.isSaving.set(false))).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.activeModal.close('saved');
  }

  protected onSaveError(): void {
    // Manejo de errores
  }

  protected updateForm(curso: ICurso): void {
    this.cursoFormService.resetForm(this.editForm, curso);
    if (curso.profesor || (curso.alumnoses && curso.alumnoses.length > 0)) {
      this.usersSharedCollection.update(users =>
        this.userService.addUserToCollectionIfMissing<IUser>(users, curso.profesor, ...(curso.alumnoses ?? [])),
      );
    }
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .subscribe((users: IUser[]) => {
        this.usersSharedCollection.set(
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.curso?.profesor, ...(this.curso?.alumnoses ?? [])),
        );

        if (!this.curso?.id) {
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
    if (!contrasenaControl) return;

    if (esPublico === false) {
      contrasenaControl.setValidators([Validators.required]);
    } else {
      contrasenaControl.clearValidators();
    }
    contrasenaControl.updateValueAndValidity({ emitEvent: false });
  }
}
