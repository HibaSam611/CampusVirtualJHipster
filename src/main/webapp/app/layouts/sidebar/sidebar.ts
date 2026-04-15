import { Component, inject, OnInit, OnDestroy } from '@angular/core'; // Añadido OnDestroy
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { LoginService } from 'app/login/login.service';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { TranslateModule, TranslateService, LangChangeEvent } from '@ngx-translate/core'; // Añadido LangChangeEvent
import { LANGUAGES } from 'app/config/language.constants';
import FindLanguageFromKeyPipe from '../../shared/language/find-language-from-key.pipe';
import { NgbDropdown, NgbDropdownMenu, NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { StateStorageService } from 'app/core/auth/state-storage.service';
import { Subscription } from 'rxjs'; // Necesario para limpiar la suscripción

@Component({
  selector: 'jhi-sidebar',
  standalone: true,
  imports: [
    RouterModule,
    CommonModule,
    FontAwesomeModule,
    TranslateModule,
    FindLanguageFromKeyPipe,
    NgbDropdownModule,
    NgbDropdown,
    NgbDropdownMenu,
  ],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
})
export default class SidebarComponent implements OnInit, OnDestroy {
  account: Account | null = null;
  isCollapsed = localStorage.getItem('sidebarCollapsed') === 'true';
  isProfileMenuOpen = false;
  languages = LANGUAGES;
  currentLanguage = '';

  private langChangeSubscription?: Subscription; // Para evitar fugas de memoria

  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);
  private readonly translateService = inject(TranslateService);
  private readonly stateStorageService = inject(StateStorageService);

  ngOnInit(): void {
    // 1. Establecer el idioma inicial
    this.currentLanguage = this.translateService.currentLang ?? this.translateService.defaultLang;

    // 2. ESCUCHAR CAMBIOS GLOBALES: Esto es lo que sincroniza el perfil con el sidebar
    this.langChangeSubscription = this.translateService.onLangChange.subscribe((event: LangChangeEvent) => {
      this.currentLanguage = event.lang;
    });

    this.accountService.identity().subscribe((account: Account | null) => {
      this.account = account;
    });
  }

  // Limpiamos la suscripción al destruir el componente
  ngOnDestroy(): void {
    if (this.langChangeSubscription) {
      this.langChangeSubscription.unsubscribe();
    }
  }

  changeLanguage(languageKey: string): void {
    this.stateStorageService.storeLocale(languageKey);
    this.translateService.use(languageKey);
    // Ya no hace falta asignar this.currentLanguage aquí manualmente,
    // porque el .subscribe de arriba lo hará por nosotros de forma centralizada.
  }

  toggleSidebar(): void {
    this.isCollapsed = !this.isCollapsed;
    localStorage.setItem('sidebarCollapsed', String(this.isCollapsed));
  }

  toggleProfileMenu(): void {
    this.isProfileMenuOpen = !this.isProfileMenuOpen;
  }

  logout(): void {
    this.loginService.logout();
    this.router.navigate(['/login']);
  }

  hasAnyAuthority(authorities: string[]): boolean {
    return this.accountService.hasAnyAuthority(authorities);
  }

  getRol(): string {
    if (this.accountService.hasAnyAuthority(['ROLE_ADMIN'])) return 'global.roles.admin';
    if (this.accountService.hasAnyAuthority(['ROLE_PROFESOR'])) return 'global.roles.teacher';
    return 'global.roles.student';
  }
}
