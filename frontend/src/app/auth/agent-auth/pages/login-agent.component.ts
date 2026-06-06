import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
	selector: 'app-login-agent',
	standalone: true,
	imports: [CommonModule, RouterLink],
	templateUrl: './login-agent.component.html',
	styleUrl: './login-agent.component.css'
})
export class LoginAgentComponent {}
