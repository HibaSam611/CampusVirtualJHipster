/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable prettier/prettier */
import { Component, OnInit, OnDestroy, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { TranslateModule } from '@ngx-translate/core';
import { CommonModule } from '@angular/common';
import { Subject, Subscription } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

@Component({
  selector: 'jhi-topbar',
  standalone: true,
  imports: [FormsModule, FontAwesomeModule, TranslateModule, CommonModule],
  templateUrl: './topbar.html',
  styleUrls: ['./topbar.scss'],
})
export default class TopbarComponent implements OnInit, OnDestroy {
  private readonly cursoService = inject(CursoService);

  textoBusqueda = '';
  searchSubject = new Subject<string>();
  private searchSubscription?: Subscription;

  ngOnInit(): void {
    this.searchSubscription = this.searchSubject.pipe(debounceTime(300), distinctUntilChanged()).subscribe((term: string) => {
      const params: any = {};

      if (term) {
        params['nombre.contains'] = term;
        params['searchTerm'] = term;
      }

      this.cursoService.cursosParams.set(params);
      this.cursoService.cursosDisponiblesParams.set(params);
    });
  }

  ngOnDestroy(): void {
    this.searchSubscription?.unsubscribe();
  }

  onSearchChange(term: string): void {
    this.searchSubject.next(term);
  }

  limpiar(): void {
    this.textoBusqueda = '';
    this.searchSubject.next('');
  }
}
