/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable prettier/prettier */
import { Component, OnInit, OnDestroy, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { TranslateModule } from '@ngx-translate/core';
import { CommonModule } from '@angular/common';
import { Subject, Subscription } from 'rxjs';

import { Router, NavigationStart } from '@angular/router';
import { debounceTime, distinctUntilChanged, filter } from 'rxjs/operators';

@Component({
  selector: 'jhi-topbar',
  standalone: true,
  imports: [FormsModule, FontAwesomeModule, TranslateModule, CommonModule],
  templateUrl: './topbar.html',
  styleUrls: ['./topbar.scss'],
})
export default class TopbarComponent implements OnInit, OnDestroy {
  private readonly cursoService = inject(CursoService);

  // Inyectamos el Router
  private readonly router = inject(Router);

  textoBusqueda = '';
  searchSubject = new Subject<string>();
  private searchSubscription?: Subscription;

  // Creamos una variable para la suscripción del cambio de página
  private routerSubscription?: Subscription;

  ngOnInit(): void {
    // Escuchador del buscador
    this.searchSubscription = this.searchSubject.pipe(debounceTime(300), distinctUntilChanged()).subscribe((term: string) => {
      const params: any = {};
      if (term) {
        params['nombre.contains'] = term;
        params['searchTerm'] = term;
      }
      this.cursoService.cursosParams.set(params);
      this.cursoService.cursosDisponiblesParams.set(params);
    });

    // Escuchamos cada vez que el usuario hace clic en el menú lateral
    this.routerSubscription = this.router.events.pipe(filter(event => event instanceof NavigationStart)).subscribe(() => {
      // Si nos vamos a otra pantalla y el buscador tiene texto, lo vaciamos
      if (this.textoBusqueda !== '') {
        this.textoBusqueda = ''; // Borra el texto de la pantalla
        this.cursoService.cursosParams.set({}); // Resetea Mis Cursos
        this.cursoService.cursosDisponiblesParams.set({}); // Resetea Otros Cursos
      }
    });
  }

  ngOnDestroy(): void {
    this.searchSubscription?.unsubscribe();
    this.routerSubscription?.unsubscribe(); // Limpiamos la memoria al salir
  }

  onSearchChange(term: string): void {
    this.searchSubject.next(term);
  }

  limpiar(): void {
    this.textoBusqueda = '';
    this.searchSubject.next('');
  }
}
