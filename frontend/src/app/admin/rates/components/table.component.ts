// frontend/src/app/admin/rates/components/table.component.ts
import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Currency } from '../services/rates.service';

@Component({
  selector: 'app-rates-table',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <table>
      <thead>
        <tr>
          <th>Code</th>
          <th>Nom</th>
          <th>Taux de change</th>
          <th>Statut</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr *ngFor="let rate of rates">
          <td>{{ rate.code }}</td>
          <td>{{ rate.name }}</td>
          <td>{{ rate.exchangeRate }}</td>
          <td>{{ rate.active ? 'Actif' : 'Inactif' }}</td>
          <td>
            <a [routerLink]="['/admin/rates', rate.id, 'edit']" class="btn-edit">Éditer</a>
            <button (click)="onDelete.emit(rate.id)" class="btn-delete">Supprimer</button>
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
export class RatesTableComponent {
  @Input() rates: Currency[] = [];
  @Output() onDelete = new EventEmitter<number | undefined>();
}
