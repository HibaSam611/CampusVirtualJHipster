import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TemaService } from 'app/entities/tema/service/tema.service';
import { ITema } from 'app/entities/tema/tema.model';
import { TareaService } from '../service/tarea.service';
import { ITarea } from '../tarea.model';

import { TareaFormService } from './tarea-form.service';
import { TareaUpdate } from './tarea-update';

describe('Tarea Management Update Component', () => {
  let comp: TareaUpdate;
  let fixture: ComponentFixture<TareaUpdate>;
  let activatedRoute: ActivatedRoute;
  let tareaFormService: TareaFormService;
  let tareaService: TareaService;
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

    fixture = TestBed.createComponent(TareaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    tareaFormService = TestBed.inject(TareaFormService);
    tareaService = TestBed.inject(TareaService);
    temaService = TestBed.inject(TemaService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Tema query and add missing value', () => {
      const tarea: ITarea = { id: 11832 };
      const tema: ITema = { id: 8634 };
      tarea.tema = tema;

      const temaCollection: ITema[] = [{ id: 8634 }];
      vitest.spyOn(temaService, 'query').mockReturnValue(of(new HttpResponse({ body: temaCollection })));
      const additionalTemas = [tema];
      const expectedCollection: ITema[] = [...additionalTemas, ...temaCollection];
      vitest.spyOn(temaService, 'addTemaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tarea });
      comp.ngOnInit();

      expect(temaService.query).toHaveBeenCalled();
      expect(temaService.addTemaToCollectionIfMissing).toHaveBeenCalledWith(
        temaCollection,
        ...additionalTemas.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.temasSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const tarea: ITarea = { id: 11832 };
      const tema: ITema = { id: 8634 };
      tarea.tema = tema;

      activatedRoute.data = of({ tarea });
      comp.ngOnInit();

      expect(comp.temasSharedCollection()).toContainEqual(tema);
      expect(comp.tarea).toEqual(tarea);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITarea>();
      const tarea = { id: 24938 };
      vitest.spyOn(tareaFormService, 'getTarea').mockReturnValue(tarea);
      vitest.spyOn(tareaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tarea });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tarea);
      saveSubject.complete();

      // THEN
      expect(tareaFormService.getTarea).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(tareaService.update).toHaveBeenCalledWith(expect.objectContaining(tarea));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITarea>();
      const tarea = { id: 24938 };
      vitest.spyOn(tareaFormService, 'getTarea').mockReturnValue({ id: null });
      vitest.spyOn(tareaService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tarea: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tarea);
      saveSubject.complete();

      // THEN
      expect(tareaFormService.getTarea).toHaveBeenCalled();
      expect(tareaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITarea>();
      const tarea = { id: 24938 };
      vitest.spyOn(tareaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tarea });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(tareaService.update).toHaveBeenCalled();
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
