import { IMaterial, NewMaterial } from './material.model';

export const sampleWithRequiredData: IMaterial = {
  id: 28810,
  titulo: 'ew',
};

export const sampleWithPartialData: IMaterial = {
  id: 27555,
  titulo: 'jubilantly miserly minus',
  enlaceExterno: 'omelet far dual',
};

export const sampleWithFullData: IMaterial = {
  id: 24846,
  titulo: 'ready whether',
  rutaArchivo: 'sequester before neat',
  enlaceExterno: 'boo unlike atrium',
};

export const sampleWithNewData: NewMaterial = {
  titulo: 'begonia which shore',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
