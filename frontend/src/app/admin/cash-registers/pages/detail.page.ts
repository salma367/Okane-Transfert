import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { CashMovement, CashRegister, CashRegisterService } from '../../../core/services/cash-register.service';

@Component({
  selector: 'app-admin-cash-register-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detail.page.html',
  styleUrl: './detail.page.css',
})
export class AdminCashRegisterDetailPage implements OnInit {
  private route = inject(ActivatedRoute);
  private cashRegisterService = inject(CashRegisterService);
  private fb = inject(FormBuilder);

  cashRegister: CashRegister | null = null;
  movements: CashMovement[] = [];
  isLoading = false;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  depositForm = this.fb.nonNullable.group({
    amount: [0, [Validators.required, Validators.min(0.01)]],
    reason: ['', Validators.required],
  });

  withdrawalForm = this.fb.nonNullable.group({
    amount: [0, [Validators.required, Validators.min(0.01)]],
    reason: ['', Validators.required],
  });

  ngOnInit(): void {
    this.loadDetails();
  }

  deposit(): void {
    this.submitOperation('deposit');
  }

  withdraw(): void {
    this.submitOperation('withdraw');
  }

  loadDetails(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.isLoading = true;
    this.errorMessage = '';

    forkJoin({
      cashRegister: this.cashRegisterService.getById(id),
      movements: this.cashRegisterService.getMovements(id),
    }).subscribe({
      next: ({ cashRegister, movements }) => {
        this.cashRegister = cashRegister;
        this.movements = movements;
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = this.readError(error, 'Unable to load cash register details.');
        this.isLoading = false;
      },
    });
  }

  private submitOperation(type: 'deposit' | 'withdraw'): void {
    const form = type === 'deposit' ? this.depositForm : this.withdrawalForm;

    if (!this.cashRegister?.agentId || form.invalid) {
      form.markAllAsTouched();
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.isSubmitting = true;

    const payload = {
      cashRegisterId: this.cashRegister.id,
      agentId: this.cashRegister.agentId,
      amount: form.controls.amount.value,
      reason: form.controls.reason.value,
    };

    const request$ = type === 'deposit'
      ? this.cashRegisterService.deposit(payload)
      : this.cashRegisterService.withdraw(payload);

    request$.subscribe({
      next: () => {
        this.successMessage = type === 'deposit' ? 'Deposit completed.' : 'Withdrawal completed.';
        form.reset({ amount: 0, reason: '' });
        this.isSubmitting = false;
        this.loadDetails();
      },
      error: (error) => {
        this.errorMessage = this.readError(error, type === 'withdraw' ? 'Insufficient cash or withdrawal refused.' : 'Unable to complete deposit.');
        this.isSubmitting = false;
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
