import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, inject, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, FormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import { TranslateDirective } from 'app/shared/language';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateService, TranslateModule } from '@ngx-translate/core';

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  radius: number;
}

@Component({
  selector: 'jhi-login',
  imports: [TranslateDirective, TranslateModule, ReactiveFormsModule, FormsModule, RouterLink, FontAwesomeModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export default class Login implements OnInit, AfterViewInit, OnDestroy {
  username = viewChild.required<ElementRef<HTMLInputElement>>('username');
  particlesCanvas = viewChild<ElementRef<HTMLCanvasElement>>('particlesCanvas');

  readonly authenticationError = signal(false);
  readonly mostrarPassword = signal(false);
  readonly cargandoLogin = signal(false);
  readonly horaActual = signal('');

  loginForm = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    rememberMe: new FormControl(false, { nonNullable: true, validators: [Validators.required] }),
  });

  private readonly translateService = inject(TranslateService);
  private readonly accountService = inject(AccountService);
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);

  // Estado interno de la animación de partículas
  private particles: Particle[] = [];
  private animationFrameId: number | null = null;
  private resizeObserver: ResizeObserver | null = null;
  private intervalReloj: any = null;

  get idiomaActual(): string {
    // eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
    return this.translateService.getCurrentLang() ?? sessionStorage.getItem('locale') ?? localStorage.getItem('locale') ?? 'es';
  }

  get saludo(): string {
    const h = new Date().getHours();
    const lang = this.idiomaActual;

    if (lang === 'en') {
      if (h >= 6 && h < 13) return 'Good morning';
      if (h >= 13 && h < 21) return 'Good afternoon';
      return 'Good evening';
    }

    if (h >= 6 && h < 13) return 'Buenos días';
    if (h >= 13 && h < 21) return 'Buenas tardes';
    return 'Buenas noches';
  }

  cambiarIdioma(idioma: string): void {
    this.translateService.use(idioma);
    sessionStorage.setItem('locale', idioma);
    localStorage.setItem('locale', idioma);
  }

  togglePassword(): void {
    this.mostrarPassword.update(v => !v);
  }

  ngOnInit(): void {
    this.accountService.identity().subscribe(() => {
      if (this.accountService.isAuthenticated()) {
        this.router.navigate(['']);
      }
    });

    // Reloj en vivo: actualiza cada minuto
    this.actualizarReloj();
    this.intervalReloj = setInterval(() => this.actualizarReloj(), 30000);
  }

  ngAfterViewInit(): void {
    this.username().nativeElement.focus();
    this.iniciarParticulas();
  }

  ngOnDestroy(): void {
    if (this.animationFrameId != null) cancelAnimationFrame(this.animationFrameId);
    if (this.resizeObserver) this.resizeObserver.disconnect();
    if (this.intervalReloj) clearInterval(this.intervalReloj);
  }

  login(): void {
    this.cargandoLogin.set(true);
    this.loginService.login(this.loginForm.getRawValue()).subscribe({
      next: () => {
        this.authenticationError.set(false);
        this.accountService.identity(true).subscribe(() => {
          if (!this.router.currentNavigation()) {
            this.router.navigate(['']);
          }
        });
      },
      error: () => {
        this.authenticationError.set(true);
        this.cargandoLogin.set(false);
      },
    });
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

    // Generamos un nº de partículas proporcional al área visible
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

      // Mover y dibujar partículas
      for (const p of this.particles) {
        p.x += p.vx;
        p.y += p.vy;

        // Rebote contra los bordes del canvas
        if (p.x < 0 || p.x > r.width) p.vx *= -1;
        if (p.y < 0 || p.y > r.height) p.vy *= -1;

        ctx.beginPath();
        ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(255, 255, 255, 0.7)';
        ctx.fill();
      }

      // Dibujar líneas entre partículas cercanas (efecto red neuronal)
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

    // Si la ventana cambia de tamaño, reajustamos
    this.resizeObserver = new ResizeObserver(() => ajustarTamano());
    this.resizeObserver.observe(canvas);
  }
}
