/* eslint-disable prettier/prettier */
import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICurso, NewCurso } from '../curso.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICurso for edit and NewCursoFormGroupInput for create.
 */
type CursoFormGroupInput = ICurso | PartialWithRequiredKeyOf<NewCurso>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICurso | NewCurso> = Omit<T, 'fechaCreacion'> & {
  fechaCreacion?: string | null;
};

type CursoFormRawValue = FormValueOf<ICurso>;

type NewCursoFormRawValue = FormValueOf<NewCurso>;

type CursoFormDefaults = Pick<NewCurso, 'id' | 'esPublico' | 'fechaCreacion' | 'alumnoses'>;

type CursoFormGroupContent = {
  id: FormControl<CursoFormRawValue['id'] | NewCurso['id']>;
  nombre: FormControl<CursoFormRawValue['nombre']>;
  descripcion: FormControl<CursoFormRawValue['descripcion']>;
  esPublico: FormControl<CursoFormRawValue['esPublico']>;
  contrasenaAcceso: FormControl<CursoFormRawValue['contrasenaAcceso']>;
  fechaCreacion: FormControl<CursoFormRawValue['fechaCreacion']>;
  rutaImagen: FormControl<CursoFormRawValue['rutaImagen']>;
  profesor: FormControl<CursoFormRawValue['profesor']>;
  alumnoses: FormControl<CursoFormRawValue['alumnoses']>;
};

export type CursoFormGroup = FormGroup<CursoFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CursoFormService {
  createCursoFormGroup(curso?: CursoFormGroupInput): CursoFormGroup {
    const cursoRawValue = this.convertCursoToCursoRawValue({
      ...this.getFormDefaults(),
      ...(curso ?? { id: null }),
    });

    return new FormGroup<CursoFormGroupContent>({
      id: new FormControl(
        { value: cursoRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombre: new FormControl(cursoRawValue.nombre, {
        validators: [Validators.required, Validators.minLength(3), Validators.maxLength(150)],
      }),
      descripcion: new FormControl(cursoRawValue.descripcion, {
        validators: [Validators.maxLength(1000)],
      }),
      esPublico: new FormControl(cursoRawValue.esPublico, {
        validators: [Validators.required],
      }),
      contrasenaAcceso: new FormControl(cursoRawValue.contrasenaAcceso, {
        validators: [Validators.maxLength(255)],
      }),
      fechaCreacion: new FormControl(cursoRawValue.fechaCreacion, {
        validators: [Validators.required],
      }),
      rutaImagen: new FormControl(cursoRawValue.rutaImagen),
      profesor: new FormControl(cursoRawValue.profesor, {
        validators: [Validators.required],
      }),
      alumnoses: new FormControl(cursoRawValue.alumnoses ?? []),
    });
  }

  getCurso(form: CursoFormGroup): ICurso | NewCurso {
    return this.convertCursoRawValueToCurso(form.getRawValue() as CursoFormRawValue | NewCursoFormRawValue);
  }

  resetForm(form: CursoFormGroup, curso: CursoFormGroupInput): void {
    const cursoRawValue = this.convertCursoToCursoRawValue({ ...this.getFormDefaults(), ...curso });
    form.reset({
      ...cursoRawValue,
      id: { value: cursoRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): CursoFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      esPublico: true,
      fechaCreacion: currentTime,
      alumnoses: [],
    };
  }

  private convertCursoRawValueToCurso(rawCurso: CursoFormRawValue | NewCursoFormRawValue): ICurso | NewCurso {
    return {
      ...rawCurso,
      fechaCreacion: dayjs(rawCurso.fechaCreacion, DATE_TIME_FORMAT),
    };
  }

  private convertCursoToCursoRawValue(
    curso: ICurso | (Partial<NewCurso> & CursoFormDefaults),
  ): CursoFormRawValue | PartialWithRequiredKeyOf<NewCursoFormRawValue> {
    return {
      ...curso,
      fechaCreacion: curso.fechaCreacion ? curso.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      alumnoses: curso.alumnoses ?? [],
    };
  }
}
