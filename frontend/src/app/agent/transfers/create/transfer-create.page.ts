import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { TransferService } from '../services/transfer';
import { ClientService } from '../../../shared/services/client.service';
import { CurrencyService } from '../../../shared/services/currency.service';

import { TransferRequest } from '../models/transfer-request';
import { Currency } from '../../../shared/models/currency';

@Component({
  selector: 'app-transfer-create-page',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './transfer-create.page.html',
  styleUrl: './transfer-create.page.css'
})
export class TransferCreatePage implements OnInit {

  clients: any[] = [];
  currencies: Currency[] = [];

  loading = false;

  successMessage = '';
  errorMessage = '';

  form: TransferRequest = this.getEmptyForm();

  constructor(
    private transferService: TransferService,
    private clientService: ClientService,
    private currencyService: CurrencyService
  ) {}

  ngOnInit() {
    this.loadClients();
    this.loadCurrencies();
  }

  loadClients() {
    this.clientService.getAllClients().subscribe({
      next: (data) => this.clients = data,
      error: (err) => console.error('Clients load error', err)
    });
  }

  loadCurrencies() {
    this.currencyService.getAllCurrencies().subscribe({
      next: (data) => this.currencies = data,
      error: (err) => console.error('Currencies load error', err)
    });
  }

  submit() {

    this.successMessage = '';
    this.errorMessage = '';

    // FRONT VALIDATION
    if (this.form.senderId === this.form.beneficiaryId) {
      this.errorMessage = "Sender and beneficiary cannot be the same";
      return;
    }

    if (this.form.sentAmount <= 0) {
      this.errorMessage = "Amount must be greater than 0";
      return;
    }

    this.loading = true;

    this.transferService.createTransfer(this.form).subscribe({
      next: (res) => {

        this.successMessage = `Transfer created successfully. Code: ${res.payoutCode}`;

        // RESET PROPRE
        this.form = this.getEmptyForm();

        this.loading = false;
      },

      error: (err) => {

        this.loading = false;

        if (err.status === 401) {
          this.errorMessage = "Unauthorized - login required";
        }
        else if (err.status === 400) {
          this.errorMessage = err.error?.message || "Bad request";
        }
        else if (err.error?.message) {
          this.errorMessage = err.error.message;
        }
        else {
          this.errorMessage = "Unexpected error occurred";
        }

        console.error(err);
      }
    });
  }

  private getEmptyForm(): TransferRequest {
    return {
      senderId: 0,
      beneficiaryId: 0,
      sentAmount: 0,
      sendingCurrencyId: 0,
      receivedCurrencyId: 0,
      pricingGridId: 1,
      payoutMethod: 'CASH'
    };
  }
}