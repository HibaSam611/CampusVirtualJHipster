import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OtrosCursos } from './otros-cursos';

describe('OtrosCursos', () => {
  let component: OtrosCursos;
  let fixture: ComponentFixture<OtrosCursos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OtrosCursos],
    }).compileComponents();

    fixture = TestBed.createComponent(OtrosCursos);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
