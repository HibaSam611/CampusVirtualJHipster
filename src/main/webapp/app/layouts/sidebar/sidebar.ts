import { Component, inject, OnInit, OnDestroy } from '@angular/core'; // Añadido OnDestroy
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';

// 🔥 AÑADIMOS LAS IMPORTACIONES DE FONT AWESOME
import { FontAwesomeModule, FaIconLibrary } from '@fortawesome/angular-fontawesome';
import {
  faChevronRight,
  faChevronLeft,
  faHome,
  faUsers,
  faBook,
  faSearch,
  faChartBar,
  faCalendarAlt,
  faComments,
  faBell,
  faBullhorn,
  faTimesCircle,
  faBellSlash,
  faLanguage,
  faCheck,
  faUser,
  faPowerOff,
} from '@fortawesome/free-solid-svg-icons';

import { LoginService } from 'app/login/login.service';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { TranslateModule, TranslateService, LangChangeEvent } from '@ngx-translate/core'; // Añadido LangChangeEvent
import { LANGUAGES } from 'app/config/language.constants';
import FindLanguageFromKeyPipe from '../../shared/language/find-language-from-key.pipe';
import { NgbDropdown, NgbDropdownMenu, NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { StateStorageService } from 'app/core/auth/state-storage.service';
import { NotificacionService } from 'app/core/util/notificacion.service';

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

  // 2. CAMPOS PRIVADOS (Debajo de los públicos y con "readonly" para SonarQube)
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);
  private translateService = inject(TranslateService);
  private stateStorageService = inject(StateStorageService);
  public notificacionService = inject(NotificacionService);

  // 🔥 INYECTAMOS LA LIBRERÍA DE ICONOS
  private library = inject(FaIconLibrary);

  constructor() {
    // 🔥 REGISTRAMOS TODOS LOS ICONOS PARA QUE NO FALLE NINGÚN BOTÓN
    this.library.addIcons(
      faChevronRight,
      faChevronLeft,
      faHome,
      faUsers,
      faBook,
      faSearch,
      faChartBar,
      faCalendarAlt,
      faComments,
      faBell,
      faBullhorn,
      faTimesCircle,
      faBellSlash,
      faLanguage,
      faCheck,
      faUser,
      faPowerOff,
    );
  }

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
