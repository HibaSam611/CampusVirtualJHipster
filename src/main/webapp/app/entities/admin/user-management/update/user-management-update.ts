/* eslint-disable @typescript-eslint/no-unnecessary-type-arguments */
/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable @typescript-eslint/no-unnecessary-condition */
import { Component, OnInit, computed, inject, signal, Input } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { NgClass, UpperCasePipe } from '@angular/common';

import { LANGUAGES } from 'app/config/language.constants';
import { AlertError } from 'app/shared/alert/alert-error';
import { FindLanguageFromKeyPipe, TranslateDirective } from 'app/shared/language';
import { AuthorityService } from '../../authority/service/authority.service';
import { UserManagementService } from '../service/user-management.service';
import { IUserManagement } from '../user-management.model';
import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import {
  faUserPlus,
  faBan,
  faSave,
  faIdBadge,
  faEnvelope,
  faSignature,
  faLanguage,
  faUsersCog,
  faPowerOff,
  faCheck,
  faLock,
  faTimes,
} from '@fortawesome/free-solid-svg-icons';

const newUser: IUserManagement = {
  langKey: 'es',
  activated: true,
} as IUserManagement;

@Component({
  selector: 'jhi-user-management-update',
  standalone: true,
  templateUrl: './user-management-update.html',
  imports: [
    FindLanguageFromKeyPipe,
    TranslateDirective,
    TranslateModule,
    FontAwesomeModule,
    AlertError,
    ReactiveFormsModule,
    NgClass,
    UpperCasePipe,
  ],
})
export class UserManagementUpdate implements OnInit {
  // Recibimos el usuario directamente desde el modalService
  @Input() userManagement?: IUserManagement;

  languages = LANGUAGES;
  readonly isSaving = signal(false);

  editForm = new FormGroup({
    id: new FormControl<number | null>(null),
    login: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.minLength(1),
        Validators.maxLength(50),
        Validators.pattern('^[a-zA-Z0-9!$&*+=?^_`{|}~.-]+@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$|^[_.@A-Za-z0-9-]+$'),
      ],
    }),
    firstName: new FormControl('', { validators: [Validators.maxLength(50)] }),
    lastName: new FormControl('', { validators: [Validators.maxLength(50)] }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.minLength(5), Validators.maxLength(254), Validators.email],
    }),
    activated: new FormControl(true, { nonNullable: true }),
    langKey: new FormControl('es', { nonNullable: true }),
    authorities: new FormControl<any>('', { nonNullable: true }), // Cambiado a string (any) para selección única
  });

  private readonly activeModal = inject(NgbActiveModal);
  private readonly authorityService = inject(AuthorityService);
  private readonly userService = inject(UserManagementService);

  readonly authorities = computed(() => this.authorityService.authorities().map(authority => authority.name));

  constructor() {
    this.authorityService.authoritiesParams.set({});
    inject(FaIconLibrary).addIcons(
      faUserPlus,
      faIdBadge,
      faEnvelope,
      faSignature,
      faLanguage,
      faUsersCog,
      faPowerOff,
      faCheck,
      faLock,
      faBan,
      faSave,
      faTimes,
    );
  }

  ngOnInit(): void {
    // Si recibimos un usuario, reseteamos el formulario cargando solo el primer rol
    if (this.userManagement) {
      this.editForm.reset({
        ...this.userManagement,
        authorities: this.userManagement.authorities?.[0] as any,
      });
    } else {
      this.editForm.reset(newUser);
    }
  }

  cancel(): void {
    this.activeModal.dismiss();
  }

  save(): void {
    this.isSaving.set(true);
    const formData = this.editForm.getRawValue();
    // Convertimos el rol único en un array para cumplir con el modelo del backend
    const user: IUserManagement = {
      ...formData,
      authorities: formData.authorities ? [formData.authorities as unknown as string] : [],
    };

    if (user.id === null || user.id === undefined) {
      this.userService.create(user).subscribe({
        next: () => this.onSaveSuccess(),
        error: () => this.onSaveError(),
      });
    } else {
      this.userService.update(user).subscribe({
        next: () => this.onSaveSuccess(),
        error: () => this.onSaveError(),
      });
    }
  }

  private onSaveSuccess(): void {
    this.isSaving.set(false);
    this.activeModal.close('saved');
  }

  private onSaveError(): void {
    this.isSaving.set(false);
  }
}
