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
  loading = true;
  errorMessage = '';

  constructor(private notifService: NotificationsService) {}

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications() {
    this.loading = true;
    this.errorMessage = '';

    this.notifService.getAll().subscribe({
      next: (data: any[]) => {
        this.notifications = data;
        this.loading = false;
      },
      error: (err: any) => {
        console.error('Erreur chargement notifications:', err);
        this.errorMessage = 'Impossible de charger les notifications';
        this.loading = false;
      }
    });
  }

  getNotificationClass(type: string): string {
    switch(type?.toUpperCase()) {
      case 'TRANSFER_CREATED': return 'info';
      case 'TRANSFER_PAID': return 'success';
      case 'TRANSFER_CANCELLED': return 'error';
      case 'TRANSFER_EXPIRED': return 'warning';
      case 'SECURITY_ALERT': return 'alert';
      case 'ACCOUNT_UPDATE': return 'info';
      default: return 'default';
    }
  }

  formatDate(dateValue: any): string {
    if (!dateValue) return '';
    
    let date: Date;
    
    try {
      // Cas 1: Array [année, mois, jour, heure, minute, seconde]
      if (Array.isArray(dateValue)) {
        // [2024, 1, 15, 10, 30, 45] => année, mois (0-based), jour, heure, minute, seconde
        date = new Date(
          dateValue[0],           // année
          dateValue[1] - 1,       // mois (JavaScript compte de 0 à 11)
          dateValue[2],           // jour
          dateValue[3] || 0,      // heure
          dateValue[4] || 0,      // minute
          dateValue[5] || 0       // seconde
        );
      } 
      // Cas 2: String ISO ou timestamp
      else {
        date = new Date(dateValue);
      }
      
      // Vérifier si la date est valide
      if (isNaN(date.getTime())) {
        return 'Date invalide';
      }
      
      const now = new Date();
      const diffMs = now.getTime() - date.getTime();
      const diffMins = Math.floor(diffMs / 60000);
      const diffHours = Math.floor(diffMs / 3600000);
      const diffDays = Math.floor(diffMs / 86400000);

      if (diffMins < 1) return 'À l\'instant';
      if (diffMins < 60) return `Il y a ${diffMins} min`;
      if (diffHours < 24) return `Il y a ${diffHours}h`;
      if (diffDays < 7) return `Il y a ${diffDays}j`;
      
      return date.toLocaleDateString('fr-FR', { 
        day: '2-digit', 
        month: 'short', 
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      });
    } catch (error) {
      console.error('Erreur formatage date:', error, dateValue);
      return 'Date invalide';
    }
  }


  getTypeLabel(type: string): string {
    switch(type?.toUpperCase()) {
      case 'TRANSFER_CREATED': return 'Transfert créé';
      case 'TRANSFER_PAID': return 'Transfert payé';
      case 'TRANSFER_CANCELLED': return 'Transfert annulé';
      case 'TRANSFER_EXPIRED': return 'Transfert expiré';
      case 'SECURITY_ALERT': return 'Alerte sécurité';
      case 'ACCOUNT_UPDATE': return 'Compte mis à jour';
      default: return type || 'Notification';
    }
  }

  markAsRead(notification: any) {
    // TODO: Implémenter l'API pour marquer comme lu
    notification.read = true;
  }
}
