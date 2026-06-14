// frontend/src/app/admin/corridors/pages/edit.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CorridorsFormComponent } from '../components/form.component';
import { CorridorsService, Corridor } from '../services/corridors.service';

@Component({
  selector: 'app-admin-corridors-edit-page',
  standalone: true,
  imports: [CommonModule, CorridorsFormComponent],
  templateUrl: './edit.page.html'
})
export class CorridorsEditPage implements OnInit {
  corridor: Corridor | null = null;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private corridorsService: CorridorsService
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.corridorsService.getById(+id).subscribe({
        next: (data) => {
          this.corridor = data;
          this.loading = false;
        },
        error: () => {
          alert('Erreur lors du chargement');
          this.router.navigate(['/admin/corridors']);
        }
      });
    }
  }

  onSubmit(data: any) {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      // Corridor n'a pas d'update dans le backend, on crée seulement
      this.router.navigate(['/admin/corridors']);
    }
  }


}