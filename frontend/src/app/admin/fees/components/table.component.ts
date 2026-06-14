// frontend/src/app/admin/fees/components/table.component.ts
import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PricingGrid } from '../services/fees.service';

@Component({
  selector: 'app-fees-table',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <table>
      <thead>
        <tr>
          <th>Corridor</th>
          <th>Montant min - max</th>
          <th>Frais fixes</th>
          <th>Frais %</th>
          <th>Commission</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr *ngFor="let fee of fees">
          <td>{{ fee.sourceCountry }} → {{ fee.destinationCountry }}</td>
          <td>{{ fee.amountMin }} - {{ fee.amountMax }}</td>
          <td>{{ fee.fixedCost }}</td>
          <td>{{ fee.percentageFee }}%</td>
          <td>{{ fee.agencyShare }}</td>
          <td>
            <a [routerLink]="['/admin/fees', fee.id, 'edit']" class="btn-edit">Éditer</a>
            <button (click)="onDelete.emit(fee.id)" class="btn-delete">Supprimer</button>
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
export class FeesTableComponent {
  @Input() fees: PricingGrid[] = [];
  @Output() onDelete = new EventEmitter<number | undefined>();
}