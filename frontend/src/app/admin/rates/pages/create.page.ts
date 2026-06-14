// frontend/src/app/admin/rates/pages/create.page.ts
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { RatesFormComponent } from '../components/form.component';
import { RatesService } from '../services/rates.service';

@Component({
  selector: 'app-admin-rates-create-page',
  standalone: true,
  imports: [CommonModule, RatesFormComponent],
  templateUrl: './create.page.html'
})
export class RatesCreatePage {
  constructor(
    private ratesService: RatesService,
    private router: Router
  ) {}

  onSubmit(data: any) {
    this.ratesService.create(data).subscribe({
      next: () => {
        alert('Taux de change créé avec succès');
        this.router.navigate(['/admin/rates']);
      },
      error: (err) => {
        alert('Erreur lors de la création');
        console.error(err);
      }
    });
  }
}