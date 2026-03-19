import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { ICurso } from 'app/entities/curso/curso.model';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { TemaService } from '../service/tema.service';
import { ITema } from '../tema.model';

import { TemaFormService } from './tema-form.service';
import { TemaUpdate } from './tema-update';

describe('Tema Management Update Component', () => {
  let comp: TemaUpdate;
  let fixture: ComponentFixture<TemaUpdate>;
  let activatedRoute: ActivatedRoute;
  let temaFormService: TemaFormService;
  let temaService: TemaService;
  let cursoService: CursoService;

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

    fixture = TestBed.createComponent(TemaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    temaFormService = TestBed.inject(TemaFormService);
    temaService = TestBed.inject(TemaService);
    cursoService = TestBed.inject(CursoService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Curso query and add missing value', () => {
      const tema: ITema = { id: 26723 };
      const curso: ICurso = { id: 1874 };
      tema.curso = curso;

      const cursoCollection: ICurso[] = [{ id: 1874 }];
      vitest.spyOn(cursoService, 'query').mockReturnValue(of(new HttpResponse({ body: cursoCollection })));
      const additionalCursos = [curso];
      const expectedCollection: ICurso[] = [...additionalCursos, ...cursoCollection];
      vitest.spyOn(cursoService, 'addCursoToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tema });
      comp.ngOnInit();

      expect(cursoService.query).toHaveBeenCalled();
      expect(cursoService.addCursoToCollectionIfMissing).toHaveBeenCalledWith(
        cursoCollection,
        ...additionalCursos.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.cursosSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const tema: ITema = { id: 26723 };
      const curso: ICurso = { id: 1874 };
      tema.curso = curso;

      activatedRoute.data = of({ tema });
      comp.ngOnInit();

      expect(comp.cursosSharedCollection()).toContainEqual(curso);
      expect(comp.tema).toEqual(tema);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITema>();
      const tema = { id: 8634 };
      vitest.spyOn(temaFormService, 'getTema').mockReturnValue(tema);
      vitest.spyOn(temaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tema });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tema);
      saveSubject.complete();

      // THEN
      expect(temaFormService.getTema).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(temaService.update).toHaveBeenCalledWith(expect.objectContaining(tema));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITema>();
      const tema = { id: 8634 };
      vitest.spyOn(temaFormService, 'getTema').mockReturnValue({ id: null });
      vitest.spyOn(temaService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tema: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tema);
      saveSubject.complete();

      // THEN
      expect(temaFormService.getTema).toHaveBeenCalled();
      expect(temaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITema>();
      const tema = { id: 8634 };
      vitest.spyOn(temaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tema });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(temaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCurso', () => {
      it('should forward to cursoService', () => {
        const entity = { id: 1874 };
        const entity2 = { id: 13472 };
        vitest.spyOn(cursoService, 'compareCurso');
        comp.compareCurso(entity, entity2);
        expect(cursoService.compareCurso).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
