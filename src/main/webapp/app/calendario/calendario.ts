import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router'; //IMPORTAMOS EL CHÓFER (ROUTER)
import { FullCalendarModule } from '@fullcalendar/angular';
import { CalendarOptions } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import esLocale from '@fullcalendar/core/locales/es';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
@Component({
  selector: 'jhi-calendario',
  templateUrl: './calendario.html',
  styleUrl: './calendario.scss',
  standalone: true,
  imports: [CommonModule, FullCalendarModule, FontAwesomeModule],
})
export default class Calendario implements OnInit {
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
    //LE DECIMOS QUE AL HACER CLIC, LLAME A NUESTRA FUNCIÓN
    eventClick: this.irADetalleTarea.bind(this),
  };

  private readonly cdr = inject(ChangeDetectorRef);
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly router = inject(Router); //ARRANCAMOS EL ROUTER

  ngOnInit(): void {
    const url = this.applicationConfigService.getEndpointFor('api/tareas/mis-tareas-calendario');

    this.http.get<any[]>(url).subscribe({
      next: tareas => {
        const eventos = tareas
          .filter(t => t.fechaLimite)
          .map(t => ({
            id: t.id, // GUARDAMOS EL ID DE LA TAREA EN EL CALENDARIO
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

  // Funcion para ir a la tarea
  irADetalleTarea(info: any): void {
    if (info.event.id) {
      this.router.navigate(['/tarea', info.event.id, 'view']);
    }
  }
}
