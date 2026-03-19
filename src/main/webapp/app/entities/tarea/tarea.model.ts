import dayjs from 'dayjs/esm';

import { ITema } from 'app/entities/tema/tema.model';

export interface ITarea {
  id: number;
  titulo?: string | null;
  enunciado?: string | null;
  fechaLimite?: dayjs.Dayjs | null;
  tema?: Pick<ITema, 'id' | 'titulo'> | null;
}

export type NewTarea = Omit<ITarea, 'id'> & { id: null };
