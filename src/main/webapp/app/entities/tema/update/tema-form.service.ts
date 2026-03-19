import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ITema, NewTema } from '../tema.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITema for edit and NewTemaFormGroupInput for create.
 */
type TemaFormGroupInput = ITema | PartialWithRequiredKeyOf<NewTema>;

type TemaFormDefaults = Pick<NewTema, 'id'>;

type TemaFormGroupContent = {
  id: FormControl<ITema['id'] | NewTema['id']>;
  titulo: FormControl<ITema['titulo']>;
  orden: FormControl<ITema['orden']>;
  curso: FormControl<ITema['curso']>;
};

export type TemaFormGroup = FormGroup<TemaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TemaFormService {
  createTemaFormGroup(tema?: TemaFormGroupInput): TemaFormGroup {
    const temaRawValue = {
      ...this.getFormDefaults(),
      ...(tema ?? { id: null }),
    };
    return new FormGroup<TemaFormGroupContent>({
      id: new FormControl(
        { value: temaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      titulo: new FormControl(temaRawValue.titulo, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      orden: new FormControl(temaRawValue.orden, {
        validators: [Validators.required, Validators.min(1)],
      }),
      curso: new FormControl(temaRawValue.curso, {
        validators: [Validators.required],
      }),
    });
  }

  getTema(form: TemaFormGroup): ITema | NewTema {
    return form.getRawValue() as ITema | NewTema;
  }

  resetForm(form: TemaFormGroup, tema: TemaFormGroupInput): void {
    const temaRawValue = { ...this.getFormDefaults(), ...tema };
    form.reset({
      ...temaRawValue,
      id: { value: temaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TemaFormDefaults {
    return {
      id: null,
    };
  }
}
