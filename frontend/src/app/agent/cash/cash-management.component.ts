import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-cash-management-component',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './cash-management.component.html',
	styleUrl: './cash-management.component.css'
})
export class CashManagementComponent {}
