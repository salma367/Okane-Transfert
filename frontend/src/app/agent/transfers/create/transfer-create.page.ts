import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-transfer-create-page',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './transfer-create.page.html',
	styleUrl: './transfer-create.page.css'
})
export class TransferCreatePage {}
