import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ClientsService } from '../services/clients.service';
import { Router } from '@angular/router';

@Component({
	selector: 'app-client-dashboard-page',
	standalone: true,
	imports: [CommonModule],
	templateUrl: './dashboard.page.html',
	styleUrl: './dashboard.page.css'
})
export class ClientDashboardPage implements OnInit {

	sentTransfers: any[] = [];
	receivedTransfers: any[] = [];

	totalTransfers = 0;
	pending = 0;
	success = 0;
	notifications = 0; // (si API dispo plus tard)

	lastTransfers: any[] = [];

	constructor(private clientService: ClientsService, private router: Router) {}

	ngOnInit(): void {
		this.loadSent();
		this.loadReceived();
	}

	loadSent() {
		this.clientService.getSentTransfers().subscribe({
			next: (data: any[]) => {
				this.sentTransfers = data;
				this.computeStats();
			},
			error: (err) => console.error('Erreur chargement envoyés:', err)
		});
	}

	loadReceived() {
		this.clientService.getReceivedTransfers().subscribe({
			next: (data: any[]) => {
				this.receivedTransfers = data;
				this.computeStats();
			},
			error: (err) => console.error('Erreur chargement reçus:', err)
		});
	}


	computeStats() {

		this.totalTransfers =
			this.sentTransfers.length + this.receivedTransfers.length;

		const all = [
			...this.sentTransfers,
			...this.receivedTransfers
		];

		this.pending = all.filter(t => t.status === 'PENDING').length;
		this.success = all.filter(t => t.status === 'PAID').length;

		// derniers transferts (top 3)
		this.lastTransfers = all
			.sort((a, b) =>
				new Date(b.createdAt).getTime() -
				new Date(a.createdAt).getTime()
			)
			.slice(0, 3);
	}

	goToNewTransfer() {
	this.router.navigate(['/client/transfers/create']);
	}

	goToNotifications() {
	this.router.navigate(['/client/notifications']);
	}

	goToProfile() {
	this.router.navigate(['/client/profile']);
	}
}