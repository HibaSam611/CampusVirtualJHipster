/* eslint-disable @typescript-eslint/no-unnecessary-condition */
import { Component, effect, inject, input, signal, ElementRef, ViewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HttpResponse, HttpClient } from '@angular/common/http';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITema } from '../tema.model';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { AccountService } from 'app/core/auth/account.service';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { IMaterial } from 'app/entities/material/material.model';
import { MaterialService } from 'app/entities/material/service/material.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ConfirmDeleteDialog } from 'app/shared/delete-confirm/confirm-delete-dialog';
import { TemaUpdate } from '../update/tema-update';
import { TareaUpdate } from 'app/entities/tarea/update/tarea-update';
import { ApplicationConfigService } from 'app/core/config/application-config.service'; // 🌟 AÑADIDO
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser'; // 🌟 AÑADIDO

@Component({
  selector: 'jhi-tema-detail',
  templateUrl: './tema-detail.html',
  styleUrl: './tema-detail.scss',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatetimePipe],
})
export class TemaDetail {
  readonly tema = input<ITema | null>(null);

  tareas = signal<ITarea[]>([]);
  materiales = signal<IMaterial[]>([]);

  // Convertidas a señales para forzar la actualización de la vista
  isProfesorOrAdmin = signal<boolean>(false);
  isUploading = signal<boolean>(false);

  // 🌟 AÑADIDO: Variables del Visor
  previewUrl = signal<SafeResourceUrl | null>(null);
  previewIsImage = signal<boolean>(false);
  previewTitle = signal<string>('');

  @ViewChild('fileInput') fileInput!: ElementRef;

  protected tareaService = inject(TareaService);
  protected accountService = inject(AccountService);
  protected cursoService = inject(CursoService);
  protected materialService = inject(MaterialService);
  protected translateService = inject(TranslateService);
  protected modalService = inject(NgbModal);
  protected applicationConfigService = inject(ApplicationConfigService); // 🌟 AÑADIDO
  protected sanitizer = inject(DomSanitizer); // 🌟 AÑADIDO

  private readonly http = inject(HttpClient);

