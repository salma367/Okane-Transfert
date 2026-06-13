import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../core/auth/services/auth';
import { CashRegister, CashRegisterService } from '../../core/services/cash-register.service';

@Component({
  selector: 'app-close-cash-component',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './close-cash.component.html',
  styleUrl: './close-cash.component.css',
})
export class CloseCashComponent implements OnInit {
  private cashRegisterService = inject(CashRegisterService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  cashRegister: CashRegister | null = null;
  isLoading = false;
  isSubmitting = false;
  errorMessage = '';

  closeForm = this.fb.nonNullable.group({
    countedCash: [0, [Validators.required, Validators.min(0)]],
    reason: [''],
  });

  ngOnInit(): void {
    this.loadCurrentCashRegister();
  }

  get discrepancy(): number {
    return this.closeForm.controls.countedCash.value - (this.cashRegister?.currentBalance || 0);
  }

  closeCashRegister(): void {
    if (!this.cashRegister?.id || this.closeForm.invalid) {
      this.closeForm.markAllAsTouched();
      return;
    }

    this.errorMessage = '';
    this.isSubmitting = true;

    this.cashRegisterService.close({
      cashRegisterId: this.cashRegister.id,
      countedCash: this.closeForm.controls.countedCash.value,
      reason: this.closeForm.controls.reason.value || undefined,
    }).subscribe({
      next: () => this.router.navigateByUrl('/agent/cash'),
      error: (error) => {
        this.errorMessage = this.readError(error, 'Unable to close cash register.');
        this.isSubmitting = false;
      },
    });
  }

  private loadCurrentCashRegister(): void {
    const agentId = this.authService.currentUserValue?.id;

    if (!agentId) {
      this.errorMessage = 'Unable to identify the connected agent.';
      return;
    }

    this.isLoading = true;
    this.cashRegisterService.getCurrentForAgent(agentId).subscribe({
      next: (cashRegister) => {
        this.cashRegister = cashRegister;
        this.closeForm.controls.countedCash.setValue(cashRegister?.currentBalance || 0);
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = this.readError(error, 'No open cash register found.');
        this.isLoading = false;
      },
    });
  }

  private readError(error: unknown, fallback: string): string {
    if (typeof error === 'object' && error && 'error' in error) {
      const payload = (error as { error?: { message?: string } | string }).error;
      if (typeof payload === 'string') return payload;
      if (payload?.message) return payload.message;
    }

    return fallback;
  }
}
