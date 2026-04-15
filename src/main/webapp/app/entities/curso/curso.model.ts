import dayjs from 'dayjs/esm';

import { IUser } from 'app/entities/user/user.model';

export interface ICurso {
  id: number;
  nombre?: string | null;
  descripcion?: string | null;
  esPublico?: boolean | null;
  contrasenaAcceso?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  rutaImagen?: string | null;
  profesor?: Pick<IUser, 'id' | 'login'> | null;
  alumnoses?: Pick<IUser, 'id' | 'login'>[] | null;
}

export type NewCurso = Omit<ICurso, 'id'> & { id: null };
