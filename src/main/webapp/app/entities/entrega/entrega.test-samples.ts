import dayjs from 'dayjs/esm';

import { IEntrega, NewEntrega } from './entrega.model';

export const sampleWithRequiredData: IEntrega = {
  id: 18286,
  fechaEntrega: dayjs('2026-03-19T01:50'),
  rutaArchivo: 'yowza',
  estado: 'CALIFICADO',
};

export const sampleWithPartialData: IEntrega = {
  id: 623,
  fechaInicio: dayjs('2026-03-19T01:25'),
  fechaEntrega: dayjs('2026-03-18T14:35'),
  rutaArchivo: 'given',
  nota: 0.41,
  feedbackProfesor: '../fake-data/blob/hipster.txt',
  estado: 'PENDIENTE',
};

export const sampleWithFullData: IEntrega = {
  id: 18312,
  fechaInicio: dayjs('2026-03-18T23:55'),
  fechaEntrega: dayjs('2026-03-18T18:36'),
  rutaArchivo: 'ice-cream',
  nota: 3.61,
  feedbackProfesor: '../fake-data/blob/hipster.txt',
  estado: 'PENDIENTE',
};

export const sampleWithNewData: NewEntrega = {
  fechaEntrega: dayjs('2026-03-18T09:18'),
  rutaArchivo: 'unlike oh',
  estado: 'ENTREGADO',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
