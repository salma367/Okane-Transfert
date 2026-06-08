import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { TransferService } from '../services/transfer';
import { ClientService } from '../../../shared/services/client';
import { TransferRequest } from '../models/transfer-request';

@Component({
  selector: 'app-transfer-create-page',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './transfer-create.page.html',
  styleUrl: './transfer-create.page.css'
})
export class TransferCreatePage implements OnInit {

  clients: any[] = [];

  form: TransferRequest = {
    senderId: 0,
    beneficiaryId: 0,
    sentAmount: 0,
    sendingCurrencyId: 1,
    receivedCurrencyId: 2,
    pricingGridId: 1,
    payoutMethod: 'CASH'
  };

  constructor(
    private transferService: TransferService,
    private clientService: ClientService
  ) {}

  ngOnInit() {
    this.clientService.getAllClients().subscribe({
      next: (data) => this.clients = data
    });
  }

  submit() {
    this.transferService.createTransfer(this.form).subscribe({
      next: (res) => {
        alert('Transfer created: ' + res.payoutCode);
      },
      error: () => alert('Error creating transfer')
    });
  }
}