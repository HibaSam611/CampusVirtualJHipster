/* eslint-disable @angular-eslint/prefer-inject */
/* eslint-disable prettier/prettier */
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'jhi-curso',
  template: '',
  imports: [],
})
export class Curso implements OnInit {
  constructor(private router: Router) {}

  ngOnInit(): void {
    this.router.navigate(['/cursos/otros-cursos']);
  }
}
