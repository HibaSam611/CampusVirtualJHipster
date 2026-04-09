import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ICurso } from '../curso.model';
import { CursoService } from '../service/curso.service';
import { TranslateDirective } from 'app/shared/language';

@Component({
  standalone: true,
  templateUrl: './curso-delete-dialog.html',
  imports: [TranslateModule, TranslateDirective, FormsModule, FontAwesomeModule],
})
export class CursoDeleteDialog {
  curso?: ICurso;

  protected cursoService = inject(CursoService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.cursoService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
