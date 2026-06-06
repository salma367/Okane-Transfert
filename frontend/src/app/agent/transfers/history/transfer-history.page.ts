import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-transfer-history-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './transfer-history.page.html',
	styleUrl: './transfer-history.page.css'
})
export class TransferHistoryPage {}
