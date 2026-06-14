// frontend/src/app/admin/currencies/components/table.component.ts
import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Currency } from '../services/currencies.service';

@Component({
  selector: 'app-currencies-table',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <table>
      <thead>
        <tr>
          <th>Code</th>
          <th>Nom</th>
          <th>Taux</th>
          <th>Statut</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr *ngFor="let currency of currencies">
          <td>{{ currency.code }}</td>
          <td>{{ currency.name }}</td>
          <td>{{ currency.exchangeRate }}</td>
          <td>{{ currency.active ? 'Actif' : 'Inactif' }}</td>
          <td>
            <a [routerLink]="['/admin/currencies', currency.id, 'edit']" class="btn-edit">Éditer</a>
            <button (click)="onDelete.emit(currency.id)" class="btn-delete">Supprimer</button>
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
export class CurrenciesTableComponent {
  @Input() currencies: Currency[] = [];
  @Output() onDelete = new EventEmitter<number | undefined>();
}