import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { TransferService } from '../services/transfer';
import { CurrencyService } from '../../../shared/services/currency.service';
import { Corridor, CorridorsService } from '../../../admin/corridors/services/corridors.service';

import { TransferRequest } from '../models/transfer-request';
import { Currency } from '../../../shared/models/currency';

@Component({
  selector: 'app-transfer-create-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transfer-create.page.html',
  styleUrl: './transfer-create.page.css'
})
export class TransferCreatePage implements OnInit {

  currencies: Currency[] = [];
  corridors: Corridor[] = [];

  loading = false;

  successMessage = '';
  errorMessage = '';

  form: TransferRequest = this.getEmptyForm();

  constructor(
    private transferService: TransferService,
    private currencyService: CurrencyService,
    private corridorsService: CorridorsService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadCurrencies();
    this.loadCorridors();
  }

  loadCurrencies() {
    this.currencyService.getAllCurrencies().subscribe({
      next: (data) => this.currencies = data,
      error: (err) => console.error('Currencies load error', err)
    });
  }

  loadCorridors() {
    this.corridorsService.getAll().subscribe({
      next: (data: Corridor[]) => this.corridors = data.filter((c: Corridor) => c.active),
      error: (err: any) => console.error('Corridors load error', err)
    });
  }

  submit() {
    this.successMessage = '';
    this.errorMessage = '';

    const senderCin = this.form.senderCin.trim();
    const beneficiaryCin = this.form.beneficiaryCin.trim();

    if (!senderCin || !beneficiaryCin) {
      this.errorMessage = 'Sender CIN and beneficiary CIN are required';
      return;
    }

    if (senderCin.toLowerCase() === beneficiaryCin.toLowerCase()) {
      this.errorMessage = 'Sender and beneficiary cannot be the same';
      return;
    }

    if (!this.form.sentAmount || this.form.sentAmount <= 0) {
      this.errorMessage = 'Amount must be greater than 0';
      return;
    }

    if (!this.form.sendingCurrencyId || !this.form.receivedCurrencyId || !this.form.corridorId) {
      this.errorMessage = 'Currency and corridor fields are required';
      return;
    }

    this.loading = true;

    this.transferService.createTransfer({
      ...this.form,
      senderCin,
      beneficiaryCin
    }).subscribe({
      next: (res) => {
        this.successMessage = `Transfer created successfully. Payout Code: ${res.payoutCode}`;
        this.loading = false;
        this.router.navigate(['/agent/transfers/receipt', res.payoutCode], {
          queryParams: { created: 'true' }
        });
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Unexpected error occurred';
        console.error(err);
      }
    });
  }

  private getEmptyForm(): TransferRequest {
    return {
      senderCin: '',
      beneficiaryCin: '',
      sentAmount: null as unknown as number,
      sendingCurrencyId: null as unknown as number,
      receivedCurrencyId: null as unknown as number,
      corridorId: null as unknown as number,
      payoutMethod: 'CASH'
    };
  }
}
