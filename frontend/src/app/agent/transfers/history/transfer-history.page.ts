import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

import { TransferService } from '../services/transfer';
import { TransferResponse } from '../models/transfer-response';

@Component({
  selector: 'app-transfer-history-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transfer-history.page.html',
  styleUrl: './transfer-history.page.css'
})
export class TransferHistoryPage implements OnInit {

  transfers: TransferResponse[] = [];

  loading = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private transferService: TransferService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadTransfers();
  }

  loadTransfers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.transferService.getAgentTransfers().subscribe({
      next: (data) => {
        this.transfers = data;
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = err.error?.message || 'Unable to load transfers';
        this.loading = false;
      }
    });
  }

  cancelTransfer(id: number): void {
    if (!confirm('Cancel this transfer ?')) return;

    this.transferService.cancelTransfer(id).subscribe({
      next: () => {
        this.successMessage = 'Transfer canceled successfully';
        this.loadTransfers();

        setTimeout(() => {
          this.successMessage = '';
        }, 2500);
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = err.error?.message || 'Unable to cancel transfer';

        setTimeout(() => {
          this.errorMessage = '';
        }, 2500);
      }
    });
  }

  goToPayPage(payoutCode: string): void {
    this.router.navigate(['/agent/transfers/receive'], {
      queryParams: { code: payoutCode }
    });
  }
}