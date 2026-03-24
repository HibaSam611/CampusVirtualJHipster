import { DatePipe, UpperCasePipe, LowerCasePipe, NgClass } from '@angular/common';
import { Component, input } from '@angular/core';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { TranslateDirective } from 'app/shared/language';
import { IUserManagement } from '../user-management.model';

@Component({
  selector: 'jhi-user-mgmt-detail',
  templateUrl: './user-management-detail.html',
  styleUrls: ['./user-management-detail.scss'],
  imports: [
    FontAwesomeModule,
    DatePipe,
    TranslateDirective,
    TranslateModule,
    UpperCasePipe, // <-- Necesario para el idioma
    LowerCasePipe, // <-- Necesario para los roles
    NgClass, // <-- Necesario para los colores de los roles
  ],
})
export class UserManagementDetail {
  readonly userManagement = input<IUserManagement | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
