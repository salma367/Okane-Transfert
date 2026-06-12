import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ClientsService } from '../services/clients.service';

@Component({
  selector: 'app-clients-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './clients-list.page.html',
  styleUrls: ['./clients-list.page.css']
})
export class ClientsListPage implements OnInit {
  clients: any[] = [];
  query = '';
  constructor(private svc: ClientsService) {}
  ngOnInit(){ this.load(); }
  load(){ this.svc.getAll().subscribe(d => this.clients = d || []); }
  search(){ this.svc.search(this.query).subscribe(d => this.clients = d || []); }
  delete(id: number){ if(confirm('Supprimer ce client ?')) { this.svc.delete(id).subscribe(()=> this.load()); } }
}
