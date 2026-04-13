import { AfterViewInit, Component, ElementRef, OnInit, inject, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, FormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import { TranslateDirective } from 'app/shared/language';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateService, TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'jhi-login',
  imports: [TranslateDirective, TranslateModule, ReactiveFormsModule, FormsModule, RouterLink, FontAwesomeModule],
  templateUrl: './login.html',
})
export default class Login implements OnInit, AfterViewInit {
  username = viewChild.required<ElementRef>('username');

  readonly authenticationError = signal(false);

  loginForm = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    rememberMe: new FormControl(false, { nonNullable: true, validators: [Validators.required] }),
  });

  private readonly translateService = inject(TranslateService);
  private readonly accountService = inject(AccountService);
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);

  get idiomaActual(): string {
    // eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
    return this.translateService.getCurrentLang() ?? sessionStorage.getItem('locale') ?? localStorage.getItem('locale') ?? 'es';
  }

  cambiarIdioma(idioma: string): void {
    this.translateService.use(idioma);
    sessionStorage.setItem('locale', idioma);
    localStorage.setItem('locale', idioma);
  }

  ngOnInit(): void {
    // if already authenticated then navigate to home page
    this.accountService.identity().subscribe(() => {
      if (this.accountService.isAuthenticated()) {
        this.router.navigate(['']);
      }
    });
  }

  ngAfterViewInit(): void {
    this.username().nativeElement.focus();
  }

  login(): void {
    this.loginService.login(this.loginForm.getRawValue()).subscribe({
      next: () => {
        this.authenticationError.set(false);
        this.accountService.identity(true).subscribe(() => {
          if (!this.router.currentNavigation()) {
            this.router.navigate(['']);
          }
        });
      },
      error: () => this.authenticationError.set(true),
    });
  }
}
