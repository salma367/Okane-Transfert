import { ChangeDetectorRef, Component, NgZone, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { TransferService } from '../services/transfer';
import { TransferResponse } from '../models/transfer-response';

@Component({
  selector: 'app-transfer-list-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transfer-list.page.html',
  styleUrl: './transfer-list.page.css'
})
export class TransferListPage implements OnInit {

  transfers: TransferResponse[] = [];
  searchTerm = '';
  loading = false;

  constructor(
    private transferService: TransferService,
    private router: Router,
    private ngZone: NgZone,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load() {
    this.loading = true;

    this.transferService.getMyTransfers().subscribe({
      next: (data) => {
        this.ngZone.run(() => {
          this.transfers = this.sortByNewest(data);
          this.loading = false;
          this.cdr.detectChanges();
        });
      },
      error: () => {
        this.ngZone.run(() => {
          this.loading = false;
          this.cdr.detectChanges();
        });
      }
    });
  }

  trackByIndex(index: number): number {
    return index;
  }

  get filteredTransfers(): TransferResponse[] {
    const term = this.searchTerm.trim().toLowerCase();

    if (!term) {
      return this.transfers;
    }

    return this.transfers.filter((transfer) =>
      transfer.payoutCode?.toLowerCase().includes(term)
    );
  }

  formatTransferDate(value: string | number[] | null | undefined): string {
    const date = this.toDate(value);

    if (!date) {
      return '-';
    }

    return new Intl.DateTimeFormat('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }

  private sortByNewest(transfers: TransferResponse[]): TransferResponse[] {
    return [...transfers].sort((a, b) => {
      return this.getDateTime(b.createdAt) - this.getDateTime(a.createdAt);
    });
  }

  private getDateTime(value: string | number[] | null | undefined): number {
    return this.toDate(value)?.getTime() ?? 0;
  }

  private toDate(value: string | number[] | null | undefined): Date | null {
    if (!value) {
      return null;
    }

    if (Array.isArray(value)) {
      const [year, month = 1, day = 1, hour = 0, minute = 0, second = 0] = value;
      return new Date(year, month - 1, day, hour, minute, second);
    }

    const normalized = value.includes('T') ? value : value.replace(' ', 'T');
    const date = new Date(normalized);

    return Number.isNaN(date.getTime()) ? null : date;
  }

  goDetails(code: string) {
    this.router.navigate(['/client/transfers/details', code]);
  }
}
