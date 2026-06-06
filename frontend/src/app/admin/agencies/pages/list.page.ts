import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-admin-agencies-list-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class AgenciesListPage {
	agencies = [
		{ id: 1, name: 'Agence Centrale', country: 'France' },
		{ id: 2, name: 'Agence Nord', country: 'Belgique' }
	];
}
