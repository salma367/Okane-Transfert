import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TransferService } from '../../../services/transfer.service';

@Component({
  selector: 'app-transfer-create-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transfer-create.html',
  styleUrl: './transfer-create.css'
})
export class TransferCreatePage {

  transfer = {
    receiverId: null,
    amount: 0,
    currency: 'EUR',
    sendingCurrencyId: 1,
    receivingCurrencyId: 1,
    payoutMethod: 'CASH'
  };

  loading = false;

  constructor(private transferService: TransferService) {}

  createTransfer() {

    this.loading = true;

    this.transferService.createTransfer(this.transfer).subscribe({
      next: (res: any) => {

        this.loading = false;

        alert('Transfer créé ✔ Code: ' + res.payoutCode);

        console.log(res);
      },

      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }
}