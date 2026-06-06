import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';

@Component({
	selector: 'app-admin-audit-list-page',
	standalone: true,
	imports: [CommonModule],
	templateUrl: './list.page.html',
	styleUrls: ['./list.page.css']
})
export class AuditListPage {
	events = [
		{ id: 1, action: 'CREATE_AGENCY', user: 'admin' },
		{ id: 2, action: 'UPDATE_RATE', user: 'system' }
	];
}
