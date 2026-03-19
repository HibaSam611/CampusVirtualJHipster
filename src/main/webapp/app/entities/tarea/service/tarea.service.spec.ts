import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ITarea } from '../tarea.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../tarea.test-samples';

import { RestTarea, TareaService } from './tarea.service';

const requireRestSample: RestTarea = {
  ...sampleWithRequiredData,
  fechaLimite: sampleWithRequiredData.fechaLimite?.toJSON(),
};

describe('Tarea Service', () => {
  let service: TareaService;
  let httpMock: HttpTestingController;
  let expectedResult: ITarea | ITarea[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TareaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a Tarea', () => {
      const tarea = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(tarea).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Tarea', () => {
      const tarea = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(tarea).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Tarea', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Tarea', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Tarea', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addTareaToCollectionIfMissing', () => {
      it('should add a Tarea to an empty array', () => {
        const tarea: ITarea = sampleWithRequiredData;
        expectedResult = service.addTareaToCollectionIfMissing([], tarea);
        expect(expectedResult).toEqual([tarea]);
      });

      it('should not add a Tarea to an array that contains it', () => {
        const tarea: ITarea = sampleWithRequiredData;
        const tareaCollection: ITarea[] = [
          {
            ...tarea,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTareaToCollectionIfMissing(tareaCollection, tarea);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Tarea to an array that doesn't contain it", () => {
        const tarea: ITarea = sampleWithRequiredData;
        const tareaCollection: ITarea[] = [sampleWithPartialData];
        expectedResult = service.addTareaToCollectionIfMissing(tareaCollection, tarea);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(tarea);
      });

      it('should add only unique Tarea to an array', () => {
        const tareaArray: ITarea[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const tareaCollection: ITarea[] = [sampleWithRequiredData];
        expectedResult = service.addTareaToCollectionIfMissing(tareaCollection, ...tareaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const tarea: ITarea = sampleWithRequiredData;
        const tarea2: ITarea = sampleWithPartialData;
        expectedResult = service.addTareaToCollectionIfMissing([], tarea, tarea2);
        expect(expectedResult).toEqual([tarea, tarea2]);
      });

      it('should accept null and undefined values', () => {
        const tarea: ITarea = sampleWithRequiredData;
        expectedResult = service.addTareaToCollectionIfMissing([], null, tarea, undefined);
        expect(expectedResult).toEqual([tarea]);
      });

      it('should return initial array if no Tarea is added', () => {
        const tareaCollection: ITarea[] = [sampleWithRequiredData];
        expectedResult = service.addTareaToCollectionIfMissing(tareaCollection, undefined, null);
        expect(expectedResult).toEqual(tareaCollection);
      });
    });

    describe('compareTarea', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTarea(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 24938 };
        const entity2 = null;

        const compareResult1 = service.compareTarea(entity1, entity2);
        const compareResult2 = service.compareTarea(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 24938 };
        const entity2 = { id: 11832 };

        const compareResult1 = service.compareTarea(entity1, entity2);
        const compareResult2 = service.compareTarea(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 24938 };
        const entity2 = { id: 24938 };

        const compareResult1 = service.compareTarea(entity1, entity2);
        const compareResult2 = service.compareTarea(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
