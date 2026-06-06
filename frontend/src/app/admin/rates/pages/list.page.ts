import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-admin-rates-list-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class RatesListPage {
	rates = [
		{ id: 1, pair: 'EUR/XOF', rate: 655.957 },
		{ id: 2, pair: 'EUR/USD', rate: 1.08 }
	];
}
