import { Component, inject, OnInit } from '@angular/core';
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
import { TranslateModule, TranslateService } from '@ngx-translate/core';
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
export default class SidebarComponent implements OnInit {
  account: Account | null = null;
  isCollapsed = localStorage.getItem('sidebarCollapsed') === 'true';
  isProfileMenuOpen = false;
  languages = LANGUAGES;
  currentLanguage = '';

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
    this.currentLanguage = this.translateService.getCurrentLang();
    this.accountService.identity().subscribe((account: Account | null) => {
      this.account = account;
      if (account) {
        this.notificacionService.cargarNotificaciones();
      }
    });
  }

  changeLanguage(languageKey: string): void {
    this.stateStorageService.storeLocale(languageKey);
    this.translateService.use(languageKey);
    this.currentLanguage = languageKey;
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
