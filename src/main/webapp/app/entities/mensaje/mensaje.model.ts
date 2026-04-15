import dayjs from 'dayjs/esm';

import { IChat } from 'app/entities/chat/chat.model';
import { IUser } from 'app/entities/user/user.model';

export interface IMensaje {
  id: number;
  contenido?: string | null;
  fechaEnvio?: dayjs.Dayjs | null;
  leido?: boolean | null;
  chat?: Pick<IChat, 'id'> | null;
  creador?: (Pick<IUser, 'id' | 'login'> & { imageUrl?: string | null }) | null;
}

export type NewMensaje = Omit<IMensaje, 'id'> & { id: null };
