import { DatePipe, UpperCasePipe, LowerCasePipe, NgClass } from '@angular/common';
import { Component, Input, inject } from '@angular/core';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { TranslateDirective } from 'app/shared/language';
import { IUserManagement } from '../user-management.model';

@Component({
  selector: 'jhi-user-mgmt-detail',
  templateUrl: './user-management-detail.html',
  styleUrls: ['./user-management-detail.scss'],
  standalone: true,
  imports: [FontAwesomeModule, DatePipe, TranslateDirective, TranslateModule, UpperCasePipe, LowerCasePipe, NgClass],
})
export class UserManagementDetail {
  @Input() userManagement: IUserManagement | null = null;

  private readonly activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }
}
