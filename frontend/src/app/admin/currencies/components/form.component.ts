// frontend/src/app/admin/currencies/components/form.component.ts
import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Currency } from '../services/currencies.service';

@Component({
  selector: 'app-currencies-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="onSubmit()">
      <div class="form-group">
        <label>Code (3 caractères):</label>
        <input type="text" formControlName="code" maxlength="3" />
        <span *ngIf="form.get('code')?.hasError('required')">Requis</span>
      </div>
      
      <div class="form-group">
        <label>Nom:</label>
        <input type="text" formControlName="name" />
        <span *ngIf="form.get('name')?.hasError('required')">Requis</span>
      </div>
      
      <div class="form-group">
        <label>Taux de change:</label>
        <input type="number" formControlName="exchangeRate" step="0.01" />
        <span *ngIf="form.get('exchangeRate')?.hasError('required')">Requis</span>
      </div>
      
      <div class="form-group">
        <label>
          <input type="checkbox" formControlName="active" />
          Actif
        </label>
      </div>
      
      <button type="submit" [disabled]="!form.valid">{{ currency ? 'Mettre à jour' : 'Créer' }}</button>
    </form>
  `,
  styles: [`
    .form-group { margin-bottom: 15px; }
    label { display: block; margin-bottom: 5px; }
    input { width: 100%; padding: 8px; }
    button { padding: 10px 20px; background: #007bff; color: white; border: none; cursor: pointer; }
    button:disabled { opacity: 0.5; cursor: not-allowed; }
    span { color: red; font-size: 12px; }
  `]
})
export class CurrenciesFormComponent implements OnInit {
  @Input() currency: Currency | null = null;
  @Output() submit = new EventEmitter<any>();
  form: FormGroup;

  constructor(private fb: FormBuilder) {
    this.form = this.fb.group({
      code: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(3)]],
      name: ['', Validators.required],
      exchangeRate: [0, [Validators.required, Validators.min(0)]],
      active: [true]
    });
  }

  ngOnInit() {
    if (this.currency) {
      this.form.patchValue(this.currency);
    }
  }

  onSubmit() {
    if (this.form.valid) {
      this.submit.emit(this.form.value);
    }
  }
}