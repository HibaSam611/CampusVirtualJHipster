import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IChat, NewChat } from '../chat.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IChat for edit and NewChatFormGroupInput for create.
 */
type ChatFormGroupInput = IChat | PartialWithRequiredKeyOf<NewChat>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IChat | NewChat> = Omit<T, 'fechaCreacion'> & {
  fechaCreacion?: string | null;
};

type ChatFormRawValue = FormValueOf<IChat>;

type NewChatFormRawValue = FormValueOf<NewChat>;

type ChatFormDefaults = Pick<NewChat, 'id' | 'fechaCreacion' | 'usuarioses'>;

type ChatFormGroupContent = {
  id: FormControl<ChatFormRawValue['id'] | NewChat['id']>;
  nombre: FormControl<ChatFormRawValue['nombre']>;
  fechaCreacion: FormControl<ChatFormRawValue['fechaCreacion']>;
  curso: FormControl<ChatFormRawValue['curso']>;
  admin: FormControl<ChatFormRawValue['admin']>;
  usuarioses: FormControl<ChatFormRawValue['usuarioses']>;
};

export type ChatFormGroup = FormGroup<ChatFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ChatFormService {
  createChatFormGroup(chat?: ChatFormGroupInput): ChatFormGroup {
    const chatRawValue = this.convertChatToChatRawValue({
      ...this.getFormDefaults(),
      ...(chat ?? { id: null }),
    });
    return new FormGroup<ChatFormGroupContent>({
      id: new FormControl(
        { value: chatRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombre: new FormControl(chatRawValue.nombre, {
        validators: [Validators.maxLength(150)],
      }),
      fechaCreacion: new FormControl(chatRawValue.fechaCreacion, {
        validators: [Validators.required],
      }),
      curso: new FormControl(chatRawValue.curso),
      admin: new FormControl(chatRawValue.admin),
      usuarioses: new FormControl(chatRawValue.usuarioses ?? []),
    });
  }

  getChat(form: ChatFormGroup): IChat | NewChat {
    return this.convertChatRawValueToChat(form.getRawValue() as ChatFormRawValue | NewChatFormRawValue);
  }

  resetForm(form: ChatFormGroup, chat: ChatFormGroupInput): void {
    const chatRawValue = this.convertChatToChatRawValue({ ...this.getFormDefaults(), ...chat });
    form.reset({
      ...chatRawValue,
      id: { value: chatRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ChatFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      usuarioses: [],
    };
  }

  private convertChatRawValueToChat(rawChat: ChatFormRawValue | NewChatFormRawValue): IChat | NewChat {
    return {
      ...rawChat,
      fechaCreacion: dayjs(rawChat.fechaCreacion, DATE_TIME_FORMAT),
    };
  }

  private convertChatToChatRawValue(
    chat: IChat | (Partial<NewChat> & ChatFormDefaults),
  ): ChatFormRawValue | PartialWithRequiredKeyOf<NewChatFormRawValue> {
    return {
      ...chat,
      fechaCreacion: chat.fechaCreacion ? chat.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      usuarioses: chat.usuarioses ?? [],
    };
  }
}
