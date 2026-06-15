// frontend/src/app/admin/rates/pages/edit.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { RatesFormComponent } from '../components/form.component';
import { RatesService, Currency } from '../services/rates.service';

@Component({
  selector: 'app-admin-rates-edit-page',
  standalone: true,
  imports: [CommonModule, RatesFormComponent],
  template: `
    <section class="panel">
      <div class="row">
        <h2>Modifier un taux de change</h2>
      </div>
      <ng-container *ngIf="rate">
        <app-rates-form [rate]="rate" (submit)="onSubmit($event)"></app-rates-form>
      </ng-container>
    </section>
  `
})
export class RatesEditPage implements OnInit {
  rate: Currency | null = null;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private ratesService: RatesService
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.ratesService.getById(+id).subscribe({
        next: (data) => {
          this.rate = data;
          this.loading = false;
        },
        error: () => {
          alert('Erreur lors du chargement');
          this.router.navigate(['/admin/rates']);
        }
      });
    }
  }

  onSubmit(data: any) {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.ratesService.update(+id, data).subscribe({
        next: () => {
          alert('Taux de change mis à jour avec succès');
          this.router.navigate(['/admin/rates']);
        },
        error: (err) => {
          alert('Erreur lors de la mise à jour');
          console.error(err);
        }
      });
    }
  }
}
