import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize, timeout } from 'rxjs';

import { AgencyRequest, AgencyService } from '../../services/agencies.service';

@Component({
  selector: 'app-agency-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './agency-form.component.html',
  styleUrls: ['./agency-form.component.css'],
})
export class AgencyFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private agencyService = inject(AgencyService);
  private cdr = inject(ChangeDetectorRef);

  agencyId: number | null = null;
  isSubmitting = false;
  isLoading = false;
  errorMessage = '';

  form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    address: ['', [Validators.required, Validators.maxLength(180)]],
    active: [true],
    dailyLimit: [0, [Validators.required, Validators.min(0)]],
    countryIds: [''],
    agentCodes: [''],
  });

  get isEditMode(): boolean {
    return this.agencyId !== null;
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!Number.isNaN(id) && id > 0) {
      this.agencyId = id;
      this.loadAgency(id);
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const formValue = this.form.getRawValue();
    const payload: AgencyRequest = {
      name: formValue.name,
      address: formValue.address,
      active: formValue.active,
      dailyLimit: formValue.dailyLimit,
      countryIds: this.parseNumberList(formValue.countryIds),
      agentCodes: this.parseStringList(formValue.agentCodes),
    };

    const request$ = this.isEditMode && this.agencyId
      ? this.agencyService.update(this.agencyId, payload)
      : this.agencyService.create(payload);

    this.isSubmitting = true;
    this.errorMessage = '';

    request$.subscribe({
      next: (agency) => this.router.navigate(['/admin/agencies', agency.id]),
      error: () => {
        this.errorMessage = 'Impossible d enregistrer l agence.';
        this.isSubmitting = false;
        this.cdr.markForCheck();
      },
    });
  }

  private loadAgency(id: number): void {
    this.isLoading = true;

    this.agencyService.getById(id).pipe(
      timeout(10000),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (agency) => {
        this.form.patchValue({
          name: agency.name,
          address: agency.address,
          active: agency.active,
          dailyLimit: agency.dailyLimit,
          countryIds: agency.countryIds?.join(', ') || '',
          agentCodes: agency.agentCodes?.join(', ') || '',
        });
        this.cdr.markForCheck();
      },
      error: (error) => {
        this.errorMessage = this.getLoadErrorMessage(error);
        this.cdr.markForCheck();
      },
    });
  }

  private parseNumberList(value: string): number[] {
    return value
      .split(',')
      .map((item) => Number(item.trim()))
      .filter((item) => Number.isFinite(item) && item > 0);
  }

  private parseStringList(value: string): string[] {
    return value
      .split(',')
      .map((item) => item.trim())
      .filter(Boolean);
  }

  private getLoadErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 401) {
        return 'Session expiree ou non autorisee. Reconnectez-vous en admin.';
      }

      if (error.status === 403) {
        return 'Vous n avez pas les droits pour modifier cette agence.';
      }

      if (error.status === 404) {
        return 'Agence introuvable.';
      }
    }

    return 'Impossible de charger cette agence. Verifiez que le backend repond.';
  }
}
