import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITarea, NewTarea } from '../tarea.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITarea for edit and NewTareaFormGroupInput for create.
 */
type TareaFormGroupInput = ITarea | PartialWithRequiredKeyOf<NewTarea>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITarea | NewTarea> = Omit<T, 'fechaLimite'> & {
  fechaLimite?: string | null;
};

type TareaFormRawValue = FormValueOf<ITarea>;

type NewTareaFormRawValue = FormValueOf<NewTarea>;

type TareaFormDefaults = Pick<NewTarea, 'id' | 'fechaLimite'>;

type TareaFormGroupContent = {
  id: FormControl<TareaFormRawValue['id'] | NewTarea['id']>;
  titulo: FormControl<TareaFormRawValue['titulo']>;
  enunciado: FormControl<TareaFormRawValue['enunciado']>;
  fechaLimite: FormControl<TareaFormRawValue['fechaLimite']>;
  tema: FormControl<TareaFormRawValue['tema']>;
};

export type TareaFormGroup = FormGroup<TareaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TareaFormService {
  createTareaFormGroup(tarea?: TareaFormGroupInput): TareaFormGroup {
    const tareaRawValue = this.convertTareaToTareaRawValue({
      ...this.getFormDefaults(),
      ...(tarea ?? { id: null }),
    });
    return new FormGroup<TareaFormGroupContent>({
      id: new FormControl(
        { value: tareaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      titulo: new FormControl(tareaRawValue.titulo, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      enunciado: new FormControl(tareaRawValue.enunciado),
      fechaLimite: new FormControl(tareaRawValue.fechaLimite, {
        validators: [Validators.required],
      }),
      tema: new FormControl(tareaRawValue.tema, {
        validators: [Validators.required],
      }),
    });
  }

  getTarea(form: TareaFormGroup): ITarea | NewTarea {
    return this.convertTareaRawValueToTarea(form.getRawValue() as TareaFormRawValue | NewTareaFormRawValue);
  }

  resetForm(form: TareaFormGroup, tarea: TareaFormGroupInput): void {
    const tareaRawValue = this.convertTareaToTareaRawValue({ ...this.getFormDefaults(), ...tarea });
    form.reset({
      ...tareaRawValue,
      id: { value: tareaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TareaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaLimite: currentTime,
    };
  }

  private convertTareaRawValueToTarea(rawTarea: TareaFormRawValue | NewTareaFormRawValue): ITarea | NewTarea {
    return {
      ...rawTarea,
      fechaLimite: dayjs(rawTarea.fechaLimite, DATE_TIME_FORMAT),
    };
  }

  private convertTareaToTareaRawValue(
    tarea: ITarea | (Partial<NewTarea> & TareaFormDefaults),
  ): TareaFormRawValue | PartialWithRequiredKeyOf<NewTareaFormRawValue> {
    return {
      ...tarea,
      fechaLimite: tarea.fechaLimite ? tarea.fechaLimite.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
