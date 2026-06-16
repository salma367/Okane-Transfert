import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { map, Observable, startWith, switchMap } from 'rxjs';

import { AuditMeta, AuditRow, AuditService } from '../services/audit.service';

@Component({
  selector: 'app-admin-audit-list-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './list.page.html',
  styleUrls: ['./list.page.css'],
})
export class AuditListPage {
  private auditService = inject(AuditService);
  private fb = inject(FormBuilder);

  filtersForm = this.fb.nonNullable.group({
    agencyId: [0],
    agentName: [''],
  });

  private meta$: Observable<AuditMeta> = this.auditService.getMeta();

  vm$ = this.filtersForm.valueChanges.pipe(
    startWith(this.filtersForm.getRawValue()),
    switchMap((filters) =>
      this.meta$.pipe(
        map((meta) => ({
          meta,
          rows: this.auditService.filter(meta.rows, {
            agencyId: filters.agencyId || undefined,
            agentName: filters.agentName || undefined,
          }),
        }))
      )
    )
  );

  resetFilters(): void {
    this.filtersForm.reset({ agencyId: 0, agentName: '' });
  }
}
