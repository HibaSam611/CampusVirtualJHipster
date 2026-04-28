import { Component, inject } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { TranslateDirective } from 'app/shared/language';

@Component({
  standalone: true,
  imports: [FontAwesomeModule, TranslateModule, TranslateDirective],
  template: `
    <div class="modal-body p-0">
      <div class="p-4 text-center" style="border-radius: 20px">
        <div class="d-flex justify-content-center mb-4 mt-2">
          <div
            style="
              width: 80px; height: 80px; border-radius: 50%;
              background-color: #fee2e2; color: #dc3545;
              display: flex; justify-content: center; align-items: center;
              font-size: 2.5rem; border: 4px solid white;
              box-shadow: 0 4px 12px rgba(220, 53, 69, 0.15);
            "
          >
            <fa-icon icon="exclamation-triangle"></fa-icon>
          </div>
        </div>

        <h3 class="mb-3 fw-bold" style="color: #2d3436">{{ title }}</h3>

        <p class="text-muted fs-5 mb-2 px-3">{{ message }}</p>

        <div class="alert alert-danger bg-danger bg-opacity-10 border-danger border-opacity-25 mt-4 mb-4 rounded-3 text-start mx-2">
          <div class="d-flex align-items-center">
            <fa-icon icon="info-circle" class="text-danger me-3 fs-4"></fa-icon>
            <span class="text-danger small fw-medium">{{ warning }}</span>
          </div>
        </div>

        <div class="d-flex justify-content-center gap-3 mt-4 mb-2">
          <button
            type="button"
            class="btn btn-light shadow-none px-4 py-2"
            (click)="cancel()"
            style="border-radius: 12px; font-weight: 600"
          >
            <span jhiTranslate="entity.action.cancel">Cancelar</span>
          </button>
          <button type="button" class="btn btn-fill-danger px-4 py-2" (click)="confirm()" style="border-radius: 12px; font-weight: 600">
            <fa-icon icon="trash-alt" class="me-2"></fa-icon>
            <span jhiTranslate="entity.action.delete">Eliminar</span>
          </button>
        </div>
      </div>
    </div>
  `,
})
export class ConfirmDeleteDialog {
  title = 'Confirmar eliminación';
  message = '¿Estás seguro de que deseas eliminar este elemento?';
  warning = 'Esta acción no se puede deshacer.';

  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirm(): void {
    this.activeModal.close('confirmed');
  }
}
