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
  // Inyecciones de dependencias
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);

  // Configuración del calendario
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
    eventClick: info => {
      alert(`📝 ${info.event.title}\nFecha límite: ${info.event.startStr}`);
    },
  };

  ngOnInit(): void {
    // Buscamos la ruta correcta de nuestra API.
    // Nota: JHipster normalmente necesita el 'api/' delante, así que lo dejamos puesto.
    // Le añadimos el /tareas/ que nos faltaba
    // Le añadimos el /tareas/ que nos faltaba
    const url = this.applicationConfigService.getEndpointFor('api/tareas/mis-tareas-calendario');
    this.http.get<any[]>(url).subscribe({
      next: tareas => {
        // Transformamos los datos de Java al formato que le gusta a FullCalendar
        const eventos = tareas
          .filter(t => t.fechaLimite)
          .map(t => ({
            title: t.titulo ?? 'Tarea',
            // Comprobamos si es texto para recortarlo, o si ya es un objeto fecha válido
            date: typeof t.fechaLimite === 'string' ? t.fechaLimite.substring(0, 10) : t.fechaLimite,
            backgroundColor: '#1a73e8',
            borderColor: '#0d47a1',
            textColor: '#fff',
          }));

        // Sobreescribimos las opciones del calendario con los nuevos eventos
        this.calendarOptions = { ...this.calendarOptions, events: eventos };

        // Le decimos a Angular: "¡Eh, repinta la pantalla YA!"
        this.cdr.detectChanges();
      },
      error(err) {
        console.error('❌ ERROR LLAMANDO AL BACKEND DEL CALENDARIO:', err);
      },
    });
  }
}
