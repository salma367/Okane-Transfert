import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TransferService } from '../../../agent/transfers/services/transfer';
import { TransferResponse } from '../../../agent/transfers/models/transfer-response';

@Component({
  selector: 'app-transfer-list-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transfer-list.page.html',
  styleUrl: './transfer-list.page.css'
})
export class TransferListPage implements OnInit {

  transfers: TransferResponse[] = [];

  constructor(private transferService: TransferService) {}

  ngOnInit(): void {
    this.loadTransfers();
  }

  loadTransfers() {
    this.transferService.getAll().subscribe({
      next: (data) => this.transfers = data,
      error: (err) => console.error(err)
    });
  }

  pay(code: string) {
    this.transferService.payTransfer(code).subscribe({
      next: () => this.loadTransfers()
    });
  }

  cancel(id: number) {
    this.transferService.cancelTransfer(id).subscribe({
      next: () => this.loadTransfers()
    });
  }
}