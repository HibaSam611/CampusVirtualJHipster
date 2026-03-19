import dayjs from 'dayjs/esm';

import { IChat, NewChat } from './chat.model';

export const sampleWithRequiredData: IChat = {
  id: 14793,
  fechaCreacion: dayjs('2026-03-18T10:52'),
};

export const sampleWithPartialData: IChat = {
  id: 25168,
  fechaCreacion: dayjs('2026-03-19T04:49'),
};

export const sampleWithFullData: IChat = {
  id: 27153,
  nombre: 'substitution',
  fechaCreacion: dayjs('2026-03-19T02:21'),
};

export const sampleWithNewData: NewChat = {
  fechaCreacion: dayjs('2026-03-19T04:51'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
