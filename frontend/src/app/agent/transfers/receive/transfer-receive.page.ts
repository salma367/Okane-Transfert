import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-transfer-receive-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './transfer-receive.page.html',
	styleUrl: './transfer-receive.page.css'
})
export class TransferReceivePage {}
