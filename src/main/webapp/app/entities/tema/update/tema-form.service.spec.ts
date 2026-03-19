import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../tema.test-samples';

import { TemaFormService } from './tema-form.service';

describe('Tema Form Service', () => {
  let service: TemaFormService;

  beforeEach(() => {
    service = TestBed.inject(TemaFormService);
  });

  describe('Service methods', () => {
    describe('createTemaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTemaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            titulo: expect.any(Object),
            orden: expect.any(Object),
            curso: expect.any(Object),
          }),
        );
      });

      it('passing ITema should create a new form with FormGroup', () => {
        const formGroup = service.createTemaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            titulo: expect.any(Object),
            orden: expect.any(Object),
            curso: expect.any(Object),
          }),
        );
      });
    });

    describe('getTema', () => {
      it('should return NewTema for default Tema initial value', () => {
        const formGroup = service.createTemaFormGroup(sampleWithNewData);

        const tema = service.getTema(formGroup);

        expect(tema).toMatchObject(sampleWithNewData);
      });

      it('should return NewTema for empty Tema initial value', () => {
        const formGroup = service.createTemaFormGroup();

        const tema = service.getTema(formGroup);

        expect(tema).toMatchObject({});
      });

      it('should return ITema', () => {
        const formGroup = service.createTemaFormGroup(sampleWithRequiredData);

        const tema = service.getTema(formGroup);

        expect(tema).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITema should not enable id FormControl', () => {
        const formGroup = service.createTemaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTema should disable id FormControl', () => {
        const formGroup = service.createTemaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
