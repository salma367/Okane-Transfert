import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { TransferService } from '../services/transfer';
import { TransferResponse } from '../models/transfer-response';

@Component({
  selector: 'app-transfer-details-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transfer-details.page.html',
  styleUrl: './transfer-details.page.css'
})
export class TransferDetailsPage implements OnInit {

  transfer?: TransferResponse;

  constructor(
    private route: ActivatedRoute,
    private transferService: TransferService
  ) {}

  ngOnInit(): void {

    const code = this.route.snapshot.paramMap.get('code');

    if (!code) return;

    this.transferService.getByCode(code).subscribe({
      next: (data) => {
        this.transfer = data;
      }
    });
  }
}