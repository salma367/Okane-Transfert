import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-admin-currencies-list-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class CurrenciesListPage {
	currencies = [
		{ code: 'EUR', name: 'Euro' },
		{ code: 'XOF', name: 'Franc CFA' }
	];
}
