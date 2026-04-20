import { HttpErrorResponse } from '@angular/common/http';
import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, inject, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { TranslateModule, TranslateService } from '@ngx-translate/core';

import { EMAIL_ALREADY_USED_TYPE, LOGIN_ALREADY_USED_TYPE } from 'app/shared/jhipster/error.constants';
import { TranslateDirective } from 'app/shared/language';
import PasswordStrengthBar from '../password/password-strength-bar/password-strength-bar';

import { RegisterService } from './register.service';

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  radius: number;
}

@Component({
  selector: 'jhi-register',
  imports: [TranslateDirective, TranslateModule, RouterLink, ReactiveFormsModule, PasswordStrengthBar, FontAwesomeModule],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export default class Register implements OnInit, AfterViewInit, OnDestroy {
  login = viewChild.required<ElementRef<HTMLInputElement>>('login');
  particlesCanvas = viewChild<ElementRef<HTMLCanvasElement>>('particlesCanvas');

  readonly doNotMatch = signal(false);
  readonly error = signal(false);
  readonly errorEmailExists = signal(false);
  readonly errorUserExists = signal(false);
  readonly success = signal(false);
  readonly cargando = signal(false);
  readonly mostrarPassword = signal(false);
  readonly mostrarConfirmPassword = signal(false);
  readonly horaActual = signal('');

  registerForm = new FormGroup({
    login: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.minLength(1),
        Validators.maxLength(50),
        Validators.pattern('^[a-zA-Z0-9!$&*+=?^_`{|}~.-]+@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$|^[_.@A-Za-z0-9-]+$'),
      ],
    }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(5), Validators.maxLength(254), Validators.email],
    }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8), Validators.maxLength(50)],
    }),
    confirmPassword: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8), Validators.maxLength(50)],
    }),
  });

  private readonly translateService = inject(TranslateService);
  private readonly registerService = inject(RegisterService);

  // Estado interno de la animación de partículas (mismo enfoque que login)
  private particles: Particle[] = [];
  private animationFrameId: number | null = null;
  private resizeObserver: ResizeObserver | null = null;
  private intervalReloj: any = null;

  get idiomaActual(): string {
    // eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
    return this.translateService.getCurrentLang() ?? sessionStorage.getItem('locale') ?? localStorage.getItem('locale') ?? 'es';
  }

  /** Saludo dinámico según la hora local del usuario. */
  get saludo(): string {
    const h = new Date().getHours();
    const lang = this.idiomaActual;
    if (lang === 'en') {
      if (h >= 6 && h < 13) return 'Good morning';
      if (h >= 13 && h < 21) return 'Good afternoon';
      return 'Good evening';
    }
    if (h >= 6 && h < 13) return 'Buenos días .jhitranslate="login.greeting.morning"';
    if (h >= 13 && h < 21) return 'Buenas tardes .jhitranslate="login.greeting.afternoon"';
    return 'Buenas noches .jhitranslate="login.greeting.evening"';
  }

  cambiarIdioma(idioma: string): void {
    this.translateService.use(idioma);
    sessionStorage.setItem('locale', idioma);
    localStorage.setItem('locale', idioma);
  }

  togglePassword(): void {
    this.mostrarPassword.update(v => !v);
  }

  toggleConfirmPassword(): void {
    this.mostrarConfirmPassword.update(v => !v);
  }

  ngOnInit(): void {
    this.actualizarReloj();
    this.intervalReloj = setInterval(() => this.actualizarReloj(), 30000);
  }

  ngAfterViewInit(): void {
    this.login().nativeElement.focus();
    this.iniciarParticulas();
  }

  ngOnDestroy(): void {
    if (this.animationFrameId != null) cancelAnimationFrame(this.animationFrameId);
    if (this.resizeObserver) this.resizeObserver.disconnect();
    if (this.intervalReloj) clearInterval(this.intervalReloj);
  }

  register(): void {
    this.doNotMatch.set(false);
    this.error.set(false);
    this.errorEmailExists.set(false);
    this.errorUserExists.set(false);

    const { password, confirmPassword } = this.registerForm.getRawValue();
    if (password !== confirmPassword) {
      this.doNotMatch.set(true);
      return;
    }

    this.cargando.set(true);
    const { login, email } = this.registerForm.getRawValue();

    this.registerService
      .save({
        login,
        email,
        password,
        langKey: this.idiomaActual,
        firstName: login,
        lastName: 'Alumno MELIT',
      })
      .subscribe({
        next: () => {
          this.success.set(true);
          this.cargando.set(false);
        },
        error: response => {
          this.processError(response);
          this.cargando.set(false);
        },
      });
  }

  private processError(response: HttpErrorResponse): void {
    console.error('🔥 MOTIVO DEL RECHAZO DEL BACKEND:', response.error);

    if (response.status === 400 && response.error.type === LOGIN_ALREADY_USED_TYPE) {
      this.errorUserExists.set(true);
    } else if (response.status === 400 && response.error.type === EMAIL_ALREADY_USED_TYPE) {
      this.errorEmailExists.set(true);
    } else {
      this.error.set(true);
    }
  }

  private actualizarReloj(): void {
    const ahora = new Date();
    const hh = String(ahora.getHours()).padStart(2, '0');
    const mm = String(ahora.getMinutes()).padStart(2, '0');
    this.horaActual.set(`${hh}:${mm}`);
  }

  private iniciarParticulas(): void {
    const canvasRef = this.particlesCanvas();
    if (!canvasRef) return;
    const canvas = canvasRef.nativeElement;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const ajustarTamano = (): void => {
      const dpr = window.devicePixelRatio || 1;
      const rect = canvas.getBoundingClientRect();
      canvas.width = rect.width * dpr;
      canvas.height = rect.height * dpr;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };
    ajustarTamano();

    const rect = canvas.getBoundingClientRect();
    const numParticulas = Math.min(90, Math.floor((rect.width * rect.height) / 14000));
    this.particles = Array.from({ length: numParticulas }, () => ({
      x: Math.random() * rect.width,
      y: Math.random() * rect.height,
      vx: (Math.random() - 0.5) * 0.4,
      vy: (Math.random() - 0.5) * 0.4,
      radius: Math.random() * 1.8 + 0.6,
    }));

    const distConexion = 130;

    const dibujar = (): void => {
      const r = canvas.getBoundingClientRect();
      ctx.clearRect(0, 0, r.width, r.height);

      for (const p of this.particles) {
        p.x += p.vx;
        p.y += p.vy;
        if (p.x < 0 || p.x > r.width) p.vx *= -1;
        if (p.y < 0 || p.y > r.height) p.vy *= -1;

        ctx.beginPath();
        ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(255, 255, 255, 0.7)';
        ctx.fill();
      }

      for (let i = 0; i < this.particles.length; i++) {
        for (let j = i + 1; j < this.particles.length; j++) {
          const a = this.particles[i];
          const b = this.particles[j];
          const dx = a.x - b.x;
          const dy = a.y - b.y;
          const dist = Math.sqrt(dx * dx + dy * dy);
          if (dist < distConexion) {
            const opacidad = 1 - dist / distConexion;
            ctx.beginPath();
            ctx.moveTo(a.x, a.y);
            ctx.lineTo(b.x, b.y);
            ctx.strokeStyle = `rgba(255, 255, 255, ${opacidad * 0.25})`;
            ctx.lineWidth = 0.6;
            ctx.stroke();
          }
        }
      }

      this.animationFrameId = requestAnimationFrame(dibujar);
    };

    dibujar();

    this.resizeObserver = new ResizeObserver(() => ajustarTamano());
    this.resizeObserver.observe(canvas);
  }
}
