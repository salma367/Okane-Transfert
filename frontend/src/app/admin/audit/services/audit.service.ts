import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';

import { Agency, AgencyService } from '../../agencies/services/agencies.service';
import { Agent } from '../../agents/services/agent.service';
import { AgentsService } from '../../agents/services/agents.service';
import { ReportTransfer, ReportsService } from '../../reports/services/reports.service';

export interface AuditRow {
  id: number;
  transferReference: string;
  senderName: string;
  beneficiaryName: string;
  sendingAgentName: string;
  payingAgentName: string;
  sendingAgencyName: string;
  payingAgencyName: string;
  createdAt?: string;
  paidAt?: string;
  sentAmount: number;
  sendingCurrency: string;
  receivedAmount: number;
  receivedCurrency: string;
  cost: number;
  appliedRate: number;
  transferStatus: string;
  agencyId?: number;
  agentName?: string;
}

export interface AuditFilters {
  agencyId?: number;
  agentName?: string;
}

export interface AuditMeta {
  rows: AuditRow[];
  agencies: Agency[];
  agents: Agent[];
}

@Injectable({ providedIn: 'root' })
export class AuditService {
  private reportsService = inject(ReportsService);
  private agencyService = inject(AgencyService);
  private agentService = inject(AgentsService);

  getMeta(): Observable<AuditMeta> {
    return forkJoin({
      agencies: this.agencyService.getAll(),
      transfers: this.reportsService.getTransfers(),
      agents: this.agentService.getAll(),
    }).pipe(
      map(({ agencies, transfers, agents }) => {
        const agencyById = new Map(agencies.map((a) => [a.id, a]));
        const agencyByAgentName = this.buildAgencyByAgentName(agents, agencyById);

        const rows = transfers
          .map((t) => this.toRow(t, agencyByAgentName))
          .sort((a, b) => this.toTime(b.createdAt) - this.toTime(a.createdAt));

        return { rows, agencies, agents };
      })
    );
  }

  filter(rows: AuditRow[], filters: AuditFilters): AuditRow[] {
    return rows.filter((row) => {
      if (filters.agencyId && row.agencyId !== filters.agencyId) return false;
      if (filters.agentName && row.agentName !== filters.agentName) return false;
      return true;
    });
  }

  private buildAgencyByAgentName(
    agents: Agent[],
    agencyById: Map<number, Agency>
  ): Map<string, Agency> {
    const map = new Map<string, Agency>();
    agents.forEach((agent) => {
      const fullName = `${agent.firstName} ${agent.lastName}`;
      const agency = agent.agencyId ? agencyById.get(agent.agencyId) : undefined;
      if (agency) map.set(fullName, agency);
    });
    return map;
  }

  private toRow(
    transfer: ReportTransfer,
    agencyByAgentName: Map<string, Agency>
  ): AuditRow {
    const agentName = transfer.agentName || '-';
    const agency = transfer.agentName ? agencyByAgentName.get(transfer.agentName) : undefined;
    const agencyName = agency?.name || '-';

    return {
      id: transfer.id,
      transferReference: transfer.payoutCode || `#${transfer.id}`,
      senderName: transfer.senderName || '-',
      beneficiaryName: transfer.beneficiaryName || '-',
      sendingAgentName: agentName,
      payingAgentName: agentName,
      sendingAgencyName: agencyName,
      payingAgencyName: agencyName,
      createdAt: this.reportsService.parseDate(transfer.createdAt),
      paidAt: this.reportsService.parseDate(transfer.paidAt),
      sentAmount: transfer.sentAmount ?? 0,
      sendingCurrency: transfer.sendingCurrency || '-',
      receivedAmount: transfer.receivedAmount ?? 0,
      receivedCurrency: transfer.receivedCurrency || '-',
      cost: transfer.cost ?? 0,
      appliedRate: transfer.appliedRate ?? 0,
      transferStatus: transfer.status || '-',
      agencyId: agency?.id,
      agentName: transfer.agentName,
    };
  }

  private toTime(value?: string): number {
    return value ? new Date(value).getTime() : 0;
  }
}
