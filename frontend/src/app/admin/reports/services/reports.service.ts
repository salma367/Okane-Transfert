import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';

import { Agency, AgencyService } from '../../agencies/services/agencies.service';
import { Agent } from '../../agents/services/agent.service';
import { AgentsService } from '../../agents/services/agents.service';
import { API_BASE_URL } from '../../../core/utils/constants';

export interface JournalAudit {
  id: number;
  action: string;
  detail?: string;
  timeStamp?: string;
  agencyId?: number;
  agentCode?: string;
  transferId?: number;
}

export type ReportStatus = '' | 'PENDING' | 'PAID' | 'EXPIRED' | 'CANCELED';

export interface ReportFilters {
  startDate?: string;
  endDate?: string;
  agencyId?: number | null;
  status?: ReportStatus;
}

export interface ReportTransfer {
  id: number;
  payoutCode?: string;
  sentAmount: number;
  receivedAmount: number;
  cost: number;
  appliedRate?: number;
  sendingCurrency?: string;
  receivedCurrency?: string;
  status: Exclude<ReportStatus, ''>;
  payoutMethod?: string;
  createdAt?: any;
  paidAt?: any;
  senderName?: string;
  beneficiaryName?: string;
  agentName?: string;
}

export interface ReportRow {
  transferId: number;
  payoutCode: string;
  createdAt?: string;
  agencyId?: number;
  sendingAgencyName: string;
  payingAgencyName: string;
  agentName: string;
  senderName: string;
  beneficiaryName: string;
  status: string;
  sentAmount: number;
  revenue: number;
  commission: number;
  withdrawal: number;
  currency: string;
}

export interface ReportSummary {
  totalTransfers: number;
  totalRevenue: number;
  totalCommissions: number;
  totalWithdrawals: number;
}

export interface ReportResult {
  summary: ReportSummary;
  rows: ReportRow[];
  agencies: Agency[];
}

@Injectable({
  providedIn: 'root',
})
export class ReportsService {
  private http = inject(HttpClient);
  private agencyService = inject(AgencyService);
  private agentService = inject(AgentsService);
  private baseUrl = `${API_BASE_URL}/audits`;

  getJournalAudit(): Observable<JournalAudit[]> {
    return this.http.get<JournalAudit[]>(this.baseUrl);
  }

  getTransfers(): Observable<ReportTransfer[]> {
    return this.http.get<ReportTransfer[]>(`${API_BASE_URL}/transfers`);
  }

  getTransferReport(filters: ReportFilters): Observable<ReportResult> {
    return forkJoin({
      transfers: this.getTransfers(),
      agencies: this.agencyService.getAll(),
      agents: this.agentService.getAll(),
    }).pipe(
      map(({ transfers, agencies, agents }) => {
        const agencyById = new Map(agencies.map((a) => [a.id, a]));
        const agencyByAgentName = this.buildAgencyByAgentName(agents, agencyById);

        const rows = transfers
          .map((t) => this.toReportRow(t, agencyByAgentName))
          .filter((row) => this.matchesFilters(row, filters));

        return { summary: this.toSummary(rows), rows, agencies };
      })
    );
  }

  toMarkdownReport(report: ReportResult, filters: ReportFilters): string {
    const generatedAt = new Date().toLocaleString();
    const selectedAgency = filters.agencyId
      ? report.agencies.find((a) => a.id === filters.agencyId)?.name || `Agence #${filters.agencyId}`
      : 'Toutes les agences';

    const rows = report.rows.map((row) =>
      [
        this.markdownCell(this.formatDate(row.createdAt)),
        this.markdownCell(row.payoutCode),
        this.markdownCell(row.sendingAgencyName),
        this.markdownCell(row.payingAgencyName),
        this.markdownCell(row.agentName),
        this.markdownCell(row.senderName),
        this.markdownCell(row.beneficiaryName),
        this.markdownCell(row.status),
        this.markdownCell(`${this.formatNumber(row.sentAmount)} ${row.currency}`.trim()),
        this.markdownCell(this.formatNumber(row.revenue)),
      ].join(' | ')
    );

    return [
      '# Rapport des transferts',
      '',
      `Genere le: ${generatedAt}`,
      '',
      '## Filtres',
      '',
      `- Du: ${filters.startDate || 'Debut'}`,
      `- Au: ${filters.endDate || 'Aujourd hui'}`,
      `- Agence: ${selectedAgency}`,
      `- Statut: ${filters.status || 'Tous les statuts'}`,
      '',
      '## Resume',
      '',
      `- Total transfers: ${report.summary.totalTransfers}`,
      `- Total revenue: ${this.formatNumber(report.summary.totalRevenue)}`,
      `- Total withdrawals: ${this.formatNumber(report.summary.totalWithdrawals)}`,
      '',
      '## Details',
      '',
      '| Date | Reference | Agence envoi | Agence paiement | Agent | Client | Beneficiaire | Statut | Montant | Revenu |',
      '| --- | --- | --- | --- | --- | --- | --- | --- | ---: | ---: |',
      ...(rows.length ? rows.map((row) => `| ${row} |`) : ['| Aucun resultat | - | - | - | - | - | - | - | - | - |']),
      '',
    ].join('\n');
  }

