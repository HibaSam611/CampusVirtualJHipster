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
  standalone: true,
  imports: [TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule],
})
export default class Home implements OnInit {
  // 1. Obtenemos el Signal de solo lectura del servicio (ESLint y Angular contentos)
  public readonly account = inject(AccountService).account;

  // 2. Variables privadas inyectadas
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);

  ngOnInit(): void {
    // 3. Dejamos que el servicio haga su magia. Él solo actualizará "this.account"
    this.accountService.identity().subscribe(account => {
      // Si después de preguntar al servidor, la cuenta viene vacía, lo echamos al login
      if (!account) {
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
