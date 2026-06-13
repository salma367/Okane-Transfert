import { HttpErrorResponse } from '@angular/common/http';

export function getLoginErrorMessage(error: unknown): string {
  const httpError = error as HttpErrorResponse;

  if (httpError.status === 401) {
    return 'Email ou mot de passe incorrect.';
  }

  if (httpError.status === 0) {
    return 'Impossible de contacter le serveur.';
  }

  if (httpError.status === 403) {
    return 'Accès refusé.';
  }

  if (httpError.status === 500) {
    return 'Erreur serveur. Veuillez réessayer plus tard.';
  }

  return 'Une erreur est survenue. Veuillez réessayer.';
}