import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ITema } from '../tema.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../tema.test-samples';

import { TemaService } from './tema.service';

const requireRestSample: ITema = {
  ...sampleWithRequiredData,
};

describe('Tema Service', () => {
  let service: TemaService;
  let httpMock: HttpTestingController;
  let expectedResult: ITema | ITema[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TemaService);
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

    it('should create a Tema', () => {
      const tema = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(tema).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Tema', () => {
      const tema = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(tema).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Tema', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Tema', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Tema', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addTemaToCollectionIfMissing', () => {
      it('should add a Tema to an empty array', () => {
        const tema: ITema = sampleWithRequiredData;
        expectedResult = service.addTemaToCollectionIfMissing([], tema);
        expect(expectedResult).toEqual([tema]);
      });

      it('should not add a Tema to an array that contains it', () => {
        const tema: ITema = sampleWithRequiredData;
        const temaCollection: ITema[] = [
          {
            ...tema,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTemaToCollectionIfMissing(temaCollection, tema);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Tema to an array that doesn't contain it", () => {
        const tema: ITema = sampleWithRequiredData;
        const temaCollection: ITema[] = [sampleWithPartialData];
        expectedResult = service.addTemaToCollectionIfMissing(temaCollection, tema);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(tema);
      });

      it('should add only unique Tema to an array', () => {
        const temaArray: ITema[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const temaCollection: ITema[] = [sampleWithRequiredData];
        expectedResult = service.addTemaToCollectionIfMissing(temaCollection, ...temaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const tema: ITema = sampleWithRequiredData;
        const tema2: ITema = sampleWithPartialData;
        expectedResult = service.addTemaToCollectionIfMissing([], tema, tema2);
        expect(expectedResult).toEqual([tema, tema2]);
      });

      it('should accept null and undefined values', () => {
        const tema: ITema = sampleWithRequiredData;
        expectedResult = service.addTemaToCollectionIfMissing([], null, tema, undefined);
        expect(expectedResult).toEqual([tema]);
      });

      it('should return initial array if no Tema is added', () => {
        const temaCollection: ITema[] = [sampleWithRequiredData];
        expectedResult = service.addTemaToCollectionIfMissing(temaCollection, undefined, null);
        expect(expectedResult).toEqual(temaCollection);
      });
    });

    describe('compareTema', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTema(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 8634 };
        const entity2 = null;

        const compareResult1 = service.compareTema(entity1, entity2);
        const compareResult2 = service.compareTema(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 8634 };
        const entity2 = { id: 26723 };

        const compareResult1 = service.compareTema(entity1, entity2);
        const compareResult2 = service.compareTema(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 8634 };
        const entity2 = { id: 8634 };

        const compareResult1 = service.compareTema(entity1, entity2);
        const compareResult2 = service.compareTema(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
