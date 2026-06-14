// frontend/src/app/admin/fees/pages/create.page.ts
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FeesFormComponent } from '../components/form.component';
import { FeesService } from '../services/fees.service';

@Component({
  selector: 'app-admin-fees-create-page',
  standalone: true,
  imports: [CommonModule, FeesFormComponent],
  templateUrl: './create.page.html'
})
export class FeesCreatePage {
  constructor(
    private feesService: FeesService,
    private router: Router
  ) {}

  onSubmit(data: any) {
    this.feesService.create(data).subscribe({
      next: () => {
        alert('Grille tarifaire créée avec succès');
        this.router.navigate(['/admin/fees']);
      },
      error: (err) => {
        alert('Erreur lors de la création');
        console.error(err);
      }
    });
  }
}