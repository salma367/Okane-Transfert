// frontend/src/app/admin/rates/pages/list.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RatesService, Currency } from '../services/rates.service';

@Component({
  selector: 'app-admin-rates-list-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './list.page.html'
})
export class RatesListPage implements OnInit {
  rates: Currency[] = [];
  loading = true;
  error: string | null = null;

  constructor(private ratesService: RatesService) {}

  ngOnInit() {
    this.loadRates();
  }

  loadRates() {
    this.loading = true;
    this.ratesService.getAll().subscribe({
      next: (data) => {
        this.rates = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement des taux de change';
        this.loading = false;
        console.error(err);
      }
    });
  }

  delete(id: number | undefined) {
    if (!id) return;
    if (confirm('Êtes-vous sûr de vouloir supprimer ce taux de change ?')) {
      this.ratesService.delete(id).subscribe({
        next: () => {
          this.rates = this.rates.filter(r => r.id !== id);
        },
        error: (err) => {
          alert('Erreur lors de la suppression');
          console.error(err);
        }
      });
    }
  }
}