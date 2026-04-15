import { Component, OnInit, inject, signal, ChangeDetectorRef } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

import { TranslateModule, TranslateService } from '@ngx-translate/core';

import { LANGUAGES } from 'app/config/language.constants';
import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { FindLanguageFromKeyPipe, TranslateDirective } from 'app/shared/language';
import { FaIconComponent } from '@fortawesome/angular-fontawesome';

const initialAccount: Account = {} as Account;

@Component({
  selector: 'jhi-settings',
  standalone: true,
  imports: [TranslateDirective, TranslateModule, FindLanguageFromKeyPipe, AlertError, ReactiveFormsModule, FaIconComponent],
  templateUrl: './settings.html',
})
export default class Settings implements OnInit {
  readonly success = signal(false);
  languages = LANGUAGES;

  settingsForm = new FormGroup({
    firstName: new FormControl(initialAccount.firstName, {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(1), Validators.maxLength(50)],
    }),
    lastName: new FormControl(initialAccount.lastName, {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(1), Validators.maxLength(50)],
    }),
    email: new FormControl(initialAccount.email, {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(5), Validators.maxLength(254), Validators.email],
    }),
    langKey: new FormControl(initialAccount.langKey, { nonNullable: true }),
    activated: new FormControl(initialAccount.activated, { nonNullable: true }),
    authorities: new FormControl(initialAccount.authorities, { nonNullable: true }),
    imageUrl: new FormControl(initialAccount.imageUrl, { nonNullable: true }),
    login: new FormControl(initialAccount.login, { nonNullable: true }),
  });

  private readonly accountService = inject(AccountService);
  private readonly translateService = inject(TranslateService);
  private readonly http = inject(HttpClient);
  private readonly cdr = inject(ChangeDetectorRef);

  ngOnInit(): void {
    this.accountService.identity().subscribe(account => {
      if (account) {
        this.settingsForm.patchValue(account);
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Cambia el idioma de la aplicación en tiempo real al seleccionar una opción.
   * Esto permite que el Sidebar y otros componentes se actualicen sin esperar a guardar.
   */
  onLanguageChange(newLang: string): void {
    this.translateService.use(newLang);
    // Guardamos la preferencia en el navegador por si el usuario recarga antes de pulsar "Guardar"
    localStorage.setItem('locale', newLang);
    sessionStorage.setItem('locale', newLang);
    this.cdr.detectChanges();
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      const formData = new FormData();
      formData.append('file', file);

      this.http.post<{ url: string }>('/api/account/upload-avatar', formData).subscribe({
        next: res => {
          this.settingsForm.patchValue({
            imageUrl: res.url,
          });
          this.cdr.detectChanges();
        },
        error: () => alert('Hubo un error al subir la imagen. Por favor, inténtalo de nuevo.'),
      });
    }
  }

  save(): void {
    this.success.set(false);

    const account = this.settingsForm.getRawValue();
    this.accountService.save(account).subscribe({
      next: () => {
        this.success.set(true);

        this.accountService.identity(true).subscribe(updatedAccount => {
          if (updatedAccount) {
            this.accountService.authenticate(updatedAccount);

            // Sincronización final del idioma tras el guardado
            if (updatedAccount.langKey !== this.translateService.currentLang) {
              this.translateService.use(updatedAccount.langKey);
            }
            this.cdr.detectChanges();
          }
        });
      },
      error() {},
    });
  }
}
