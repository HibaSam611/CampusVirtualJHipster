/* eslint-disable @typescript-eslint/restrict-plus-operands */
/* eslint-disable @typescript-eslint/member-ordering */
import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';

import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Subscription } from 'rxjs';

@Component({
  selector: 'jhi-error',
  standalone: true,
  imports: [TranslateModule, CommonModule, RouterLink],
  templateUrl: './error.html',
  styles: `
    @import url('https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;700&family=Space+Mono:wght@400;700&display=swap');

    :host {
      display: block;
      width: 100%;
      min-height: 80vh;
    }

    .error-universe {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 80vh;
      padding: 2rem;
      position: relative;
      overflow: hidden;
      background: radial-gradient(ellipse at 20% 50%, #1a0a2e 0%, #0d0d1a 50%, #000 100%);
      border-radius: 1.5rem;
      margin: 1rem;
    }

    /* Stars background */
    .stars {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      pointer-events: none;
    }
    .star {
      position: absolute;
      background: white;
      border-radius: 50%;
      animation: twinkle 3s ease-in-out infinite;
    }

    @keyframes twinkle {
      0%,
      100% {
        opacity: 0.2;
        transform: scale(0.8);
      }
      50% {
        opacity: 1;
        transform: scale(1.2);
      }
    }

    /* Floating astronaut */
    .astronaut-container {
      position: relative;
      z-index: 2;
      animation: float 6s ease-in-out infinite;
      margin-bottom: 2rem;
    }

    @keyframes float {
      0%,
      100% {
        transform: translateY(0) rotate(-3deg);
      }
      33% {
        transform: translateY(-20px) rotate(2deg);
      }
      66% {
        transform: translateY(-10px) rotate(-1deg);
      }
    }

    .astronaut-emoji {
      font-size: 6rem;
      display: block;
      filter: drop-shadow(0 0 30px rgba(139, 92, 246, 0.5));
    }

    /* Glitch error code */
    .error-code {
      font-family: 'Space Mono', monospace;
      font-size: clamp(5rem, 12vw, 10rem);
      font-weight: 700;
      color: transparent;
      background: linear-gradient(135deg, #8b5cf6 0%, #06b6d4 50%, #f59e0b 100%);
      background-clip: text;
      -webkit-background-clip: text;
      position: relative;
      z-index: 2;
      line-height: 1;
      animation: glitch-skew 4s infinite linear alternate-reverse;
      text-shadow: none;
    }

    @keyframes glitch-skew {
      0% {
        transform: skew(0deg);
      }
      2% {
        transform: skew(2deg);
      }
      4% {
        transform: skew(0deg);
      }
      98% {
        transform: skew(0deg);
      }
      100% {
        transform: skew(-1deg);
      }
    }

    .error-title {
      font-family: 'Space Grotesk', sans-serif;
      font-size: clamp(1.2rem, 3vw, 1.8rem);
      color: #e2e8f0;
      margin-top: 1rem;
      position: relative;
      z-index: 2;
      text-align: center;
    }

    .error-subtitle {
      font-family: 'Space Grotesk', sans-serif;
      font-size: clamp(0.9rem, 2vw, 1.1rem);
      color: #94a3b8;
      margin-top: 0.5rem;
      position: relative;
      z-index: 2;
      text-align: center;
      max-width: 500px;
    }

    /* Orbit ring */
    .orbit-ring {
      position: absolute;
      width: 300px;
      height: 300px;
      border: 1px solid rgba(139, 92, 246, 0.15);
      border-radius: 50%;
      animation: spin 20s linear infinite;
      z-index: 1;
    }
    .orbit-ring::after {
      content: '';
      position: absolute;
      top: -4px;
      left: 50%;
      width: 8px;
      height: 8px;
      background: #8b5cf6;
      border-radius: 50%;
      box-shadow: 0 0 15px #8b5cf6;
    }
    .orbit-ring-2 {
      width: 450px;
      height: 450px;
      border-color: rgba(6, 182, 212, 0.1);
      animation-duration: 30s;
      animation-direction: reverse;
    }
    .orbit-ring-2::after {
      background: #06b6d4;
      box-shadow: 0 0 15px #06b6d4;
    }

    @keyframes spin {
      from {
        transform: rotate(0deg);
      }
      to {
        transform: rotate(360deg);
      }
    }

    /* CTA button */
    .btn-home {
      margin-top: 2.5rem;
      padding: 0.8rem 2.5rem;
      font-family: 'Space Grotesk', sans-serif;
      font-weight: 700;
      font-size: 1rem;
      color: white;
      background: linear-gradient(135deg, #8b5cf6, #06b6d4);
      border: none;
      border-radius: 100px;
      cursor: pointer;
      position: relative;
      z-index: 2;
      text-decoration: none;
      transition:
        transform 0.3s ease,
        box-shadow 0.3s ease;
      box-shadow: 0 4px 25px rgba(139, 92, 246, 0.4);
    }
    .btn-home:hover {
      transform: translateY(-3px) scale(1.05);
      box-shadow: 0 8px 35px rgba(139, 92, 246, 0.6);
      color: white;
    }

    /* Shooting star */
    .shooting-star {
      position: absolute;
      width: 80px;
      height: 2px;
      background: linear-gradient(to right, transparent, white);
      top: 15%;
      right: -80px;
      animation: shoot 4s ease-in infinite;
      animation-delay: 2s;
      z-index: 1;
      border-radius: 2px;
    }
    .shooting-star-2 {
      top: 40%;
      animation-delay: 5s;
      animation-duration: 3s;
    }

    @keyframes shoot {
      0% {
        transform: translateX(0) translateY(0);
        opacity: 0;
      }
      5% {
        opacity: 1;
      }
      30% {
        transform: translateX(-600px) translateY(200px);
        opacity: 0;
      }
      100% {
        transform: translateX(-600px) translateY(200px);
        opacity: 0;
      }
    }
  `,
})
export default class Error implements OnInit, OnDestroy {
  readonly errorMessage = signal<string | undefined>(undefined);
  readonly errorCode = signal<string>('404');
  readonly funMessage = signal<string>('');
  errorKey?: string;
  langChangeSubscription?: Subscription;

