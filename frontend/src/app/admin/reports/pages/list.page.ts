import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-admin-reports-list-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class ReportsListPage {
	reports = [
		{ id: 1, title: 'Rapport quotidien' },
		{ id: 2, title: 'Rapport mensuel' }
	];
}
