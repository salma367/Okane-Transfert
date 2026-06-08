import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { ClientAuthService } from '../services/client-auth.service';
import { ClientRegisterRequest } from '../../../core/auth/models/auth';

@Component({
  selector: 'app-signup-client',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './signup-client.component.html',
  styleUrl: './signup-client.component.css',
})
export class SignupClientComponent {
  private fb = inject(FormBuilder);
  private clientAuthService = inject(ClientAuthService);
  private router = inject(Router);

  loading = false;
  errorMessage = '';
  successMessage = '';

  form = this.fb.nonNullable.group(
    {
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      cin: ['', [Validators.required]],
      phoneNumber: ['', [Validators.required]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required]],
    },
    {
      validators: [this.passwordsMatchValidator],
    }
  );

  submit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const rawValue = this.form.getRawValue();

    const payload: ClientRegisterRequest = {
      firstName: rawValue.firstName,
      lastName: rawValue.lastName,
      email: rawValue.email,
      cin: rawValue.cin,
      phoneNumber: rawValue.phoneNumber,
      password: rawValue.password,
    };

    this.loading = true;

    this.clientAuthService.register(payload).subscribe({
      next: () => {
        this.loading = false;
        this.successMessage = 'Compte client créé avec succès.';

        setTimeout(() => {
          this.router.navigateByUrl('/auth/client/login');
        }, 800);
      },
      error: (error) => {
        this.loading = false;

        this.errorMessage =
          error?.error?.message ||
          error?.message ||
          'Erreur lors de la création du compte client.';
      },
    });
  }

  private passwordsMatchValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.get('password')?.value;
    const confirmPassword = control.get('confirmPassword')?.value;

    if (!password || !confirmPassword) {
      return null;
    }

    return password === confirmPassword ? null : { passwordsMismatch: true };
  }
}