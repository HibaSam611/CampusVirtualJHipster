/* eslint-disable @typescript-eslint/restrict-plus-operands */
import { Component, inject, input, OnInit, computed, signal, effect, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser'; // 🌟 AÑADIDO

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';

import { DataUtils } from 'app/core/util/data-util.service';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITarea } from '../tarea.model';
import { AccountService } from 'app/core/auth/account.service';
import { EntregaUpdate } from '../../entrega/update/entrega-update';

import { EntregaService } from '../../entrega/service/entrega.service';
import { IEntrega } from '../../entrega/entrega.model';
import { EstadoEntrega } from 'app/entities/enumerations/estado-entrega.model';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { HttpClient } from '@angular/common/http';
import dayjs from 'dayjs/esm';
import { filter } from 'rxjs/operators';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { EntregaDeleteDialog } from '../../entrega/delete/entrega-delete-dialog';
import { TareaUpdate } from '../update/tarea-update';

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
    TranslateDirective,
    TranslateModule,
    RouterLink,
    FormatMediumDatetimePipe,
    EntregaUpdate,
    FormsModule,
  ],
})
export class TareaDetail implements OnInit {
  readonly tarea = input<ITarea | null>(null);

  isProfesorOrAdmin = false;
  isProfesorDelCurso = false;
  mostrarFormularioEntrega = signal(false);

  miEntrega = signal<IEntrega | null>(null);
  entregas = signal<IEntrega[]>([]);
  todosLosAlumnos = signal<IUser[]>([]);
  cursoDelTema = signal<any>(null);

  entregaACalificar = signal<IEntrega | null>(null);
  notaTemporal = signal<number | null>(null);
  feedbackTemporal = signal<string | null>(null);
  isSavingCalificacion = signal(false);

  // 🌟 AÑADIDO: Variables del Visor
  previewUrl = signal<SafeResourceUrl | null>(null);
  previewIsImage = signal<boolean>(false);
  previewTitle = signal<string>('');

