import { Injectable } from '@angular/core';
import { Api } from '../../../core/services/api';
import { TransferRequest } from '../models/transfer-request';
import { TransferResponse } from '../models/transfer-response';

@Injectable({
  providedIn: 'root'
})
export class TransferService {

  constructor(private api: Api) {}

  createTransfer(data: TransferRequest) {
    return this.api.post<TransferResponse>('/transfers', data);
  }

  getByCode(code: string) {
    return this.api.get<TransferResponse>(`/transfers/code/${code}`);
  } 

  getByAgent(agentId: number) {
    return this.api.get<TransferResponse[]>(`/transfers/agent/${agentId}`);
  }

  payTransfer(code: string) {
    return this.api.post<TransferResponse>(
      `/transfers/pay?payoutCode=${code}`,
      {}
    );
  }

  cancelTransfer(id: number) {
    return this.api.put<TransferResponse>(`/transfers/${id}/cancel`, {});
  }

  getAll() {
    return this.api.get<TransferResponse[]>('/transfers');
  }
}