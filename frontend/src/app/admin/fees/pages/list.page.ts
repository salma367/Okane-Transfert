import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-admin-fees-list-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class FeesListPage {
	fees = [
		{ id: 1, name: 'Frais standard', amount: 2.5 },
		{ id: 2, name: 'Frais express', amount: 5 }
	];
}
