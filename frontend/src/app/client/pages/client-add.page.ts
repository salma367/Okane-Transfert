import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ClientsService } from '../services/clients.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-client-add',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './client-add.page.html',
  styleUrls: ['./client-add.page.css']
})
export class ClientAddPage {
  form: FormGroup;
  constructor(private fb: FormBuilder, private svc: ClientsService, private router: Router){
    this.form = this.fb.group({ firstName:['',Validators.required], lastName:['',Validators.required], email:['', [Validators.required, Validators.email]], cin:['', Validators.required] });
  }
  submit(){ if(this.form.invalid) return; this.svc.create(this.form.value).subscribe(()=> this.router.navigate(['/clients'])); }
}
