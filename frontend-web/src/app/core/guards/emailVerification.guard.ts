import {CanActivateFn, Router} from '@angular/router';
import {AuthService} from '../services/auth.services';
import {inject} from '@angular/core';

export const emailVerificationGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.hasAccessToken()) {
    return router.createUrlTree(['/dashboard']);
  }

  if (authService.hasOnboardingToken()) {
    const nextStep = authService.getOnboardingNextStep();

    if (nextStep === 'EMAIL_VERIFICATION') {
      return true;
    }

    if (nextStep === 'PROFILE_COMPLETION') {
      return router.createUrlTree(['/complete-registration']);
    }

    authService.clearSession();
    return router.createUrlTree(['/login']);
  }

  // Registro inicial: todavía no existe una sesión.
  return true;
};
