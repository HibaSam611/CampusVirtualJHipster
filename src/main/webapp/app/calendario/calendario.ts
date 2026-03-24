import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FullCalendarModule } from '@fullcalendar/angular';
import { CalendarOptions } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import esLocale from '@fullcalendar/core/locales/es';
import { TareaService } from 'app/entities/tarea/service/tarea.service';

@Component({
  selector: 'jhi-calendario',
  templateUrl: './calendario.html',
  styleUrl: './calendario.scss',
  imports: [CommonModule, FullCalendarModule],
})
export default class Calendario implements OnInit {
  private readonly tareaService = inject(TareaService);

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
    this.tareaService.query({ size: 100 }).subscribe(res => {
      const eventos = (res.body ?? [])
        .filter(t => t.fechaLimite)
        .map(t => ({
          title: t.titulo ?? 'Tarea',
          date: t.fechaLimite!.format('YYYY-MM-DD'),
          backgroundColor: '#1a73e8',
          borderColor: '#0d47a1',
          textColor: '#fff',
        }));
      this.calendarOptions = { ...this.calendarOptions, events: eventos };
    });
  }
}
