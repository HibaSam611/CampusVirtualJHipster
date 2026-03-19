import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IMensaje, NewMensaje } from '../mensaje.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IMensaje for edit and NewMensajeFormGroupInput for create.
 */
type MensajeFormGroupInput = IMensaje | PartialWithRequiredKeyOf<NewMensaje>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IMensaje | NewMensaje> = Omit<T, 'fechaEnvio'> & {
  fechaEnvio?: string | null;
};

type MensajeFormRawValue = FormValueOf<IMensaje>;

type NewMensajeFormRawValue = FormValueOf<NewMensaje>;

type MensajeFormDefaults = Pick<NewMensaje, 'id' | 'fechaEnvio' | 'leido'>;

type MensajeFormGroupContent = {
  id: FormControl<MensajeFormRawValue['id'] | NewMensaje['id']>;
  contenido: FormControl<MensajeFormRawValue['contenido']>;
  fechaEnvio: FormControl<MensajeFormRawValue['fechaEnvio']>;
  leido: FormControl<MensajeFormRawValue['leido']>;
  chat: FormControl<MensajeFormRawValue['chat']>;
  creador: FormControl<MensajeFormRawValue['creador']>;
};

export type MensajeFormGroup = FormGroup<MensajeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class MensajeFormService {
  createMensajeFormGroup(mensaje?: MensajeFormGroupInput): MensajeFormGroup {
    const mensajeRawValue = this.convertMensajeToMensajeRawValue({
      ...this.getFormDefaults(),
      ...(mensaje ?? { id: null }),
    });
    return new FormGroup<MensajeFormGroupContent>({
      id: new FormControl(
        { value: mensajeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      contenido: new FormControl(mensajeRawValue.contenido, {
        validators: [Validators.required, Validators.maxLength(2000)],
      }),
      fechaEnvio: new FormControl(mensajeRawValue.fechaEnvio, {
        validators: [Validators.required],
      }),
      leido: new FormControl(mensajeRawValue.leido, {
        validators: [Validators.required],
      }),
      chat: new FormControl(mensajeRawValue.chat, {
        validators: [Validators.required],
      }),
      creador: new FormControl(mensajeRawValue.creador, {
        validators: [Validators.required],
      }),
    });
  }

  getMensaje(form: MensajeFormGroup): IMensaje | NewMensaje {
    return this.convertMensajeRawValueToMensaje(form.getRawValue() as MensajeFormRawValue | NewMensajeFormRawValue);
  }

  resetForm(form: MensajeFormGroup, mensaje: MensajeFormGroupInput): void {
    const mensajeRawValue = this.convertMensajeToMensajeRawValue({ ...this.getFormDefaults(), ...mensaje });
    form.reset({
      ...mensajeRawValue,
      id: { value: mensajeRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): MensajeFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaEnvio: currentTime,
      leido: false,
    };
  }

  private convertMensajeRawValueToMensaje(rawMensaje: MensajeFormRawValue | NewMensajeFormRawValue): IMensaje | NewMensaje {
    return {
      ...rawMensaje,
      fechaEnvio: dayjs(rawMensaje.fechaEnvio, DATE_TIME_FORMAT),
    };
  }

  private convertMensajeToMensajeRawValue(
    mensaje: IMensaje | (Partial<NewMensaje> & MensajeFormDefaults),
  ): MensajeFormRawValue | PartialWithRequiredKeyOf<NewMensajeFormRawValue> {
    return {
      ...mensaje,
      fechaEnvio: mensaje.fechaEnvio ? mensaje.fechaEnvio.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
