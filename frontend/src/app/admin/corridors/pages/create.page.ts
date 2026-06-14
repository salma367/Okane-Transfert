// frontend/src/app/admin/corridors/pages/create.page.ts
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { CorridorsFormComponent } from '../components/form.component';
import { CorridorsService } from '../services/corridors.service';

@Component({
  selector: 'app-admin-corridors-create-page',
  standalone: true,
  imports: [CommonModule, CorridorsFormComponent],
  templateUrl: './create.page.html'
})
export class CorridorsCreatePage {
  constructor(
    private corridorsService: CorridorsService,
    private router: Router
  ) {}

  onSubmit(data: any) {
    this.corridorsService.create(data).subscribe({
      next: () => {
        alert('Corridor créé avec succès');
        this.router.navigate(['/admin/corridors']);
      },
      error: (err) => {
        alert('Erreur lors de la création');
        console.error(err);
      }
    });
  }
}