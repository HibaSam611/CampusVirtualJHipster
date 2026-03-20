import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';

@Component({
  selector: 'jhi-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  imports: [TranslateDirective, TranslateModule, RouterLink],
})
export default class Home implements OnInit {
  public readonly account = inject(AccountService).account;
  private readonly router = inject(Router);
  private readonly accountService = inject(AccountService);

  ngOnInit(): void {
    // Esperamos a que JHipster termine de validar la sesión en el servidor...
    this.accountService.identity().subscribe(() => {
      // Si el Signal sigue vacío, lo echamos al login
      if (!this.account()) {
        this.router.navigate(['/login']);
      }
    });
  }

  login(): void {
    this.router.navigate(['/login']);
  }
}
