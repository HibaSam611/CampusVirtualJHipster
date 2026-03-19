import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IMaterial, NewMaterial } from '../material.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IMaterial for edit and NewMaterialFormGroupInput for create.
 */
type MaterialFormGroupInput = IMaterial | PartialWithRequiredKeyOf<NewMaterial>;

type MaterialFormDefaults = Pick<NewMaterial, 'id'>;

type MaterialFormGroupContent = {
  id: FormControl<IMaterial['id'] | NewMaterial['id']>;
  titulo: FormControl<IMaterial['titulo']>;
  rutaArchivo: FormControl<IMaterial['rutaArchivo']>;
  enlaceExterno: FormControl<IMaterial['enlaceExterno']>;
  tema: FormControl<IMaterial['tema']>;
};

export type MaterialFormGroup = FormGroup<MaterialFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class MaterialFormService {
  createMaterialFormGroup(material?: MaterialFormGroupInput): MaterialFormGroup {
    const materialRawValue = {
      ...this.getFormDefaults(),
      ...(material ?? { id: null }),
    };
    return new FormGroup<MaterialFormGroupContent>({
      id: new FormControl(
        { value: materialRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      titulo: new FormControl(materialRawValue.titulo, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      rutaArchivo: new FormControl(materialRawValue.rutaArchivo, {
        validators: [Validators.maxLength(500)],
      }),
      enlaceExterno: new FormControl(materialRawValue.enlaceExterno, {
        validators: [Validators.maxLength(1000)],
      }),
      tema: new FormControl(materialRawValue.tema, {
        validators: [Validators.required],
      }),
    });
  }

  getMaterial(form: MaterialFormGroup): IMaterial | NewMaterial {
    return form.getRawValue() as IMaterial | NewMaterial;
  }

  resetForm(form: MaterialFormGroup, material: MaterialFormGroupInput): void {
    const materialRawValue = { ...this.getFormDefaults(), ...material };
    form.reset({
      ...materialRawValue,
      id: { value: materialRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): MaterialFormDefaults {
    return {
      id: null,
    };
  }
}