  constructor() {
    effect(() => {
      const temaActual = this.tema();
      if (temaActual?.id) {
        this.loadTareas(temaActual.id);
        this.loadMateriales(temaActual.id);

        if (temaActual.curso?.id) {
          this.cursoService.find(temaActual.curso.id).subscribe({
            next: (res: any) => {
              // Extraer el cuerpo de la respuesta por si viene encapsulada
              const cursoCompleto = res.body ?? res;

              this.accountService.identity().subscribe(account => {
                if (account) {
                  const isAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
                  const isProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);
                  // Actualizar la señal
                  this.isProfesorOrAdmin.set(isAdmin || (isProfe && cursoCompleto?.profesor?.login === account.login));
                }
              });
            },
          });
        }
      }
    });
  }

  loadTareas(temaId: number): void {
    this.tareaService.query({ 'temaId.equals': temaId }).subscribe({
      next: (res: HttpResponse<ITarea[]>) => {
        this.tareas.set(res.body ?? []);
      },
    });
  }

  loadMateriales(temaId: number): void {
    this.materialService.query({ 'temaId.equals': temaId }).subscribe({
      next: (res: HttpResponse<IMaterial[]>) => {
        this.materiales.set(res.body ?? []);
      },
    });
  }

  triggerFileInput(): void {
    this.fileInput.nativeElement.click();
  }

  onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    const temaId = this.tema()?.id;

    if (file && temaId) {
      this.isUploading.set(true); // Cambiado a .set()
      const titulo = file.name;
      this.materialService.uploadFile(file, temaId, titulo).subscribe({
        next: () => {
          this.isUploading.set(false); // Cambiado a .set()
          this.loadMateriales(temaId);
          alert(this.translateService.instant('campusVirtualMelitApp.tema.detailView.alerts.uploadSuccess'));
        },
        error: err => {
          this.isUploading.set(false); // Cambiado a .set()
          console.error('Error detallado:', err);
          alert(this.translateService.instant('campusVirtualMelitApp.tema.detailView.alerts.uploadError'));
        },
      });
    }
  }

  downloadMaterial(material: IMaterial): void {
    if (!material.id) return;
    this.materialService.downloadFile(material.id).subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = material.titulo ?? 'documento';
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      a.remove();
    });
  }

  abrirPreviewMaterial(material: IMaterial, modalContent: any): void {
    if (!material.id) return;

    const url = this.applicationConfigService.getEndpointFor(`api/materials/download/${material.id}`);
    const tituloStr = material.titulo || 'documento';

    this.http
      .get(url, {
        responseType: 'blob',
        params: { inline: 'true' },
      })
      .subscribe({
        // 🔥 LA SOLUCIÓN AL ERROR: Le decimos a TypeScript explícitamente que es de tipo "Blob"
        next: (blob: Blob) => {
          let mimeType = 'application/pdf';
          const extension = tituloStr.split('.').pop()?.toLowerCase();

          if (extension === 'jpg' || extension === 'jpeg') mimeType = 'image/jpeg';
          else if (extension === 'png') mimeType = 'image/png';
          else if (extension === 'gif') mimeType = 'image/gif';
          else if (extension === 'webp') mimeType = 'image/webp';

          const fileBlob = new Blob([blob], { type: mimeType });
          const objectUrl = window.URL.createObjectURL(fileBlob);

          this.previewUrl.set(this.sanitizer.bypassSecurityTrustResourceUrl(objectUrl));
          this.previewTitle.set(tituloStr);
          this.previewIsImage.set(mimeType.startsWith('image/'));

          this.modalService.open(modalContent, { centered: true, size: 'xl' }).result.finally(() => {
            window.URL.revokeObjectURL(objectUrl);
          });
        },
        error: () => alert('Error al cargar la previsualización del material.'),
      });
  }
  deleteMaterial(material: IMaterial): void {
    if (!material.id) return;
    const modalRef = this.modalService.open(ConfirmDeleteDialog, { centered: true, backdrop: 'static' });
    modalRef.componentInstance.title = this.translateService.instant('entity.delete.title');
    modalRef.componentInstance.message = this.translateService.instant(
      'campusVirtualMelitApp.tema.detailView.alerts.deleteMaterialConfirm',
      {
        titulo: material.titulo,
      },
    );
    modalRef.componentInstance.warning = this.translateService.instant(
      'campusVirtualMelitApp.tema.detailView.alerts.deleteMaterialWarning',
    );
    modalRef.closed.subscribe(() => {
      this.materialService.delete(material.id).subscribe({
        next: () => {
          const temaActual = this.tema();
          if (temaActual?.id) {
            this.loadMateriales(temaActual.id);
          }
        },
        error: () => {
          alert(this.translateService.instant('campusVirtualMelitApp.tema.detailView.alerts.deleteMaterialError'));
        },
      });
    });
  }

  delete(tarea: ITarea): void {
    const modalRef = this.modalService.open(ConfirmDeleteDialog, { centered: true, backdrop: 'static' });
    modalRef.componentInstance.title = this.translateService.instant('entity.delete.title');
    modalRef.componentInstance.message = this.translateService.instant('campusVirtualMelitApp.tema.detailView.alerts.deleteTareaConfirm', {
      titulo: tarea.titulo,
    });
    modalRef.componentInstance.warning = this.translateService.instant('campusVirtualMelitApp.tema.detailView.alerts.deleteTareaWarning');
    modalRef.closed.subscribe(() => {
      this.tareaService.delete(tarea.id).subscribe({
        next: () => {
          const temaActual = this.tema();
          if (temaActual?.id) {
            this.loadTareas(temaActual.id);
          }
        },
      });
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  openEditTemaModal(): void {
    const modalRef = this.modalService.open(TemaUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.tema = this.tema();
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') globalThis.location.reload();
    });
  }

  openNuevaTareaModal(): void {
    const temaActual = this.tema();
    const modalRef = this.modalService.open(TareaUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.temaId = temaActual?.id;
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved' && temaActual?.id) {
        this.loadTareas(temaActual.id);
      }
    });
  }
}
