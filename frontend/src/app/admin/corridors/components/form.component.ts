// frontend/src/app/admin/corridors/components/form.component.ts
import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Corridor } from '../services/corridors.service';
import { CountryService } from '../../../shared/services/country.service';

@Component({
  selector: 'app-corridors-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="onSubmit()">
      <div class="form-group">
        <label>Pays source:</label>
        <select formControlName="sourceCountryId">
          <option value="">Sélectionner...</option>
          <option *ngFor="let country of countries" [value]="country.id">{{ country.name }}</option>
        </select>
        <span *ngIf="form.get('sourceCountryId')?.hasError('required')">Requis</span>
      </div>
      
      <div class="form-group">
        <label>Pays destination:</label>
        <select formControlName="destinationCountryId">
          <option value="">Sélectionner...</option>
          <option *ngFor="let country of countries" [value]="country.id">{{ country.name }}</option>
        </select>
        <span *ngIf="form.get('destinationCountryId')?.hasError('required')">Requis</span>
      </div>

      <div class="form-group">
        <label>Frais fixes:</label>
        <input type="number" formControlName="fixedCost" step="0.01" />
        <span *ngIf="form.get('fixedCost')?.hasError('min')">Valeur non négative</span>
      </div>
      
      <div class="form-group">
        <label>
          <input type="checkbox" formControlName="active" />
          Actif
        </label>
      </div>
      
      <button type="submit" [disabled]="!form.valid">{{ corridor ? 'Mettre à jour' : 'Créer' }}</button>
    </form>
  `,
  styles: [`
    .form-group { margin-bottom: 15px; }
    label { display: block; margin-bottom: 5px; }
    select, input { width: 100%; padding: 8px; }
    button { padding: 10px 20px; background: #007bff; color: white; border: none; cursor: pointer; }
    button:disabled { opacity: 0.5; cursor: not-allowed; }
    span { color: red; font-size: 12px; }
  `]
})
export class CorridorsFormComponent implements OnInit {
  @Input() corridor: Corridor | null = null;
  @Output() submit = new EventEmitter<any>();
  form: FormGroup;
  countries: any[] = [];

  constructor(
    private fb: FormBuilder,
    private countryService: CountryService
  ) {
    this.form = this.fb.group({
      sourceCountryId: ['', Validators.required],
      destinationCountryId: ['', Validators.required],
      active: [true],
      fixedCost: [0, Validators.min(0)]
    });
  }

  ngOnInit() {
    this.loadCountries();
    if (this.corridor) {
      this.form.patchValue(this.corridor);
    }
  }

  loadCountries() {
    this.countryService.getAll().subscribe(data => {
      this.countries = data;
    });
  }

  onSubmit() {
    if (this.form.valid) {
      this.submit.emit(this.form.value);
    }
  }
}