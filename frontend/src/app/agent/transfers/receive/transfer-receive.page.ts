import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TransferService } from '../services/transfer';

@Component({
  selector: 'app-transfer-receive-page',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './transfer-receive.page.html',
  styleUrl: './transfer-receive.page.css'
})
export class TransferReceivePage {

  payoutCode = '';

  constructor(private transferService: TransferService) {}

  payTransfer() {
    this.transferService.payTransfer(this.payoutCode).subscribe({
      next: (res) => {
        alert('Paid: ' + res.payoutCode);
      }
    });
  }
}