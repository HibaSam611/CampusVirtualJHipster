import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IChat } from 'app/entities/chat/chat.model';
import { ChatService } from 'app/entities/chat/service/chat.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { IMensaje } from '../mensaje.model';
import { MensajeService } from '../service/mensaje.service';

import { MensajeFormService } from './mensaje-form.service';
import { MensajeUpdate } from './mensaje-update';

describe('Mensaje Management Update Component', () => {
  let comp: MensajeUpdate;
  let fixture: ComponentFixture<MensajeUpdate>;
  let activatedRoute: ActivatedRoute;
  let mensajeFormService: MensajeFormService;
  let mensajeService: MensajeService;
  let chatService: ChatService;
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

    fixture = TestBed.createComponent(MensajeUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    mensajeFormService = TestBed.inject(MensajeFormService);
    mensajeService = TestBed.inject(MensajeService);
    chatService = TestBed.inject(ChatService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Chat query and add missing value', () => {
      const mensaje: IMensaje = { id: 8136 };
      const chat: IChat = { id: 7587 };
      mensaje.chat = chat;

      const chatCollection: IChat[] = [{ id: 7587 }];
      vitest.spyOn(chatService, 'query').mockReturnValue(of(new HttpResponse({ body: chatCollection })));
      const additionalChats = [chat];
      const expectedCollection: IChat[] = [...additionalChats, ...chatCollection];
      vitest.spyOn(chatService, 'addChatToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ mensaje });
      comp.ngOnInit();

      expect(chatService.query).toHaveBeenCalled();
      expect(chatService.addChatToCollectionIfMissing).toHaveBeenCalledWith(
        chatCollection,
        ...additionalChats.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.chatsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call User query and add missing value', () => {
      const mensaje: IMensaje = { id: 8136 };
      const creador: IUser = { id: 3944 };
      mensaje.creador = creador;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [creador];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ mensaje });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const mensaje: IMensaje = { id: 8136 };
      const chat: IChat = { id: 7587 };
      mensaje.chat = chat;
      const creador: IUser = { id: 3944 };
      mensaje.creador = creador;

      activatedRoute.data = of({ mensaje });
      comp.ngOnInit();

      expect(comp.chatsSharedCollection()).toContainEqual(chat);
      expect(comp.usersSharedCollection()).toContainEqual(creador);
      expect(comp.mensaje).toEqual(mensaje);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IMensaje>();
      const mensaje = { id: 11552 };
      vitest.spyOn(mensajeFormService, 'getMensaje').mockReturnValue(mensaje);
      vitest.spyOn(mensajeService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ mensaje });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(mensaje);
      saveSubject.complete();

      // THEN
      expect(mensajeFormService.getMensaje).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(mensajeService.update).toHaveBeenCalledWith(expect.objectContaining(mensaje));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IMensaje>();
      const mensaje = { id: 11552 };
      vitest.spyOn(mensajeFormService, 'getMensaje').mockReturnValue({ id: null });
      vitest.spyOn(mensajeService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ mensaje: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(mensaje);
      saveSubject.complete();

      // THEN
      expect(mensajeFormService.getMensaje).toHaveBeenCalled();
      expect(mensajeService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IMensaje>();
      const mensaje = { id: 11552 };
      vitest.spyOn(mensajeService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ mensaje });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(mensajeService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareChat', () => {
      it('should forward to chatService', () => {
        const entity = { id: 7587 };
        const entity2 = { id: 26569 };
        vitest.spyOn(chatService, 'compareChat');
        comp.compareChat(entity, entity2);
        expect(chatService.compareChat).toHaveBeenCalledWith(entity, entity2);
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
