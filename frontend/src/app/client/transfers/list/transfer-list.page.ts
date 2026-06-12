import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ClientsService } from '../../services/clients.service';

@Component({
  selector: 'app-transfer-list-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transfer-list.page.html',
  styleUrl: './transfer-list.page.css'
})
export class TransferListPage implements OnInit {

  sentTransfers: any[] = [];
  receivedTransfers: any[] = [];

  constructor(private clientService: ClientsService) {}

  ngOnInit(): void {
    this.loadSent();
    this.loadReceived();
  }

  loadSent() {
    this.clientService.getSentTransfers().subscribe({
      next: (data: any[]) => this.sentTransfers = data,
      error: (err) => console.error(err)
    });
  }

  loadReceived() {
    this.clientService.getReceivedTransfers().subscribe({
      next: (data: any[]) => this.receivedTransfers = data,
      error: (err) => console.error(err)
    });
  }
}