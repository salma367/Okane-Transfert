import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';


@Injectable({ providedIn: 'root' })
export class TransferService {

  private base = '/api/transfers';

  constructor(private http: HttpClient) {}

  createTransfer(dto: any) {
    return this.http.post(`${this.base}`, dto);
  }

  getAll() {
    return this.http.get(`${this.base}`);
  }
}