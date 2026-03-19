import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { IEntrega } from '../entrega.model';
import { EntregaService } from '../service/entrega.service';

import { EntregaFormService } from './entrega-form.service';
import { EntregaUpdate } from './entrega-update';

describe('Entrega Management Update Component', () => {
  let comp: EntregaUpdate;
  let fixture: ComponentFixture<EntregaUpdate>;
  let activatedRoute: ActivatedRoute;
  let entregaFormService: EntregaFormService;
  let entregaService: EntregaService;
  let tareaService: TareaService;
  let userService: UserService;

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

    fixture = TestBed.createComponent(EntregaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    entregaFormService = TestBed.inject(EntregaFormService);
    entregaService = TestBed.inject(EntregaService);
    tareaService = TestBed.inject(TareaService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Tarea query and add missing value', () => {
      const entrega: IEntrega = { id: 5892 };
      const tarea: ITarea = { id: 24938 };
      entrega.tarea = tarea;

      const tareaCollection: ITarea[] = [{ id: 24938 }];
      vitest.spyOn(tareaService, 'query').mockReturnValue(of(new HttpResponse({ body: tareaCollection })));
      const additionalTareas = [tarea];
      const expectedCollection: ITarea[] = [...additionalTareas, ...tareaCollection];
      vitest.spyOn(tareaService, 'addTareaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ entrega });
      comp.ngOnInit();

      expect(tareaService.query).toHaveBeenCalled();
      expect(tareaService.addTareaToCollectionIfMissing).toHaveBeenCalledWith(
        tareaCollection,
        ...additionalTareas.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tareasSharedCollection()).toEqual(expectedCollection);
    });

    it('should call User query and add missing value', () => {
      const entrega: IEntrega = { id: 5892 };
      const alumno: IUser = { id: 3944 };
      entrega.alumno = alumno;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [alumno];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ entrega });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const entrega: IEntrega = { id: 5892 };
      const tarea: ITarea = { id: 24938 };
      entrega.tarea = tarea;
      const alumno: IUser = { id: 3944 };
      entrega.alumno = alumno;

      activatedRoute.data = of({ entrega });
      comp.ngOnInit();

      expect(comp.tareasSharedCollection()).toContainEqual(tarea);
      expect(comp.usersSharedCollection()).toContainEqual(alumno);
      expect(comp.entrega).toEqual(entrega);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEntrega>();
      const entrega = { id: 14050 };
      vitest.spyOn(entregaFormService, 'getEntrega').mockReturnValue(entrega);
      vitest.spyOn(entregaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ entrega });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(entrega);
      saveSubject.complete();

      // THEN
      expect(entregaFormService.getEntrega).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(entregaService.update).toHaveBeenCalledWith(expect.objectContaining(entrega));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEntrega>();
      const entrega = { id: 14050 };
      vitest.spyOn(entregaFormService, 'getEntrega').mockReturnValue({ id: null });
      vitest.spyOn(entregaService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ entrega: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(entrega);
      saveSubject.complete();

      // THEN
      expect(entregaFormService.getEntrega).toHaveBeenCalled();
      expect(entregaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEntrega>();
      const entrega = { id: 14050 };
      vitest.spyOn(entregaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ entrega });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(entregaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareTarea', () => {
      it('should forward to tareaService', () => {
        const entity = { id: 24938 };
        const entity2 = { id: 11832 };
        vitest.spyOn(tareaService, 'compareTarea');
        comp.compareTarea(entity, entity2);
        expect(tareaService.compareTarea).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUser', () => {
      it('should forward to userService', () => {
        const entity = { id: 3944 };
        const entity2 = { id: 6275 };
        vitest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
