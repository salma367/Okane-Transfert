import { Injectable } from '@angular/core';
import { Api } from '../../../core/services/api';

export interface Corridor {
  id: number;
  sourceCountryName: string;
  destinationCountryName: string;
  active: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class CorridorsService {

  constructor(private api: Api) {}

  getAllCorridors() {
    return this.api.get<Corridor[]>('/corridors');
  }
}
