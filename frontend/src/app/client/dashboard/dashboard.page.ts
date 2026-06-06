import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';

@Component({
	selector: 'app-client-dashboard-page',
	standalone: true,
	imports: [CommonModule],
	templateUrl: './dashboard.page.html',
	styleUrl: './dashboard.page.css'
})
export class ClientDashboardPage {}
