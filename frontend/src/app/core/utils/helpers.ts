import { HttpErrorResponse } from '@angular/common/http';

export function getLoginErrorMessage(error: unknown): string {
  const httpError = error as HttpErrorResponse;

  const backendMessage = extractBackendMessage(httpError);

  if (backendMessage) {
    const lowerMessage = backendMessage.toLowerCase();

    if (
      lowerMessage.includes('verify your email') ||
      lowerMessage.includes('email verified') ||
      lowerMessage.includes('email not verified') ||
      lowerMessage.includes('unverified')
    ) {
      return 'Veuillez vérifier votre adresse email avant de vous connecter.';
    }

    if (
      lowerMessage.includes('bad credentials') ||
      lowerMessage.includes('invalid email') ||
      lowerMessage.includes('invalid password') ||
      lowerMessage.includes('invalid email or password')
    ) {
      return 'Email ou mot de passe incorrect.';
    }

    return backendMessage;
  }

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

function extractBackendMessage(error: HttpErrorResponse): string {
  if (!error) {
    return '';
  }

  if (typeof error.error === 'string') {
    return error.error;
  }

  if (error.error?.message) {
    return error.error.message;
  }

  if (error.error?.error) {
    return error.error.error;
  }

  if (error.message) {
    return error.message;
  }

  return '';
}