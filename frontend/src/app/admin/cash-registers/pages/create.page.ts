import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { timeout } from 'rxjs';

import { Agent, AgentService } from '../../agents/services/agent.service';
import { CashRegisterService } from '../../../core/services/cash-register.service';

@Component({
  selector: 'app-admin-cash-register-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './create.page.html',
  styleUrl: './create.page.css',
})
export class AdminCashRegisterCreatePage implements OnInit {
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private agentService = inject(AgentService);
  private cashRegisterService = inject(CashRegisterService);
  private cdr = inject(ChangeDetectorRef);

  agents: Agent[] = [];
  isLoading = false;
  isSubmitting = false;
  errorMessage = '';

  form = this.fb.nonNullable.group({
    agentCode: ['', Validators.required],
  });

  ngOnInit(): void {
    this.loadAgents();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { agentCode } = this.form.getRawValue();

    this.isSubmitting = true;
    this.errorMessage = '';

    this.cashRegisterService.create({
      date: new Date().toISOString().slice(0, 10),
      openingBalance: 0,
      closingBalance: null,
      closed: false,
      agentCode,
    }).subscribe({
      next: (cashRegister) => this.router.navigate(['/admin/cash-registers', cashRegister.id]),
      error: (error) => {
        this.errorMessage = this.readError(error);
        this.isSubmitting = false;
        this.cdr.markForCheck();
      },
    });
  }

  formatAgent(agent: Agent): string {
    const fullName = [agent.firstName, agent.lastName].filter(Boolean).join(' ').trim();
    const code = agent.agentCode || `Agent ${agent.id}`;
    const agency = agent.agencyName || `Agence #${agent.agencyId}`;
    return `${code}${fullName ? ' - ' + fullName : ''} (${agency})`;
  }

  private loadAgents(): void {
    this.isLoading = true;

    this.agentService.getAll().pipe(
      timeout(10000)
    ).subscribe({
      next: (agents) => {
        this.agents = agents.filter((agent) => agent.status && Boolean(agent.agentCode) && agent.agencyId > 0);
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.agents = [];
        this.isLoading = false;
        this.errorMessage = 'Impossible de charger les agents.';
        this.cdr.markForCheck();
      },
    });
  }

  private readError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const payload = error.error as { message?: string } | string | undefined;
      if (typeof payload === 'string') {
        return payload.includes('<html') ? 'Impossible de creer la caisse.' : payload;
      }
      if (payload?.message) {
        return payload.message;
      }
    }

    return 'Impossible de creer la caisse.';
  }
}
