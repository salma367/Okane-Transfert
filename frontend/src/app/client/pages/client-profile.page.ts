import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ClientsService } from '../services/clients.service';
import { ActivatedRoute } from '@angular/router';

@Component({ 
  selector: 'app-client-profile',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './client-profile.page.html', 
  styleUrls: ['./client-profile.page.css'] 
})
export class ClientProfilePage implements OnInit{
  client: any = null;
  id!: number;
  constructor(private svc: ClientsService, private route: ActivatedRoute){}
  ngOnInit(){ this.id = Number(this.route.snapshot.paramMap.get('id')); this.svc.getById(this.id).subscribe(d => this.client = d); }
}
