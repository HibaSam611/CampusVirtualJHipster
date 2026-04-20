/* eslint-disable @typescript-eslint/member-ordering */
import { Component, inject, OnInit, signal, Output, EventEmitter, Input } from '@angular/core';
import { HttpResponse, HttpClient } from '@angular/common/http';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { TranslateDirective } from 'app/shared/language';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { IEntrega } from '../entrega.model';
import { EntregaService } from '../service/entrega.service';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { EstadoEntrega } from 'app/entities/enumerations/estado-entrega.model';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { AccountService } from 'app/core/auth/account.service';
import dayjs from 'dayjs/esm';

@Component({
  standalone: true,
  selector: 'jhi-entrega-update',
  templateUrl: './entrega-update.html',
  imports: [ReactiveFormsModule, FontAwesomeModule, TranslateModule, TranslateDirective],
})
export class EntregaUpdate implements OnInit {
  isSaving = signal(false);
  isUploading = signal(false);
  entrega = signal<IEntrega | null>(null);
  estadoEntregaValues = Object.keys(EstadoEntrega);

  protected entregaService = inject(EntregaService);
  protected tareaService = inject(TareaService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);
  protected fb = inject(FormBuilder);
  protected http = inject(HttpClient);
  protected applicationConfigService = inject(ApplicationConfigService);
  protected accountService = inject(AccountService);
  protected translateService = inject(TranslateService); // Solo añadimos esto

  @Output() onSaved = new EventEmitter<void>();
  @Output() onCancel = new EventEmitter<void>();

  // ✅ Mantenemos tus propiedades originales tal cual
  @Input() tareaDelCurso: ITarea | null | undefined;
  @Input() entregaExistente: IEntrega | null | undefined;

  editForm = this.fb.group({
    id: [null as number | null],
    fechaEntrega: [null as string | null],
    rutaArchivo: [null as string | null, [Validators.required]],
    nota: [null as number | null],
    observaciones: [null as string | null],
    estado: [null as EstadoEntrega | null],
    tarea: [null as ITarea | null],
    alumno: [null as IUser | null],
  });

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ entrega }) => {
      // Lógica de carga original
      if (this.entregaExistente) {
        this.updateForm(this.entregaExistente);
      } else if (entrega) {
        this.updateForm(entrega);
      }

      if (this.tareaDelCurso) {
        this.editForm.patchValue({ tarea: this.tareaDelCurso });
      }

      this.accountService.identity().subscribe(user => {
        if (user) {
          this.userService.query().subscribe(res => {
            const currentUser = res.body?.find(u => u.login === user.login);
            if (currentUser) {
              this.editForm.patchValue({ alumno: currentUser });
            }
          });
        }
      });
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const file: File = input.files[0];
      this.isUploading.set(true);

      const formData = new FormData();
      formData.append('file', file);
      const uploadUrl = this.applicationConfigService.getEndpointFor('api/entregas/upload');

      this.http.post<{ rutaArchivo: string }>(uploadUrl, formData).subscribe({
        next: response => {
          this.editForm.patchValue({ rutaArchivo: response.rutaArchivo });
          this.isUploading.set(false);
        },
        error: () => {
          this.isUploading.set(false);
          // Solo traducimos el mensaje del alert
          alert(this.translateService.instant('campusVirtualMelitApp.entrega.update.alerts.errorUpload'));
        },
      });
    }
  }

  eliminarArchivo(): void {
    this.editForm.patchValue({ rutaArchivo: null });
  }

  cancelarUpload(): void {
    this.onCancel.emit();
  }

  save(): void {
    this.isSaving.set(true);
    const entrega = this.createFromForm();
    if (entrega.id !== null) {
      this.subscribeToSaveResponse(this.entregaService.update(entrega));
    } else {
      this.subscribeToSaveResponse(this.entregaService.create(entrega as any));
    }
  }

  protected subscribeToSaveResponse(result: Observable<any>): void {
    result.pipe(finalize(() => this.isSaving.set(false))).subscribe({
      next: () => this.onSaved.emit(),
      error: () => {
        // Solo traducimos el mensaje del alert
        alert(this.translateService.instant('campusVirtualMelitApp.entrega.update.alerts.errorSave'));
      },
    });
  }

  protected updateForm(entrega: any): void {
    this.editForm.patchValue({
      id: entrega.id,
      fechaEntrega: entrega.fechaEntrega ? (entrega.fechaEntrega as any).format('YYYY-MM-DDTHH:mm') : null,
      rutaArchivo: entrega.rutaArchivo,
      nota: entrega.nota,
      observaciones: entrega.observaciones,
      estado: entrega.estado,
      tarea: entrega.tarea,
      alumno: entrega.alumno,
    });
  }

  protected createFromForm(): any {
    return {
      id: this.editForm.get(['id'])!.value,
      fechaEntrega: dayjs(),
      rutaArchivo: this.editForm.get(['rutaArchivo'])!.value,
      nota: this.editForm.get(['nota'])!.value,
      observaciones: this.editForm.get(['observaciones'])!.value,
      estado: EstadoEntrega.ENTREGADO,
      tarea: this.editForm.get(['tarea'])!.value,
      alumno: this.editForm.get(['alumno'])!.value,
    };
  }
}
