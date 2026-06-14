// frontend/src/app/admin/fees/pages/edit.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FeesFormComponent } from '../components/form.component';
import { FeesService, PricingGrid } from '../services/fees.service';

@Component({
  selector: 'app-admin-fees-edit-page',
  standalone: true,
  imports: [CommonModule, FeesFormComponent],
  templateUrl: './edit.page.html'
})
export class FeesEditPage implements OnInit {
  fee: PricingGrid | null = null;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private feesService: FeesService
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.feesService.getById(+id).subscribe({
        next: (data) => {
          this.fee = data;
          this.loading = false;
        },
        error: () => {
          alert('Erreur lors du chargement');
          this.router.navigate(['/admin/fees']);
        }
      });
    }
  }

  onSubmit(data: any) {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.feesService.update(+id, data).subscribe({
        next: () => {
          alert('Grille tarifaire mise à jour avec succès');
          this.router.navigate(['/admin/fees']);
        },
        error: (err) => {
          alert('Erreur lors de la mise à jour');
          console.error(err);
        }
      });
    }
  }
}