import { Injectable } from '@angular/core';
import { Api } from '../../../core/services/api';
import { TransferResponse } from '../../../agent/transfers/models/transfer-response';

@Injectable({
  providedIn: 'root'
})
export class TransferService {

  constructor(private api: Api) {}

  getMyTransfers() {
    return this.api.get<TransferResponse[]>('/transfers/my-client-transfers');
  }

  getByCode(code: string) {
    return this.api.get<TransferResponse>(`/transfers/code/${code}`);
  } 
}