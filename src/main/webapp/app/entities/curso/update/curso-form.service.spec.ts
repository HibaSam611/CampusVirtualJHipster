import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../curso.test-samples';

import { CursoFormService } from './curso-form.service';

describe('Curso Form Service', () => {
  let service: CursoFormService;

  beforeEach(() => {
    service = TestBed.inject(CursoFormService);
  });

  describe('Service methods', () => {
    describe('createCursoFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCursoFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombre: expect.any(Object),
            descripcion: expect.any(Object),
            esPublico: expect.any(Object),
            contrasenaAcceso: expect.any(Object),
            fechaCreacion: expect.any(Object),
            profesor: expect.any(Object),
            alumnoses: expect.any(Object),
          }),
        );
      });

      it('passing ICurso should create a new form with FormGroup', () => {
        const formGroup = service.createCursoFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombre: expect.any(Object),
            descripcion: expect.any(Object),
            esPublico: expect.any(Object),
            contrasenaAcceso: expect.any(Object),
            fechaCreacion: expect.any(Object),
            profesor: expect.any(Object),
            alumnoses: expect.any(Object),
          }),
        );
      });
    });

    describe('getCurso', () => {
      it('should return NewCurso for default Curso initial value', () => {
        const formGroup = service.createCursoFormGroup(sampleWithNewData);

        const curso = service.getCurso(formGroup);

        expect(curso).toMatchObject(sampleWithNewData);
      });

      it('should return NewCurso for empty Curso initial value', () => {
        const formGroup = service.createCursoFormGroup();

        const curso = service.getCurso(formGroup);

        expect(curso).toMatchObject({});
      });

      it('should return ICurso', () => {
        const formGroup = service.createCursoFormGroup(sampleWithRequiredData);

        const curso = service.getCurso(formGroup);

        expect(curso).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICurso should not enable id FormControl', () => {
        const formGroup = service.createCursoFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCurso should disable id FormControl', () => {
        const formGroup = service.createCursoFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
