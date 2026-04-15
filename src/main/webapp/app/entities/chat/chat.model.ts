import dayjs from 'dayjs/esm';

import { ICurso } from 'app/entities/curso/curso.model';
import { IUser } from 'app/entities/user/user.model';

export interface IChat {
  id: number;
  nombre?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  curso?: Pick<ICurso, 'id' | 'nombre'> | null;
  admin?: (Pick<IUser, 'id' | 'login'> & { imageUrl?: string | null }) | null;
  usuarioses?: (Pick<IUser, 'id' | 'login'> & { imageUrl?: string | null })[] | null;
}

export type NewChat = Omit<IChat, 'id'> & { id: null };
