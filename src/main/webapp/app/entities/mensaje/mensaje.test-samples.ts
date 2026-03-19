import dayjs from 'dayjs/esm';

import { IMensaje, NewMensaje } from './mensaje.model';

export const sampleWithRequiredData: IMensaje = {
  id: 24278,
  contenido: 'anti snuggle whistle',
  fechaEnvio: dayjs('2026-03-18T12:42'),
  leido: true,
};

export const sampleWithPartialData: IMensaje = {
  id: 20272,
  contenido: 'past oxidise painfully',
  fechaEnvio: dayjs('2026-03-19T05:57'),
  leido: true,
};

export const sampleWithFullData: IMensaje = {
  id: 2104,
  contenido: 'now towards gosh',
  fechaEnvio: dayjs('2026-03-18T15:06'),
  leido: false,
};

export const sampleWithNewData: NewMensaje = {
  contenido: 'nudge linear',
  fechaEnvio: dayjs('2026-03-19T08:22'),
  leido: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