  dashboardEntregas = computed<DashboardEntrega[]>(() => {
    const entregasActuales = this.entregas();
    return this.todosLosAlumnos().map(alumno => {
      const entrega = entregasActuales.find(e => e.alumno?.id === alumno.id || e.alumno?.login === alumno.login);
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
  protected modalService = inject(NgbModal);
  protected cdr = inject(ChangeDetectorRef);
  protected sanitizer = inject(DomSanitizer); // 🌟 AÑADIDO
  private readonly http = inject(HttpClient);

  constructor() {
    effect(() => {
      const tareaActual = this.tarea();

      if (tareaActual?.id) {
        this.accountService.identity().subscribe(account => {
          if (account) {
            const isAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
            const isProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);

            if (isAdmin) {
              this.isProfesorOrAdmin = true;
              this.isProfesorDelCurso = true;
              this.cargarDatosProfesor(tareaActual.id);
            } else if (isProfe) {
              this.isProfesorOrAdmin = true;
            } else {
              this.isProfesorOrAdmin = false;
              this.isProfesorDelCurso = false;
              this.cargarMiEntrega(tareaActual.id, account.login);
            }
            this.cdr.detectChanges();
          }
        });
      }
    });
  }

  ngOnInit(): void {
    const tareaAct = this.tarea();
    if (tareaAct?.tema?.id) {
      const urlTema = this.applicationConfigService.getEndpointFor('api/temas/' + tareaAct.tema.id);

      this.http.get<any>(urlTema).subscribe({
        next: temaCompleto => {
          if (temaCompleto?.curso) {
            this.cursoDelTema.set(temaCompleto.curso);
            const urlCurso = this.applicationConfigService.getEndpointFor('api/cursos/' + temaCompleto.curso.id);
            this.http.get<any>(urlCurso).subscribe(cursoCompleto => {
              const alumnosMatriculados = cursoCompleto.alumnoses || cursoCompleto.alumnos || [];
              this.todosLosAlumnos.set(alumnosMatriculados);

              this.accountService.identity().subscribe(account => {
                if (account && cursoCompleto.profesor?.login === account.login) {
                  this.isProfesorDelCurso = true;
                  this.cargarDatosProfesor(tareaAct.id);
                } else if (this.accountService.hasAnyAuthority(['ROLE_ADMIN'])) {
                  this.isProfesorDelCurso = true;
                  this.cargarDatosProfesor(tareaAct.id);
                }
                this.cdr.detectChanges();
              });
            });
          }
        },
      });
    }
  }

  cargarDatosProfesor(tareaId: number): void {
    this.entregaService.query({ 'tareaId.equals': tareaId, eagerload: true }).subscribe({
      next: res => {
        this.entregas.set(res.body ?? []);
        this.cdr.detectChanges();
      },
    });
  }

  cargarMiEntrega(tareaId: number, miLogin: string): void {
    this.entregaService.query({ 'tareaId.equals': tareaId, eagerload: true }).subscribe(res => {
      const entregasDeEstaTarea = res.body ?? [];
      const laMia = entregasDeEstaTarea.find(e => e.alumno?.login === miLogin);
      if (laMia) {
        this.miEntrega.set(laMia);
      } else {
        this.miEntrega.set(null);
      }
      this.cdr.detectChanges();
    });
  }

  getEstadoTiempo(): { mensaje: string; color: string; icono: string; retraso: boolean } | null {
    const entrega = this.miEntrega();
    const tarea = this.tarea();

    if (!entrega?.fechaEntrega || !tarea?.fechaLimite) return null;

    const fEntrega = dayjs(entrega.fechaEntrega);
    const fLimite = dayjs(tarea.fechaLimite);
    const diffMinutos = fEntrega.diff(fLimite, 'minute');

    if (diffMinutos > 0) {
      const dias = Math.floor(diffMinutos / 1440);
      const horas = Math.floor((diffMinutos % 1440) / 60);
      const texto = dias > 0 ? `${dias} días y ${horas}h` : `${horas}h y ${diffMinutos % 60}m`;
      return { mensaje: `Entregado con retraso (${texto})`, color: 'text-danger', icono: 'exclamation-circle', retraso: true };
    } else {
      const antelacion = Math.abs(diffMinutos);
      const dias = Math.floor(antelacion / 1440);
      const horas = Math.floor((antelacion % 1440) / 60);
      const texto = dias > 0 ? `${dias} días y ${horas}h` : `${horas}h`;
      return { mensaje: `Entregado a tiempo (${texto} antes)`, color: 'text-success', icono: 'check-circle', retraso: false };
    }
  }

  getEstadoTiempoEntrega(entrega: IEntrega): { mensaje: string; color: string; icono: string; retraso: boolean } | null {
    const tarea = this.tarea();
    if (!entrega?.fechaEntrega || !tarea?.fechaLimite) return null;

    const fEntrega = dayjs(entrega.fechaEntrega);
    const fLimite = dayjs(tarea.fechaLimite);
    const diffMinutos = fEntrega.diff(fLimite, 'minute');

    if (diffMinutos > 0) {
      const dias = Math.floor(diffMinutos / 1440);
      const horas = Math.floor((diffMinutos % 1440) / 60);
      const texto = dias > 0 ? `${dias}d ${horas}h` : `${horas}h ${diffMinutos % 60}m`;
      return { mensaje: `Retraso: ${texto}`, color: 'text-danger', icono: 'exclamation-circle', retraso: true };
    } else {
      const antelacion = Math.abs(diffMinutos);
      const dias = Math.floor(antelacion / 1440);
      const horas = Math.floor((antelacion % 1440) / 60);
      const texto = dias > 0 ? `${dias}d ${horas}h antes` : `${horas}h antes`;
      return { mensaje: `A tiempo: ${texto}`, color: 'text-success', icono: 'check-circle', retraso: false };
    }
  }

  openEditTareaModal(): void {
    const tareaActual = this.tarea();
    if (!tareaActual) return;
    const modalRef = this.modalService.open(TareaUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.tarea = tareaActual;
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') globalThis.location.reload();
    });
  }

  toggleFormularioEntrega(): void {
    this.mostrarFormularioEntrega.update(val => !val);
  }

  ocultarFormulario(): void {
    this.mostrarFormularioEntrega.set(false);
    const tareaActual = this.tarea();
    if (tareaActual?.id) {
      if (this.isProfesorOrAdmin) {
        this.cargarDatosProfesor(tareaActual.id);
      } else {
        this.accountService.identity().subscribe(acc => {
          if (acc) this.cargarMiEntrega(tareaActual.id, acc.login);
        });
      }
    }
  }

  descargarArchivo(nombreArchivo: string): void {
    const url = this.applicationConfigService.getEndpointFor('api/entregas/download/' + nombreArchivo);
    this.http.get(url, { responseType: 'blob' }).subscribe({
      next(blob) {
        const urlDescarga = window.URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = urlDescarga;
        enlace.download = nombreArchivo;
        enlace.click();
        window.URL.revokeObjectURL(urlDescarga);
      },
      error: () => alert('Error al descargar el archivo. Puede que haya sido eliminado del servidor.'),
    });
  }

  abrirPreview(nombreArchivo: string, modalContent: any): void {
    const url = this.applicationConfigService.getEndpointFor('api/entregas/download/' + nombreArchivo);

    this.http
      .get(url, {
        responseType: 'blob',
        params: { inline: 'true' },
      })
      .subscribe({
        next: blob => {
          // 🔥 LA MAGIA: Le decimos explícitamente al navegador qué tipo de archivo es
          let mimeType = 'application/pdf'; // Por defecto asumimos PDF
          const extension = nombreArchivo.split('.').pop()?.toLowerCase();

          if (extension === 'jpg' || extension === 'jpeg') mimeType = 'image/jpeg';
          else if (extension === 'png') mimeType = 'image/png';
          else if (extension === 'gif') mimeType = 'image/gif';
          else if (extension === 'webp') mimeType = 'image/webp';

          // Re-empaquetamos el blob con su tipo correcto para que el iframe no lo lea como texto
          const fileBlob = new Blob([blob], { type: mimeType });
          const objectUrl = window.URL.createObjectURL(fileBlob);

          this.previewUrl.set(this.sanitizer.bypassSecurityTrustResourceUrl(objectUrl));
          this.previewTitle.set(nombreArchivo);

          this.previewIsImage.set(mimeType.startsWith('image/'));

          this.modalService.open(modalContent, { centered: true, size: 'xl' }).result.finally(() => {
            window.URL.revokeObjectURL(objectUrl);
          });
        },
        error: () => alert('Error al cargar la previsualización. Puede que el archivo ya no exista.'),
      });
  }
  abrirModalCalificacion(item: DashboardEntrega, modalContent: any): void {
    const tareaActual = this.tarea();

    if (item.entrega) {
      this.entregaACalificar.set({ ...item.entrega });
    } else {
      const nuevaEntregaVirtual: any = {
        id: null,
        alumno: item.alumno,
        tarea: tareaActual,
        estado: 'CALIFICADO',
        fechaEntrega: dayjs(),
        fechaInicio: dayjs(),
        rutaArchivo: 'SIN_ARCHIVO_CALIFICACION_DIRECTA',
      };
      this.entregaACalificar.set(nuevaEntregaVirtual);
    }

    this.notaTemporal.set(this.entregaACalificar()?.nota ?? null);
    this.feedbackTemporal.set(this.entregaACalificar()?.feedbackProfesor ?? null);

    this.modalService.open(modalContent, { centered: true, backdrop: 'static', size: 'lg' });
  }

  guardarCalificacion(modal: any): void {
    const entrega = this.entregaACalificar();
    if (!entrega) return;

    this.isSavingCalificacion.set(true);

    let nuevoEstado = entrega.estado;
    if (this.notaTemporal() !== null) {
      nuevoEstado = EstadoEntrega.CALIFICADO;
    } else if (!entrega.id) {
      nuevoEstado = EstadoEntrega.PENDIENTE;
    }

    const entregaActualizada: IEntrega = {
      ...entrega,
      nota: this.notaTemporal(),
      feedbackProfesor: this.feedbackTemporal(),
      estado: nuevoEstado,
    };

    const operacion = entregaActualizada.id
      ? this.entregaService.update(entregaActualizada)
      : this.entregaService.create(entregaActualizada as any);

    operacion.subscribe({
      next: () => {
        this.isSavingCalificacion.set(false);
        modal.close();
        const tareaId = this.tarea()?.id;
        if (tareaId) {
          this.cargarDatosProfesor(tareaId);
        }
      },
      error: () => {
        this.isSavingCalificacion.set(false);
        alert('Hubo un error al intentar guardar la calificación.');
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

  borrarEntrega(entregaABorrar: IEntrega): void {
    const modalRef = this.modalService.open(EntregaDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.entrega = entregaABorrar;

    modalRef.closed.pipe(filter(reason => reason === ITEM_DELETED_EVENT)).subscribe(() => {
      this.miEntrega.set(null);
      this.mostrarFormularioEntrega.set(false);

      const tareaAct = this.tarea();
      if (tareaAct?.id) {
        this.accountService.identity().subscribe(acc => {
          if (acc) this.cargarMiEntrega(tareaAct.id, acc.login);
        });
      }
    });
  }
}
