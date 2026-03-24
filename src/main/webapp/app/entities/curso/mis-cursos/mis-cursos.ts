import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink, Router, NavigationEnd } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { filter } from 'rxjs';

import { FormatMediumDatetimePipe } from 'app/shared/date';
import { AccountService } from 'app/core/auth/account.service';
import { ICurso } from '../curso.model';
import { CursoService } from '../service/curso.service';

@Component({
  selector: 'jhi-mis-cursos',
  templateUrl: './mis-cursos.html',
  styleUrl: './mis-cursos.scss',
  imports: [RouterLink, FontAwesomeModule, FormatMediumDatetimePipe],
})
export class MisCursos implements OnInit {
  readonly cursos = signal<ICurso[]>([]);
  readonly isLoading = signal(false);

  protected readonly cursoService = inject(CursoService);
  protected readonly accountService = inject(AccountService);
  private readonly router = inject(Router);

  ngOnInit(): void {
    // Carga inicial
    this.cargarMiMochila();

    // Recarga cada vez que el usuario navega a esta ruta
    this.router.events.pipe(filter(event => event instanceof NavigationEnd)).subscribe(() => {
      this.cargarMiMochila();
    });
  }

  cargarMiMochila(): void {
    this.isLoading.set(true);
    this.cursoService.getMiMochila().subscribe({
      next: res => {
        this.cursos.set(res.body ?? []);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      },
    });
  }

  trackId = (item: ICurso): number => this.cursoService.getCursoIdentifier(item);

  hasAnyAuthority(authorities: string[]): boolean {
    return this.accountService.hasAnyAuthority(authorities);
  }
}
