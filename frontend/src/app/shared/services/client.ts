import { Injectable } from '@angular/core';
import { Api } from '../../core/services/api';

@Injectable({
  providedIn: 'root'
})
export class ClientService {

  constructor(private api: Api) {}

  getAllClients() {
    return this.api.get<any[]>('/clients');
  }
}