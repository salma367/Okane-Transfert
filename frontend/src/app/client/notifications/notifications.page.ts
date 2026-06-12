import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { NotificationsService } from '../services/notification.service';

@Component({
  selector: 'app-notifications-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifications.page.html',
  styleUrl: './notifications.page.css'
})
export class NotificationsPage implements OnInit {

  notifications: any[] = [];

  constructor(private notifService: NotificationsService) {}

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications() {

    this.notifService.getAll().subscribe({
      next: (data: any[]) => {
        this.notifications = data;
      },
      error: (err: any ) => console.error(err)
    });
  }
}