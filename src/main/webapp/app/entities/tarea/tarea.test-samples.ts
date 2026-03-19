import dayjs from 'dayjs/esm';

import { ITarea, NewTarea } from './tarea.model';

export const sampleWithRequiredData: ITarea = {
  id: 5288,
  titulo: 'numeracy metallic adaptation',
  fechaLimite: dayjs('2026-03-18T21:29'),
};

export const sampleWithPartialData: ITarea = {
  id: 16985,
  titulo: 'blissfully',
  fechaLimite: dayjs('2026-03-19T05:59'),
};

export const sampleWithFullData: ITarea = {
  id: 18003,
  titulo: 'cleaner',
  enunciado: '../fake-data/blob/hipster.txt',
  fechaLimite: dayjs('2026-03-18T13:37'),
};

export const sampleWithNewData: NewTarea = {
  titulo: 'utterly furthermore',
  fechaLimite: dayjs('2026-03-19T09:02'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
