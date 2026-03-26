/* eslint-disable no-console */
import { Component, inject, input, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { DataUtils } from 'app/core/util/data-util.service';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITarea } from '../tarea.model';
import { AccountService } from 'app/core/auth/account.service';
import { EntregaUpdate } from '../../entrega/update/entrega-update';

// --- NUEVAS IMPORTACIONES ---
import { EntregaService } from '../../entrega/service/entrega.service';
import { IEntrega } from '../../entrega/entrega.model';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { HttpClient } from '@angular/common/http';

// Definimos una interfaz para el dashboard del profe
interface DashboardEntrega {
  alumno: IUser;
  entrega?: IEntrega;
  entregado: boolean;
}

@Component({
  selector: 'jhi-tarea-detail',
  templateUrl: './tarea-detail.html',
  styleUrl: './tarea-detail.scss',
  standalone: true,
  imports: [
    CommonModule,
    FontAwesomeModule,
    Alert,
    AlertError,
    TranslateDirective,
    TranslateModule,
    RouterLink,
    FormatMediumDatetimePipe,
    EntregaUpdate,
  ],
})
export class TareaDetail implements OnInit {
  readonly tarea = input<ITarea | null>(null);

  isProfesorOrAdmin = false;

  // -- DETALLE 1: Interruptor para mostrar/ocultar formulario --
  mostrarFormularioEntrega = signal(false);

  // -- DETALLE 3: Datos para la tabla del profe --
  entregas = signal<IEntrega[]>([]);
  todosLosAlumnos = signal<IUser[]>([]);

  // Combinamos alumnos y entregas de forma inteligente (computed)
  dashboardEntregas = computed<DashboardEntrega[]>(() => {
    const entregasActuales = this.entregas();
    return this.todosLosAlumnos().map(alumno => {
      // Buscamos por ID (usando == para ignorar textos/números) o por login
      const entrega = entregasActuales.find(e => e.alumno?.id == alumno.id || e.alumno?.login === alumno.login);
      return {
        alumno,
        entrega,
        entregado: !!entrega,
      };
    });
  });

  protected dataUtils = inject(DataUtils);
  protected accountService = inject(AccountService);
  protected entregaService = inject(EntregaService);
  protected applicationConfigService = inject(ApplicationConfigService);
  protected userService = inject(UserService);
  private readonly http = inject(HttpClient);

  constructor() {
    this.accountService.identity().subscribe(account => {
      if (account) {
        this.isProfesorOrAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN', 'ROLE_PROFESOR']);
        // Si es profesor, cargamos los datos
        if (this.isProfesorOrAdmin) {
          this.cargarDatosProfesor();
        }
      }
    });
  }

  ngOnInit(): void {
    console.log('TAREA EN NGONINIT:', this.tarea()?.id);
    this.isProfesorOrAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN', 'ROLE_PROFESOR']);
    if (this.isProfesorOrAdmin) {
      this.cargarDatosProfesor();
    }
  }

  cargarDatosProfesor(): void {
    const tareaId = this.tarea()?.id;
    if (!tareaId) return;

    // ✅ Filtramos directamente en el backend por tareaId
    this.entregaService.query({ 'tareaId.equals': tareaId }).subscribe(res => {
      const entregas = res.body ?? [];
      console.log('ENTREGAS DE ESTA TAREA:', entregas);
      this.entregas.set(entregas);
    });

    this.userService.query().subscribe(res => {
      this.todosLosAlumnos.set(res.body ?? []);
    });
  }

  // -- DETALLE 1: Funciones para el interruptor --
  toggleFormularioEntrega(): void {
    this.mostrarFormularioEntrega.update(val => !val);
  }

  // Se llama cuando el hijo (EntregaUpdate) cancela o guarda
  ocultarFormulario(): void {
    this.mostrarFormularioEntrega.set(false);
    // Si guardó, recargamos los datos del profe por si acaso
    if (this.isProfesorOrAdmin) {
      this.cargarDatosProfesor();
    }
  }

  descargarArchivo(nombreArchivo: string): void {
    const url = this.applicationConfigService.getEndpointFor('api/entregas/download/' + nombreArchivo);
    // Hacemos la petición a través de Angular para que lleve el Token de seguridad
    this.http.get(url, { responseType: 'blob' }).subscribe({
      next(blob) {
        // Creamos un enlace invisible para forzar la descarga en el navegador
        const urlDescarga = window.URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = urlDescarga;
        enlace.download = nombreArchivo; // Sugerimos este nombre de archivo
        enlace.click(); // Simulamos que el usuario ha hecho clic
        window.URL.revokeObjectURL(urlDescarga); // Limpiamos la memoria
      },
      error() {
        // eslint-disable-next-line no-alert
        alert('Error al descargar el archivo. Puede que haya sido eliminado del servidor.');
      },
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  previousState(): void {
    globalThis.history.back();
  }
}
