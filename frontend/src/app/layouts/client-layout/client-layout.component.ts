import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
	selector: 'app-client-layout',
	standalone: true,
	imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet],
	templateUrl: './client-layout.component.html',
	styleUrl: './client-layout.component.css'
})
export class ClientLayoutComponent {
	isSidebarOpen = true;

	toggleSidebar() {
		this.isSidebarOpen = !this.isSidebarOpen;
	}
}
