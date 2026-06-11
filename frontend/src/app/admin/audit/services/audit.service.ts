import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { JournalAudit, ReportsService } from '../../reports/services/reports.service';

@Injectable({
  providedIn: 'root',
})
export class AuditService {
  private reportsService = inject(ReportsService);

  getAll(): Observable<JournalAudit[]> {
    return this.reportsService.getJournalAudit();
  }
}
