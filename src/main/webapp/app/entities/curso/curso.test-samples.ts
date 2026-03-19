import dayjs from 'dayjs/esm';

import { ICurso, NewCurso } from './curso.model';

export const sampleWithRequiredData: ICurso = {
  id: 10742,
  nombre: 'contrail present',
  esPublico: true,
  fechaCreacion: dayjs('2026-03-18T22:51'),
};

export const sampleWithPartialData: ICurso = {
  id: 28438,
  nombre: 'mmm',
  esPublico: true,
  contrasenaAcceso: 'before',
  fechaCreacion: dayjs('2026-03-18T11:49'),
};

export const sampleWithFullData: ICurso = {
  id: 24432,
  nombre: 'switch',
  descripcion: 'never into',
  esPublico: true,
  contrasenaAcceso: 'royal',
  fechaCreacion: dayjs('2026-03-19T06:00'),
};

export const sampleWithNewData: NewCurso = {
  nombre: 'equal',
  esPublico: true,
  fechaCreacion: dayjs('2026-03-18T20:11'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
