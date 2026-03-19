import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TemaService } from 'app/entities/tema/service/tema.service';
import { ITema } from 'app/entities/tema/tema.model';
import { IMaterial } from '../material.model';
import { MaterialService } from '../service/material.service';

import { MaterialFormService } from './material-form.service';
import { MaterialUpdate } from './material-update';

describe('Material Management Update Component', () => {
  let comp: MaterialUpdate;
  let fixture: ComponentFixture<MaterialUpdate>;
  let activatedRoute: ActivatedRoute;
  let materialFormService: MaterialFormService;
  let materialService: MaterialService;
  let temaService: TemaService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(MaterialUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    materialFormService = TestBed.inject(MaterialFormService);
    materialService = TestBed.inject(MaterialService);
    temaService = TestBed.inject(TemaService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Tema query and add missing value', () => {
      const material: IMaterial = { id: 3829 };
      const tema: ITema = { id: 8634 };
      material.tema = tema;

      const temaCollection: ITema[] = [{ id: 8634 }];
      vitest.spyOn(temaService, 'query').mockReturnValue(of(new HttpResponse({ body: temaCollection })));
      const additionalTemas = [tema];
      const expectedCollection: ITema[] = [...additionalTemas, ...temaCollection];
      vitest.spyOn(temaService, 'addTemaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ material });
      comp.ngOnInit();

      expect(temaService.query).toHaveBeenCalled();
      expect(temaService.addTemaToCollectionIfMissing).toHaveBeenCalledWith(
        temaCollection,
        ...additionalTemas.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.temasSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const material: IMaterial = { id: 3829 };
      const tema: ITema = { id: 8634 };
      material.tema = tema;

      activatedRoute.data = of({ material });
      comp.ngOnInit();

      expect(comp.temasSharedCollection()).toContainEqual(tema);
      expect(comp.material).toEqual(material);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IMaterial>();
      const material = { id: 10021 };
      vitest.spyOn(materialFormService, 'getMaterial').mockReturnValue(material);
      vitest.spyOn(materialService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ material });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(material);
      saveSubject.complete();

      // THEN
      expect(materialFormService.getMaterial).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(materialService.update).toHaveBeenCalledWith(expect.objectContaining(material));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IMaterial>();
      const material = { id: 10021 };
      vitest.spyOn(materialFormService, 'getMaterial').mockReturnValue({ id: null });
      vitest.spyOn(materialService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ material: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(material);
      saveSubject.complete();

      // THEN
      expect(materialFormService.getMaterial).toHaveBeenCalled();
      expect(materialService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IMaterial>();
      const material = { id: 10021 };
      vitest.spyOn(materialService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ material });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(materialService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareTema', () => {
      it('should forward to temaService', () => {
        const entity = { id: 8634 };
        const entity2 = { id: 26723 };
        vitest.spyOn(temaService, 'compareTema');
        comp.compareTema(entity, entity2);
        expect(temaService.compareTema).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
