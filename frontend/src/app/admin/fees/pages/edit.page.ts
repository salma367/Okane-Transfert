// frontend/src/app/admin/fees/pages/edit.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FeesFormComponent } from '../components/form.component';
import { FeesService, PricingGrid } from '../services/fees.service';
import { CorridorsService } from '../../corridors/services/corridors.service';

@Component({
  selector: 'app-admin-fees-edit-page',
  standalone: true,
  imports: [CommonModule, FeesFormComponent],
  templateUrl: './edit.page.html',
  styles: [`
    .toggle-row { display: flex; align-items: center; gap: 12px; margin-top: 20px; padding-top: 16px; border-top: 1px solid #e2e8f0; }
    .toggle-label { font-weight: 700; color: #334155; }
    .toggle-btn { padding: 8px 20px; border: none; border-radius: 20px; font-weight: 700; cursor: pointer; background: #dc2626; color: #fff; transition: background .2s; }
    .toggle-btn.active { background: #16a34a; }
    .toggle-btn:disabled { opacity: 0.45; cursor: not-allowed; }
    .corridor-warning { font-size: 13px; color: #b45309; background: #fef3c7; padding: 4px 10px; border-radius: 8px; }
  `]
})
export class FeesEditPage implements OnInit {
  fee: PricingGrid | null = null;
  corridorActive = true;
  loading = true;
  successMessage: string | null = null;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private feesService: FeesService,
    private corridorsService: CorridorsService
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.feesService.getById(+id).subscribe({
        next: (data) => {
          this.fee = data;
          this.corridorsService.getById(data.corridorId).subscribe(c => {
            this.corridorActive = c.active;
          });
          this.loading = false;
        },
        error: () => {
          this.error = 'Erreur lors du chargement de la grille tarifaire';
          this.loading = false;
          setTimeout(() => this.router.navigate(['/admin/fees']), 2000);
        }
      });
    }
  }

  onSubmit(data: any) {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.error = null;
      this.successMessage = null;
      this.feesService.update(+id, data).subscribe({
        next: () => {
          this.successMessage = 'Grille tarifaire mise à jour avec succès';
          setTimeout(() => this.router.navigate(['/admin/fees']), 1500);
        },
        error: (err) => {
          this.error = err.error?.message || 'Erreur lors de la mise à jour de la grille tarifaire';
          console.error(err);
        }
      });
    }
  }

  toggleStatus() {
    if (!this.fee || !this.corridorActive) return;
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.feesService.toggleStatus(+id, !this.fee.active).subscribe({
        next: (updated) => {
          this.fee = updated;
          this.successMessage = `Fee ${updated.active ? 'activated' : 'deactivated'} successfully`;
          setTimeout(() => this.successMessage = null, 2000);
        },
        error: (err) => this.error = err.error?.message || 'Toggle failed'
      });
    }
  }
}
