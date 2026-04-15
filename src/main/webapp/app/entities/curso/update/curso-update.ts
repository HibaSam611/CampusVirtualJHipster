/* eslint-disable @typescript-eslint/no-unnecessary-condition */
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

  profesoresCollection = signal<IUser[]>([]);
  alumnosCollection = signal<IUser[]>([]);
  textoBusquedaAlumnos = signal('');
  alumnosSeleccionadosVista: IUser[] = [];

  alumnosFiltrados = computed(() => {
    const texto = this.textoBusquedaAlumnos().toLowerCase().trim();
    if (!texto) return this.alumnosCollection();
    return this.alumnosCollection().filter(a => a.login?.toLowerCase().includes(texto));
  });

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
      this.alumnosSeleccionadosVista = [...(this.curso.alumnoses ?? [])];
    } else {
      this.editForm.patchValue({
        fechaCreacion: dayjs().format('YYYY-MM-DDTHH:mm'),
        alumnoses: [],
      });
    }

    this.configurePublicoPrivadoBehavior();
    this.loadRelationshipsOptions();
  }

  onBuscarAlumno(event: Event): void {
    const texto = (event.target as HTMLInputElement).value;
    this.textoBusquedaAlumnos.set(texto);
  }

  estaMatriculado(alumnoId: number): boolean {
    return this.alumnosSeleccionadosVista.some(a => a.id === alumnoId);
  }

  seleccionarAlumno(alumno: IUser): void {
    if (!this.estaMatriculado(alumno.id)) {
      this.alumnosSeleccionadosVista.push(alumno);
      const currentAlumnos = this.editForm.get('alumnoses')?.value ?? [];
      this.editForm.get('alumnoses')?.setValue([...currentAlumnos, alumno]);
    }
  }

  quitarAlumno(alumnoId: number): void {
    this.alumnosSeleccionadosVista = this.alumnosSeleccionadosVista.filter(a => a.id !== alumnoId);
    const currentAlumnos = this.editForm.get('alumnoses')?.value ?? [];
    this.editForm.get('alumnoses')?.setValue(currentAlumnos.filter((a: IUser) => a.id !== alumnoId));
  }

  // ========================================================================
  // IMAGEN DE PORTADA DEL CURSO
  // ========================================================================

  readonly isUploadingImagen = signal(false);
  readonly imagenError = signal<string | null>(null);

  /** URL servida por el backend para previsualizar la imagen guardada. */
  imagenPreviewUrl(): string | null {
    const ruta = this.editForm.get('rutaImagen')?.value;
    if (!ruta) return null;
    return this.applicationConfigService.getEndpointFor(`api/content/cursos/${ruta}`);
  }

  onImagenSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    // Validaciones cliente (el back también valida, esto es solo feedback rápido)
    if (!file.type.startsWith('image/')) {
      this.imagenError.set('El archivo debe ser una imagen.');
      input.value = '';
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      this.imagenError.set('La imagen no puede pesar más de 5 MB.');
      input.value = '';
      return;
    }

    this.imagenError.set(null);
    this.isUploadingImagen.set(true);

    const formData = new FormData();
    formData.append('file', file);

    const url = this.applicationConfigService.getEndpointFor('api/cursos/upload-imagen');
    this.http.post<{ rutaImagen: string }>(url, formData).subscribe({
      next: res => {
        this.editForm.get('rutaImagen')?.setValue(res.rutaImagen);
        this.editForm.get('rutaImagen')?.markAsDirty();
        this.isUploadingImagen.set(false);
      },
      error: () => {
        this.imagenError.set('No se pudo subir la imagen. Inténtalo de nuevo.');
        this.isUploadingImagen.set(false);
      },
    });

    // Reset para poder volver a seleccionar el mismo archivo si hace falta
    input.value = '';
  }

  quitarImagen(): void {
    this.editForm.get('rutaImagen')?.setValue(null);
    this.editForm.get('rutaImagen')?.markAsDirty();
    this.imagenError.set(null);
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

  protected onSaveError(): void {}

  protected updateForm(curso: ICurso): void {
    this.cursoFormService.resetForm(this.editForm, curso);
  }

  protected loadRelationshipsOptions(): void {
    const urlProfes = this.applicationConfigService.getEndpointFor('api/cursos/profesores-disponibles');
    this.http.get<IUser[]>(urlProfes).subscribe(profes => {
      this.profesoresCollection.set(this.userService.addUserToCollectionIfMissing<IUser>(profes, this.curso?.profesor));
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

    const urlAlumnos = this.applicationConfigService.getEndpointFor('api/cursos/alumnos-disponibles');
    this.http.get<IUser[]>(urlAlumnos).subscribe(alumnos => {
      this.alumnosCollection.set(this.userService.addUserToCollectionIfMissing<IUser>(alumnos, ...(this.curso?.alumnoses ?? [])));
    });
  }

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
