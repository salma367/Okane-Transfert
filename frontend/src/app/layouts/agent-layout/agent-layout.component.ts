import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
	selector: 'app-agent-layout',
	standalone: true,
	imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet],
	templateUrl: './agent-layout.component.html',
	styleUrl: './agent-layout.component.css'
})
export class AgentLayoutComponent {
	isSidebarOpen = true;

	toggleSidebar() {
		this.isSidebarOpen = !this.isSidebarOpen;
	}
}
