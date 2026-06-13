import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BehaviorSubject, catchError, finalize, of, switchMap } from 'rxjs';

import { AuthService } from '../../core/auth/services/auth';
import { CashMovement, CashRegister, CashRegisterService } from '../../core/services/cash-register.service';

@Component({
  selector: 'app-cash-management-component',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './cash-management.component.html',
  styleUrl: './cash-management.component.css',
})
export class CashManagementComponent implements OnInit {
  private cashRegisterService = inject(CashRegisterService);
  private authService = inject(AuthService);
  private fb = inject(FormBuilder);
  private refresh$ = new BehaviorSubject<void>(undefined);

  cashRegister: CashRegister | null = null;
  movements: CashMovement[] = [];
  isLoading = false;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  openForm = this.fb.nonNullable.group({
    openingBalance: [0, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.refresh$
      .pipe(switchMap(() => this.loadCashRegister()))
      .subscribe();
  }

  openCashRegister(): void {
    const agentId = this.agentId;

    if (!agentId || this.openForm.invalid) {
      this.openForm.markAllAsTouched();
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.isSubmitting = true;

    this.cashRegisterService.open({
      agentId,
      openingBalance: this.openForm.controls.openingBalance.value,
    }).pipe(finalize(() => this.isSubmitting = false))
      .subscribe({
        next: () => {
          this.successMessage = 'Cash register opened successfully.';
          this.refresh();
        },
        error: (error) => this.errorMessage = this.readError(error, 'Unable to open cash register.'),
      });
  }

  refresh(): void {
    this.refresh$.next();
  }

  get agentId(): number {
    return this.authService.currentUserValue?.id || 0;
  }

  private loadCashRegister() {
    const agentId = this.agentId;
    this.errorMessage = '';
    this.isLoading = true;

    if (!agentId) {
      this.isLoading = false;
      this.errorMessage = 'Unable to identify the connected agent.';
      return of([]);
    }

    return this.cashRegisterService.getCurrentForAgent(agentId).pipe(
      switchMap((cashRegister) => {
        this.cashRegister = cashRegister;

        if (!cashRegister?.id) {
          this.movements = [];
          return of([]);
        }

        return this.cashRegisterService.getMovements(cashRegister.id);
      }),
      catchError((error) => {
        if (error?.status === 404) {
          this.cashRegister = null;
          this.movements = [];
          return of([]);
        }

        this.errorMessage = this.readError(error, 'Unable to load cash register.');
        return of([]);
      }),
      finalize(() => this.isLoading = false),
      switchMap((movements) => {
        this.movements = movements;
        return of(movements);
      })
    );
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
