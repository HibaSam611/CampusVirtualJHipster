import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IEntrega, NewEntrega } from '../entrega.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEntrega for edit and NewEntregaFormGroupInput for create.
 */
type EntregaFormGroupInput = IEntrega | PartialWithRequiredKeyOf<NewEntrega>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IEntrega | NewEntrega> = Omit<T, 'fechaInicio' | 'fechaEntrega'> & {
  fechaInicio?: string | null;
  fechaEntrega?: string | null;
};

type EntregaFormRawValue = FormValueOf<IEntrega>;

type NewEntregaFormRawValue = FormValueOf<NewEntrega>;

type EntregaFormDefaults = Pick<NewEntrega, 'id' | 'fechaInicio' | 'fechaEntrega'>;

type EntregaFormGroupContent = {
  id: FormControl<EntregaFormRawValue['id'] | NewEntrega['id']>;
  fechaInicio: FormControl<EntregaFormRawValue['fechaInicio']>;
  fechaEntrega: FormControl<EntregaFormRawValue['fechaEntrega']>;
  rutaArchivo: FormControl<EntregaFormRawValue['rutaArchivo']>;
  nota: FormControl<EntregaFormRawValue['nota']>;
  feedbackProfesor: FormControl<EntregaFormRawValue['feedbackProfesor']>;
  estado: FormControl<EntregaFormRawValue['estado']>;
  tarea: FormControl<EntregaFormRawValue['tarea']>;
  alumno: FormControl<EntregaFormRawValue['alumno']>;
};

export type EntregaFormGroup = FormGroup<EntregaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EntregaFormService {
  createEntregaFormGroup(entrega?: EntregaFormGroupInput): EntregaFormGroup {
    const entregaRawValue = this.convertEntregaToEntregaRawValue({
      ...this.getFormDefaults(),
      ...(entrega ?? { id: null }),
    });
    return new FormGroup<EntregaFormGroupContent>({
      id: new FormControl(
        { value: entregaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      fechaInicio: new FormControl(entregaRawValue.fechaInicio),
      fechaEntrega: new FormControl(entregaRawValue.fechaEntrega, {
        validators: [Validators.required],
      }),
      rutaArchivo: new FormControl(entregaRawValue.rutaArchivo, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      nota: new FormControl(entregaRawValue.nota, {
        validators: [Validators.min(0), Validators.max(10)],
      }),
      feedbackProfesor: new FormControl(entregaRawValue.feedbackProfesor),
      estado: new FormControl(entregaRawValue.estado, {
        validators: [Validators.required],
      }),
      tarea: new FormControl(entregaRawValue.tarea, {
        validators: [Validators.required],
      }),
      alumno: new FormControl(entregaRawValue.alumno, {
        validators: [Validators.required],
      }),
    });
  }

  getEntrega(form: EntregaFormGroup): IEntrega | NewEntrega {
    return this.convertEntregaRawValueToEntrega(form.getRawValue() as EntregaFormRawValue | NewEntregaFormRawValue);
  }

  resetForm(form: EntregaFormGroup, entrega: EntregaFormGroupInput): void {
    const entregaRawValue = this.convertEntregaToEntregaRawValue({ ...this.getFormDefaults(), ...entrega });
    form.reset({
      ...entregaRawValue,
      id: { value: entregaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): EntregaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaInicio: currentTime,
      fechaEntrega: currentTime,
    };
  }

  private convertEntregaRawValueToEntrega(rawEntrega: EntregaFormRawValue | NewEntregaFormRawValue): IEntrega | NewEntrega {
    return {
      ...rawEntrega,
      fechaInicio: dayjs(rawEntrega.fechaInicio, DATE_TIME_FORMAT),
      fechaEntrega: dayjs(rawEntrega.fechaEntrega, DATE_TIME_FORMAT),
    };
  }

  private convertEntregaToEntregaRawValue(
    entrega: IEntrega | (Partial<NewEntrega> & EntregaFormDefaults),
  ): EntregaFormRawValue | PartialWithRequiredKeyOf<NewEntregaFormRawValue> {
    return {
      ...entrega,
      fechaInicio: entrega.fechaInicio ? entrega.fechaInicio.format(DATE_TIME_FORMAT) : undefined,
      fechaEntrega: entrega.fechaEntrega ? entrega.fechaEntrega.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
