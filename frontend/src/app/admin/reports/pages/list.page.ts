import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { startWith, switchMap } from 'rxjs';

import { ReportsService } from '../services/reports.service';

@Component({
  selector: 'app-admin-reports-list-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './list.page.html',
  styleUrls: ['./list.page.css'],
})
export class ReportsListPage {
  private fb = inject(FormBuilder);
  private reportsService = inject(ReportsService);

  filtersForm = this.fb.nonNullable.group({
    startDate: [''],
    endDate: [''],
    agencyId: [0],
    status: [''],
  });

  report$ = this.filtersForm.valueChanges.pipe(
    startWith(this.filtersForm.getRawValue()),
    switchMap(() => {
      const filters = this.filtersForm.getRawValue();

      return this.reportsService.getTransferReport({
        startDate: filters.startDate || undefined,
        endDate: filters.endDate || undefined,
        agencyId: filters.agencyId || null,
        status: filters.status as any,
      });
    })
  );

  resetFilters(): void {
    this.filtersForm.reset({
      startDate: '',
      endDate: '',
      agencyId: 0,
      status: '',
    });
  }
}