  private readonly translateService = inject(TranslateService);
  private readonly route = inject(ActivatedRoute);

  private funMessages404 = [
    'Houston, tenemos un problema... esta página se ha perdido en el espacio.',
    'Esta página decidió tomarse unas vacaciones permanentes.',
    'Buscamos por toda la galaxia, pero esta página no aparece.',
    'Parece que esta página fue absorbida por un agujero negro.',
    '¡Ups! Esta página se ha ido a explorar otros universos.',
  ];

  private funMessages403 = [
    'Alto ahí, intruso espacial. No tienes autorización para esta zona.',
    'Esta zona está protegida por un campo de fuerza. Acceso denegado.',
    'Solo los astronautas con credenciales pueden pasar por aquí.',
  ];

  // Generate random stars
  stars = Array.from({ length: 50 }, () => ({
    left: Math.random() * 100 + '%',
    top: Math.random() * 100 + '%',
    size: Math.random() * 3 + 1 + 'px',
    delay: Math.random() * 5 + 's',
    duration: Math.random() * 3 + 2 + 's',
  }));

  ngOnInit(): void {
    this.route.data.subscribe(routeData => {
      if (routeData.errorMessage) {
        this.errorKey = routeData.errorMessage;
        this.getErrorMessageTranslation();
        this.langChangeSubscription = this.translateService.onLangChange.subscribe(() => this.getErrorMessageTranslation());

        if (this.errorKey?.includes('403')) {
          this.errorCode.set('403');
          this.funMessage.set(this.funMessages403[Math.floor(Math.random() * this.funMessages403.length)]);
        } else {
          this.errorCode.set('404');
          this.funMessage.set(this.funMessages404[Math.floor(Math.random() * this.funMessages404.length)]);
        }
      } else {
        this.errorCode.set('¡Oops!');
        this.funMessage.set('No puedes acceder a esta página jijijijiji.');
      }
    });
  }

  ngOnDestroy(): void {
    if (this.langChangeSubscription) {
      this.langChangeSubscription.unsubscribe();
    }
  }

  private getErrorMessageTranslation(): void {
    this.errorMessage.set('');
    if (this.errorKey) {
      this.translateService.get(this.errorKey).subscribe(translatedErrorMessage => {
        this.errorMessage.set(translatedErrorMessage);
      });
    }
  }
}
