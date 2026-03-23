import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';

@Component({
  selector: 'jhi-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  imports: [TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule],
})
export default class Home implements OnInit {
  public readonly account = inject(AccountService).account;
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);

  ngOnInit(): void {
    this.accountService.identity().subscribe(() => {
      if (!this.account()) {
        this.router.navigate(['/login']);
      }
    });
  }

  login(): void {
    this.router.navigate(['/login']);
  }

  isAdmin(): boolean {
    return this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
  }

  isProfesor(): boolean {
    return this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);
  }

  isAlumno(): boolean {
    return !this.accountService.hasAnyAuthority(['ROLE_ADMIN', 'ROLE_PROFESOR']);
  }
}
