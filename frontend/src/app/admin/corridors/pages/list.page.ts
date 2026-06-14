// frontend/src/app/admin/corridors/pages/list.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CorridorsService, Corridor } from '../services/corridors.service';

@Component({
  selector: 'app-admin-corridors-list-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './list.page.html',
  styleUrls: ['./list.page.css']
})
export class CorridorsListPage implements OnInit {
  corridors: Corridor[] = [];
  loading = true;
  error: string | null = null;

  constructor(private corridorsService: CorridorsService) {}

  ngOnInit() {
    this.loadCorridors();
  }

  loadCorridors() {
    this.loading = true;
    this.corridorsService.getAll().subscribe({
      next: (data) => {
        this.corridors = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement des corridors';
        this.loading = false;
        console.error(err);
      }
    });
  }

  toggleActive(c: Corridor) {
    const newStatus = !c.active;

    const message = newStatus
      ? 'Activer ce corridor ?'
      : 'Désactiver ce corridor ?';

    if (confirm(message)) {
      this.corridorsService.toggleStatus(c.id!, newStatus).subscribe({
        next: (updated) => {
          c.active = updated.active;
        },
        error: (err) => {
          console.error(err);
          alert("Erreur lors de la mise à jour du statut");
        }
      });
    }
  }
}
