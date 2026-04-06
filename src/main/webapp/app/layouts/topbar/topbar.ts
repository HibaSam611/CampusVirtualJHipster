/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable prettier/prettier */
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { TranslateModule } from '@ngx-translate/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'jhi-topbar',
  standalone: true,
  imports: [FormsModule, FontAwesomeModule, TranslateModule, CommonModule],
  templateUrl: './topbar.html',
  styleUrls: ['./topbar.scss'],
})
export default class TopbarComponent {
  private cursoService = inject(CursoService);

  // Variable vinculada al input de búsqueda
  textoBusqueda = '';

  /**
   * Este método se ejecuta en cada cambio del input.
   * Actualiza la señal en el servicio, lo que dispara el effect en MisCursos.
   */
  buscar(): void {
    this.cursoService.cursosParams.set({
      'nombre.contains': this.textoBusqueda,
    });
  }

  /**
   * Limpia el buscador y restablece los resultados
   */
  limpiar(): void {
    this.textoBusqueda = '';
    this.cursoService.cursosParams.set({});
  }
}
