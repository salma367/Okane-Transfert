import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ClientsService } from '../services/clients.service';
import { ActivatedRoute } from '@angular/router';

@Component({ 
  selector: 'app-client-history',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './client-history.page.html', 
  styleUrls: ['./client-history.page.css'] 
})
export class ClientHistoryPage implements OnInit{
  transfers: any[] = [];
  id!: number;
  constructor(private svc: ClientsService, private route: ActivatedRoute){}
  ngOnInit(){ this.id = Number(this.route.snapshot.paramMap.get('id')); this.svc.getHistory(this.id).subscribe(d => this.transfers = d || []); }
}
