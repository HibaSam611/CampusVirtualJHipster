import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { LoginService } from 'app/login/login.service';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { LANGUAGES } from 'app/config/language.constants';
import FindLanguageFromKeyPipe from '../../shared/language/find-language-from-key.pipe';
import { NgbDropdown, NgbDropdownMenu, NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { StateStorageService } from 'app/core/auth/state-storage.service';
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

  // 2. CAMPOS PRIVADOS (Debajo de los públicos y con "readonly" para SonarQube)
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);
  private translateService = inject(TranslateService);
  private stateStorageService = inject(StateStorageService);

  ngOnInit(): void {
    this.currentLanguage = this.translateService.getCurrentLang();
    this.accountService.identity().subscribe((account: Account | null) => {
      this.account = account;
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
