import { ITema, NewTema } from './tema.model';

export const sampleWithRequiredData: ITema = {
  id: 23892,
  titulo: 'numeracy oof nor',
  orden: 28590,
};

export const sampleWithPartialData: ITema = {
  id: 327,
  titulo: 'toward',
  orden: 4221,
};

export const sampleWithFullData: ITema = {
  id: 22321,
  titulo: 'irk',
  orden: 9762,
};

export const sampleWithNewData: NewTema = {
  titulo: 'onto round',
  orden: 13269,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
