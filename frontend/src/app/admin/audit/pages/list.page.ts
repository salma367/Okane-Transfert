import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { AuditService } from '../services/audit.service';
import { JournalAudit } from '../../reports/services/reports.service';

@Component({
  selector: 'app-admin-audit-list-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './list.page.html',
  styleUrls: ['./list.page.css'],
})
export class AuditListPage {
  private auditService = inject(AuditService);

  events$: Observable<JournalAudit[]> = this.auditService.getAll();
}
