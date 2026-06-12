import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ClientsService } from '../../services/clients.service';

@Component({
  selector: 'app-transfer-details-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transfer-details.page.html',
  styleUrl: './transfer-details.page.css'
})
export class TransferDetailsPage implements OnInit {

  transfer: any;

  constructor(
    private route: ActivatedRoute,
    private clientService: ClientsService
  ) {}

  ngOnInit(): void {

    const id = this.route.snapshot.paramMap.get('id');

    // ⚠️ backend manquant normalement
    this.clientService.getHistory(Number(id)).subscribe({
      next: (data: any) => this.transfer = data,
      error: (err: any) => console.error(err)
    });
  }
}
