import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FullCalendarModule } from '@fullcalendar/angular';
import { CalendarOptions } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import esLocale from '@fullcalendar/core/locales/es';
import { ApplicationConfigService } from 'app/core/config/application-config.service';

@Component({
  selector: 'jhi-calendario',
  templateUrl: './calendario.html',
  styleUrl: './calendario.scss',
  standalone: true,
  imports: [CommonModule, FullCalendarModule],
})
export default class Calendario implements OnInit {
  // 1. PRIMERO LAS VARIABLES PÚBLICAS (Arregla el member-ordering)
  calendarOptions: CalendarOptions = {
    plugins: [dayGridPlugin, interactionPlugin],
    initialView: 'dayGridMonth',
    locale: esLocale,
    headerToolbar: {
      left: 'prev,next today',
      center: 'title',
      right: 'dayGridMonth,dayGridWeek',
    },
    events: [],
    // 2. MODO "SHORTHAND" (Arregla el object-shorthand)
    eventClick(info) {
      alert(`📝 ${info.event.title}\nFecha límite: ${info.event.startStr}`);
    },
  };

  // 3. LUEGO LAS VARIABLES PRIVADAS
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);

  ngOnInit(): void {
    const url = this.applicationConfigService.getEndpointFor('api/tareas/mis-tareas-calendario');

    this.http.get<any[]>(url).subscribe({
      next: tareas => {
        const eventos = tareas
          .filter(t => t.fechaLimite)
          .map(t => ({
            title: t.titulo ?? 'Tarea',
            date: typeof t.fechaLimite === 'string' ? t.fechaLimite.substring(0, 10) : t.fechaLimite,
            backgroundColor: '#1a73e8',
            borderColor: '#0d47a1',
            textColor: '#fff',
          }));

        this.calendarOptions = { ...this.calendarOptions, events: eventos };
        this.cdr.detectChanges();
      },
      error(err) {
        console.error('❌ ERROR LLAMANDO AL BACKEND DEL CALENDARIO:', err);
      },
    });
  }
}
