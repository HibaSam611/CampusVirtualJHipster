/* eslint-disable @typescript-eslint/member-ordering */
import { Injectable, signal, effect, inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser, DOCUMENT } from '@angular/common';

export type Theme = 'light' | 'dark';

const STORAGE_KEY = 'melit-theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);
  private readonly platformId = inject(PLATFORM_ID);

  // Señal reactiva con el tema actual. Por defecto 'light'
  readonly theme = signal<Theme>(this.readInitialTheme());

  constructor() {
    // Cada vez que cambia la señal, aplicamos el cambio al <html> y guardamos en localStorage.
    effect(() => {
      const current = this.theme();
      if (!isPlatformBrowser(this.platformId)) {
        return;
      }
      const html = this.document.documentElement;
      // Atributo nativo de Bootstrap 5.3+ para activar el tema oscuro
      html.setAttribute('data-bs-theme', current);
      // Clase extra para nuestros overrides personalizados (sidebar, cards propias, etc.)
      html.classList.toggle('melit-dark', current === 'dark');
      html.classList.toggle('melit-light', current === 'light');
      try {
        localStorage.setItem(STORAGE_KEY, current);
      } catch {
        // localStorage puede fallar en modo privado — lo ignoramos sin romper la app
      }
    });
  }

  /** Cambia entre claro y oscuro */
  toggle(): void {
    this.theme.update(t => (t === 'dark' ? 'light' : 'dark'));
  }

  /** Fuerza un tema concreto */
  setTheme(t: Theme): void {
    this.theme.set(t);
  }

  /** Atajo de lectura */
  isDark(): boolean {
    return this.theme() === 'dark';
  }

  /**
   * Lee el tema inicial respetando este orden:
   *  1. Lo que haya guardado el usuario en localStorage.
   *  2. La preferencia del sistema operativo (prefers-color-scheme).
   *  3. 'light' por defecto.
   */
  private readInitialTheme(): Theme {
    if (!isPlatformBrowser(this.platformId)) {
      return 'light';
    }
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved === 'dark' || saved === 'light') {
        return saved;
      }
    } catch {
      /* ignorado */
    }
    if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
      return 'dark';
    }
    return 'light';
  }
}
