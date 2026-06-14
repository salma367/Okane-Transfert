// frontend/src/app/admin/fees/pages/list.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FeesService, PricingGrid } from '../services/fees.service';

@Component({
  selector: 'app-admin-fees-list-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './list.page.html',
  styleUrls: ['./list.page.css']
})
export class FeesListPage implements OnInit {
  fees: PricingGrid[] = [];
  loading = true;
  error: string | null = null;

  constructor(private feesService: FeesService) {}

  ngOnInit() {
    this.loadFees();
  }

  loadFees() {
    this.loading = true;
    this.feesService.getAll().subscribe({
      next: (data) => {
        this.fees = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement des frais';
        this.loading = false;
        console.error(err);
      }
    });
  }

  delete(id: number | undefined) {
    if (!id) return;
    if (confirm('Êtes-vous sûr de vouloir supprimer cette grille tarifaire ?')) {
      this.feesService.delete(id).subscribe({
        next: () => {
          this.fees = this.fees.filter(f => f.id !== id);
        },
        error: (err) => {
          alert('Erreur lors de la suppression');
          console.error(err);
        }
      });
    }
  }
}