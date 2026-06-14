// frontend/src/app/admin/currencies/pages/devises/devises.page.ts
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin-devises-page',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="panel">
      <div class="row">
        <h2>Devises</h2>
      </div>

      <table class="data-table">
        <thead>
          <tr>
            <th>Devise source</th>
            <th>Devise destination</th>
            <th>Taux de change</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let rate of exchangeRates">
            <td>{{ rate.from }}</td>
            <td>{{ rate.to }}</td>
            <td>{{ rate.rate }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  `,
  styles: [`
    table { width: 100%; border-collapse: collapse; }
    th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
    th { background: #f5f5f5; }
  `]
})
export class DevisesPage {
  exchangeRates = [
    { from: 'EUR', to: 'MAD', rate: '10.85' },
    { from: 'EUR', to: 'USD', rate: '1.08' },
    { from: 'USD', to: 'MAD', rate: '10.04' },
    { from: 'EUR', to: 'GBP', rate: '0.86' },
    { from: 'USD', to: 'EUR', rate: '0.93' },
  ];
}