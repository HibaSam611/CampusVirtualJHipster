import { ITema } from 'app/entities/tema/tema.model';

export interface IMaterial {
  id: number;
  titulo?: string | null;
  rutaArchivo?: string | null;
  enlaceExterno?: string | null;
  tema?: Pick<ITema, 'id' | 'titulo'> | null;
}

export type NewMaterial = Omit<IMaterial, 'id'> & { id: null };
