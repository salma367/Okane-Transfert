import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TransferService } from '../services/transfer';
import { TransferResponse } from '../models/transfer-response';

@Component({
  selector: 'app-transfer-list-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transfer-list.page.html',
  styleUrl: './transfer-list.page.css'
})
export class TransferListPage implements OnInit {

  transfers: TransferResponse[] = [];
  loading = false;

  constructor(
    private transferService: TransferService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load() {
    this.loading = true;

    this.transferService.getMyTransfers().subscribe({
      next: (data) => {
        this.transfers = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  goDetails(code: string) {
    this.router.navigate(['/client/transfers/details', code]);
  }
}