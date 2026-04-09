/* eslint-disable @typescript-eslint/member-ordering */
import { HttpResponse, HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal, computed, Input } from '@angular/core';
import { ReactiveFormsModule, Validators } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';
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
import { ApplicationConfigService } from 'app/core/config/application-config.service';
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
export class CursoUpdate implements OnInit {
  @Input() curso: ICurso | null = null;

  readonly isSaving = signal(false);

  // 🌟 VARIABLES PARA LAS LISTAS DE USUARIOS
  profesoresCollection = signal<IUser[]>([]);
  alumnosCollection = signal<IUser[]>([]);
  textoBusquedaAlumnos = signal('');

  // 🌟 COMPUTADO PARA EL BUSCADOR EN TIEMPO REAL
  alumnosFiltrados = computed(() => {
    const texto = this.textoBusquedaAlumnos().toLowerCase();
    if (!texto) return this.alumnosCollection();
    return this.alumnosCollection().filter(a => a.login?.toLowerCase().includes(texto));
  });

  // 🌟 INYECCIÓN DE DEPENDENCIAS
  protected activeModal = inject(NgbActiveModal);
  protected cursoService = inject(CursoService);
  protected cursoFormService = inject(CursoFormService);
  protected userService = inject(UserService);
  protected accountService = inject(AccountService);
  protected http = inject(HttpClient);
  protected applicationConfigService = inject(ApplicationConfigService);

  editForm: CursoFormGroup = this.cursoFormService.createCursoFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    if (this.curso) {
      this.updateForm(this.curso);
    } else {
      // Formateamos Dayjs a string para que el FormControl no de error en navegadores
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

    if (curso.id === null || curso.id === undefined) {
      this.subscribeToSaveResponse(this.cursoService.create(curso));
    } else {
      this.subscribeToSaveResponse(this.cursoService.update(curso));
    }
  }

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
    // Aquí puedes meter una alerta si quieres que avise de fallo al guardar
  }

  protected updateForm(curso: ICurso): void {
    this.cursoFormService.resetForm(this.editForm, curso);
  }

  // 🌟 AQUÍ ESTÁ LA MAGIA: Llamadas directas a los endpoints filtrados
  protected loadRelationshipsOptions(): void {
    // 1. Cargar Profesores
    const urlProfes = this.applicationConfigService.getEndpointFor('api/cursos/profesores-disponibles');
    this.http.get<IUser[]>(urlProfes).subscribe(profes => {
      this.profesoresCollection.set(this.userService.addUserToCollectionIfMissing<IUser>(profes, this.curso?.profesor));

      // Autoseleccionar si el que crea el curso es un profesor
      if (!this.curso?.id) {
        this.accountService.identity().subscribe(account => {
          if (account && !this.editForm.get('profesor')?.value) {
            const currentUser = profes.find(u => u.login === account.login);
            if (currentUser) {
              this.editForm.get('profesor')?.setValue(currentUser);
            }
          }
        });
      }
    });

    // 2. Cargar Alumnos
    const urlAlumnos = this.applicationConfigService.getEndpointFor('api/cursos/alumnos-disponibles');
    this.http.get<IUser[]>(urlAlumnos).subscribe(alumnos => {
      this.alumnosCollection.set(this.userService.addUserToCollectionIfMissing<IUser>(alumnos, ...(this.curso?.alumnoses ?? [])));
    });
  }

  // 🌟 UTILIDAD PARA LA VISTA HTML
  isProfesorOnly(): boolean {
    return this.accountService.hasAnyAuthority(['ROLE_PROFESOR']) && !this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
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
