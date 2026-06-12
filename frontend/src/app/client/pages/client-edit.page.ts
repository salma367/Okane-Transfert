import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ClientsService } from '../services/clients.service';
import { ActivatedRoute, Router } from '@angular/router';

@Component({ 
  selector: 'app-client-edit',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './client-edit.page.html', 
  styleUrls: ['./client-edit.page.css'] 
})
export class ClientEditPage implements OnInit{
  form: FormGroup;
  id!: number;
  constructor(private fb: FormBuilder, private svc: ClientsService, private route: ActivatedRoute, private router: Router){
    this.form = this.fb.group({ firstName:['',Validators.required], lastName:['',Validators.required], email:['', [Validators.required, Validators.email]], cin:['', Validators.required] });
  }
  ngOnInit(){ this.id = Number(this.route.snapshot.paramMap.get('id')); this.svc.getById(this.id).subscribe(d => this.form.patchValue(d)); }
  submit(){ if(this.form.invalid) return; this.svc.update(this.id, this.form.value).subscribe(()=> this.router.navigate(['/clients'])); }
}