  markdownToHtml(markdown: string): string {
    const lines = markdown.split('\n');
    const html: string[] = [];
    let inList = false;
    let inTable = false;

    lines.forEach((line) => {
      if (line.startsWith('|')) {
        if (!inTable) { html.push('<table>'); inTable = true; }
        if (/^\|\s*-+/.test(line)) return;
        const cells = line.slice(1, -1).split('|').map((c) => c.trim());
        const tag = html[html.length - 1] === '<table>' ? 'th' : 'td';
        html.push(`<tr>${cells.map((c) => `<${tag}>${this.escapeHtml(c)}</${tag}>`).join('')}</tr>`);
        return;
      }
      if (inTable) { html.push('</table>'); inTable = false; }
      if (line.startsWith('- ')) {
        if (!inList) { html.push('<ul>'); inList = true; }
        html.push(`<li>${this.escapeHtml(line.slice(2))}</li>`);
        return;
      }
      if (inList) { html.push('</ul>'); inList = false; }
      if (line.startsWith('# ')) html.push(`<h1>${this.escapeHtml(line.slice(2))}</h1>`);
      else if (line.startsWith('## ')) html.push(`<h2>${this.escapeHtml(line.slice(3))}</h2>`);
      else if (line.trim()) html.push(`<p>${this.escapeHtml(line)}</p>`);
    });

    if (inTable) html.push('</table>');
    if (inList) html.push('</ul>');
    return html.join('\n');
  }

  /** Handles both ISO string and Java LocalDateTime array [y,m,d,h,min,s] */
  parseDate(value: any): string | undefined {
    if (!value) return undefined;
    if (Array.isArray(value)) {
      const [y, mo, d, h = 0, mi = 0, s = 0] = value as number[];
      return new Date(y, mo - 1, d, h, mi, s).toISOString();
    }
    return value as string;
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

  private toReportRow(
    transfer: ReportTransfer,
    agencyByAgentName: Map<string, Agency>
  ): ReportRow {
    const agentName = transfer.agentName || '-';
    const agency = transfer.agentName ? agencyByAgentName.get(transfer.agentName) : undefined;
    const agencyName = agency?.name || '-';
    const revenue = transfer.cost || 0;

    return {
      transferId: transfer.id,
      payoutCode: transfer.payoutCode || String(transfer.id),
      createdAt: this.parseDate(transfer.createdAt),
      agencyId: agency?.id,
      sendingAgencyName: agencyName,
      payingAgencyName: agencyName,
      agentName,
      senderName: transfer.senderName || '-',
      beneficiaryName: transfer.beneficiaryName || '-',
      status: transfer.status || 'PENDING',
      sentAmount: transfer.sentAmount || 0,
      revenue,
      commission: revenue,
      withdrawal: transfer.status === 'PAID' ? transfer.receivedAmount || 0 : 0,
      currency: transfer.sendingCurrency || '',
    };
  }

  private matchesFilters(row: ReportRow, filters: ReportFilters): boolean {
    if (filters.status && row.status !== filters.status) return false;
    if (filters.agencyId && row.agencyId !== filters.agencyId) return false;

    const createdAt = row.createdAt ? new Date(row.createdAt) : null;
    if (filters.startDate && createdAt && createdAt < new Date(filters.startDate)) return false;
    if (filters.endDate && createdAt) {
      const end = new Date(filters.endDate);
      end.setHours(23, 59, 59, 999);
      if (createdAt > end) return false;
    }
    return true;
  }

  private toSummary(rows: ReportRow[]): ReportSummary {
    return rows.reduce(
      (s, row) => ({
        totalTransfers: s.totalTransfers + 1,
        totalRevenue: s.totalRevenue + row.revenue,
        totalCommissions: s.totalCommissions + row.commission,
        totalWithdrawals: s.totalWithdrawals + row.withdrawal,
      }),
      { totalTransfers: 0, totalRevenue: 0, totalCommissions: 0, totalWithdrawals: 0 }
    );
  }

  private formatDate(value?: string): string {
    return value ? new Date(value).toLocaleDateString('fr-FR') : '-';
  }

  private formatNumber(value: number): string {
    return new Intl.NumberFormat('fr-FR', { minimumFractionDigits: 0, maximumFractionDigits: 2 }).format(value || 0);
  }

  private markdownCell(value: string): string {
    return value.replace(/\|/g, '\\|');
  }

  private escapeHtml(value: string): string {
    return value
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#039;');
  }
}
