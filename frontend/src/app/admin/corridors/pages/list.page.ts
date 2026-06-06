import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-admin-corridors-list-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class CorridorsListPage {
	corridors = [
		{ id: 1, from: 'FR', to: 'SN' },
		{ id: 2, from: 'BE', to: 'CI' }
	];
}
