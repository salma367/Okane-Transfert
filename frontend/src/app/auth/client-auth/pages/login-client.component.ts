import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-login-client',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './login-client.component.html',
	styleUrl: './login-client.component.css'
})
export class LoginClientComponent {}
