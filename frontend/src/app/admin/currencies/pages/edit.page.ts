// frontend/src/app/admin/currencies/pages/edit.page.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CurrenciesFormComponent } from '../components/form.component';
import { CurrenciesService, Currency } from '../services/currencies.service';

@Component({
  selector: 'app-admin-currencies-edit-page',
  standalone: true,
  imports: [CommonModule, CurrenciesFormComponent],
  templateUrl: './edit.page.html'
})
export class CurrenciesEditPage implements OnInit {
  currency: Currency | null = null;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private currenciesService: CurrenciesService
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.currenciesService.getById(+id).subscribe({
        next: (data) => {
          this.currency = data;
          this.loading = false;
        },
        error: () => {
          alert('Erreur lors du chargement');
          this.router.navigate(['/admin/currencies']);
        }
      });
    }
  }

  onSubmit(data: any) {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.currenciesService.update(+id, data).subscribe({
        next: () => {
          alert('Devise mise à jour avec succès');
          this.router.navigate(['/admin/currencies']);
        },
        error: (err) => {
          alert('Erreur lors de la mise à jour');
          console.error(err);
        }
      });
    }
  }
}
