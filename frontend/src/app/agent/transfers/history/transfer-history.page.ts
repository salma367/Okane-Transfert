import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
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

  constructor(private transferService: TransferService) {}

  ngOnInit() {
    const agentId = 1;

    this.transferService.getByAgent(agentId).subscribe({
      next: (data) => this.transfers = data
    });
  }
}