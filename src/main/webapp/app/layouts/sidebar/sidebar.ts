/* eslint-disable @typescript-eslint/no-unnecessary-condition */
/* eslint-disable @typescript-eslint/member-ordering */
import { Component, inject, OnInit, OnDestroy } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';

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
  faMoon,
  faSun,
} from '@fortawesome/free-solid-svg-icons';

import { LoginService } from 'app/login/login.service';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { TranslateModule, TranslateService, LangChangeEvent } from '@ngx-translate/core';
import { LANGUAGES } from 'app/config/language.constants';
import FindLanguageFromKeyPipe from '../../shared/language/find-language-from-key.pipe';
import { NgbDropdown, NgbDropdownMenu, NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { StateStorageService } from 'app/core/auth/state-storage.service';
import { NotificacionService } from 'app/core/util/notificacion.service';
import { ThemeService } from 'app/core/util/theme.service';
import { Subscription } from 'rxjs'; // <-- Esto es necesario para el langChangeSubscription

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

  // 🔥 RESTAURADO: La variable que te habías cargado
  private langChangeSubscription?: Subscription;

  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);
  private translateService = inject(TranslateService);
  private stateStorageService = inject(StateStorageService);
  public notificacionService = inject(NotificacionService);
  public themeService = inject(ThemeService);

  private library = inject(FaIconLibrary);

  constructor() {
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
      faMoon,
      faSun,
    );
  }

  ngOnInit(): void {
    this.currentLanguage = this.translateService.currentLang ?? this.translateService.defaultLang;

    this.langChangeSubscription = this.translateService.onLangChange.subscribe((event: LangChangeEvent) => {
      this.currentLanguage = event.lang;
    });

    this.accountService.identity().subscribe((account: Account | null) => {
      this.account = account;

      // ✅ CONSERVADO: Tu lógica de notificaciones
      if (account) {
        this.notificacionService.cargarNotificaciones();
      }
    });
  }

  // 🔥 RESTAURADO: El método que exige el "implements OnDestroy"
  ngOnDestroy(): void {
    if (this.langChangeSubscription) {
      this.langChangeSubscription.unsubscribe();
    }
  }

  changeLanguage(languageKey: string): void {
    this.stateStorageService.storeLocale(languageKey);
    this.translateService.use(languageKey);
  }

  toggleSidebar(): void {
    this.isCollapsed = !this.isCollapsed;
    localStorage.setItem('sidebarCollapsed', String(this.isCollapsed));
  }

  toggleProfileMenu(): void {
    this.isProfileMenuOpen = !this.isProfileMenuOpen;
  }

  toggleTheme(): void {
    this.themeService.toggle();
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
