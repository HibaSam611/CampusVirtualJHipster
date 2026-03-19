import { ICurso } from 'app/entities/curso/curso.model';

export interface ITema {
  id: number;
  titulo?: string | null;
  orden?: number | null;
  curso?: Pick<ICurso, 'id' | 'nombre'> | null;
}

export type NewTema = Omit<ITema, 'id'> & { id: null };
