import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { LoginService } from 'app/login/login.service';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';

@Component({
  selector: 'jhi-sidebar',
  standalone: true,
  imports: [RouterModule, CommonModule, FontAwesomeModule],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
})
export default class SidebarComponent implements OnInit {
  // 1. CAMPOS PÚBLICOS (Arriba del todo para contentar a ESLint)
  account: Account | null = null;
  isCollapsed = localStorage.getItem('sidebarCollapsed') === 'true';
  isProfileMenuOpen = false;

  // 2. CAMPOS PRIVADOS (Debajo de los públicos y con "readonly" para SonarQube)
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);

  ngOnInit(): void {
    this.accountService.identity().subscribe((account: Account | null) => {
      this.account = account;
    });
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
    if (this.accountService.hasAnyAuthority(['ROLE_ADMIN'])) return 'Administrador';
    if (this.accountService.hasAnyAuthority(['ROLE_PROFESOR'])) return 'Profesor';
    return 'Alumno';
  }
}
