// frontend/src/app/admin/corridors/components/table.component.ts
import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Corridor } from '../services/corridors.service';

@Component({
  selector: 'app-corridors-table',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <table>
      <thead>
        <tr>
          <th>Source</th>
          <th>Destination</th>
          <th>Statut</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr *ngFor="let corridor of corridors">
          <td>{{ corridor.sourceCountryName }}</td>
          <td>{{ corridor.destinationCountryName }}</td>
          <td>{{ corridor.active ? 'Actif' : 'Inactif' }}</td>
          <td>
            <a [routerLink]="['/admin/corridors', corridor.id, 'edit']" class="btn-edit">Éditer</a>
            <button (click)="onDelete.emit(corridor.id)" class="btn-delete">Supprimer</button>
          </td>
        </tr>
      </tbody>
    </table>
  `,
  styles: [`
    table { width: 100%; border-collapse: collapse; }
    th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
    th { background: #f5f5f5; }
    .btn-edit { color: #007bff; text-decoration: none; }
    .btn-delete { background: #dc3545; color: white; border: none; padding: 5px 10px; cursor: pointer; }
  `]
})
export class CorridorsTableComponent {
  @Input() corridors: Corridor[] = [];
  @Output() onDelete = new EventEmitter<number | undefined>();
}
