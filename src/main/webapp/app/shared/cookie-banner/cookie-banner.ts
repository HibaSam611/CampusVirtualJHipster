/* eslint-disable no-console */
import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

@Component({
  selector: 'jhi-cookie-banner',
  standalone: true,
  imports: [CommonModule, FontAwesomeModule],
  templateUrl: './cookie-banner.html',
  styleUrls: ['./cookie-banner.scss'],
})
export class CookieBannerComponent implements OnInit {
  // Signal para controlar si se muestra o no el banner
  mostrarBanner = signal<boolean>(false);

  ngOnInit(): void {
    // Comprobamos si ya hay una decisión guardada
    const cookieConsent = localStorage.getItem('melit_cookie_consent');
    // Si no hay decisión, mostramos el banner
    if (!cookieConsent) {
      this.mostrarBanner.set(true);
    }
  }

  aceptarTodas(): void {
    localStorage.setItem('melit_cookie_consent', 'accepted');
    this.mostrarBanner.set(false);
    // 🚀 AQUÍ: Inicializarías Google Analytics, píxeles de Facebook, etc.
    this.activarScriptsDeTerceros();
  }

  rechazarTodas(): void {
    localStorage.setItem('melit_cookie_consent', 'rejected');
    this.mostrarBanner.set(false);
    // Solo se usarían cookies técnicas necesarias (sesión, etc.)
  }

  private activarScriptsDeTerceros(): void {
    // Lógica para inyectar scripts de tracking si procede
    console.log('Cookies aceptadas: Cargando Analytics para MELIT...');
  }
}
