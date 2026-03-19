import dayjs from 'dayjs/esm';

import { EstadoEntrega } from 'app/entities/enumerations/estado-entrega.model';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { IUser } from 'app/entities/user/user.model';

export interface IEntrega {
  id: number;
  fechaInicio?: dayjs.Dayjs | null;
  fechaEntrega?: dayjs.Dayjs | null;
  rutaArchivo?: string | null;
  nota?: number | null;
  feedbackProfesor?: string | null;
  estado?: keyof typeof EstadoEntrega | null;
  tarea?: Pick<ITarea, 'id' | 'titulo'> | null;
  alumno?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewEntrega = Omit<IEntrega, 'id'> & { id: null };
