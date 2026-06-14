// frontend/src/app/admin/fees/components/form.component.ts
import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { PricingGrid } from '../services/fees.service';
import { CorridorsService } from '../../corridors/services/corridors.service';

@Component({
  selector: 'app-fees-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="onSubmit()">
      <div class="form-group">
        <label>Corridor:</label>
        <select formControlName="corridorId">
          <option value="">Sélectionner...</option>
          <option *ngFor="let corridor of corridors" [value]="corridor.id">
            {{ corridor.sourceCountryName }} → {{ corridor.destinationCountryName }}
          </option>
        </select>
        <span *ngIf="form.get('corridorId')?.hasError('required')">Requis</span>
      </div>
      
      <div class="form-group">
        <label>Montant min:</label>
        <input type="number" formControlName="amountMin" step="0.01" />
      </div>
      
      <div class="form-group">
        <label>Montant max:</label>
        <input type="number" formControlName="amountMax" step="0.01" />
        <span *ngIf="form.get('amountMax')?.hasError('required')">Requis</span>
      </div>
      
      <div class="form-group">
        <label>Frais fixes:</label>
        <input type="number" formControlName="fixedCost" step="0.01" />
      </div>
      
      <div class="form-group">
        <label>Frais (%):</label>
        <input type="number" formControlName="percentageFee" step="0.01" />
      </div>
      
      <div class="form-group">
        <label>Commission agence:</label>
        <input type="number" formControlName="agencyShare" step="0.01" />
      </div>
      
      <button type="submit" [disabled]="!form.valid">{{ fee ? 'Mettre à jour' : 'Créer' }}</button>
    </form>
  `,
  styles: [`
    .form-group { margin-bottom: 15px; }
    label { display: block; margin-bottom: 5px; }
    input, select { width: 100%; padding: 8px; }
    button { padding: 10px 20px; background: #007bff; color: white; border: none; cursor: pointer; }
    button:disabled { opacity: 0.5; cursor: not-allowed; }
    span { color: red; font-size: 12px; }
  `]
})
export class FeesFormComponent implements OnInit {
  @Input() fee: PricingGrid | null = null;
  @Output() submit = new EventEmitter<any>();
  form: FormGroup;
  corridors: any[] = [];

  constructor(
    private fb: FormBuilder,
    private corridorsService: CorridorsService
  ) {
    this.form = this.fb.group({
      corridorId: ['', Validators.required],
      amountMin: [0, Validators.min(0)],
      amountMax: ['', Validators.required],
      fixedCost: [0, Validators.min(0)],
      percentageFee: [0, Validators.min(0)],
      agencyShare: [0, Validators.min(0)]
    });
  }

  ngOnInit() {
    this.loadCorridors();
    if (this.fee) {
      this.form.patchValue(this.fee);
    }
  }

  loadCorridors() {
    this.corridorsService.getAll().subscribe(data => {
      this.corridors = data;
    });
  }

  onSubmit() {
    if (this.form.valid) {
      this.submit.emit(this.form.value);
    }
  }
}