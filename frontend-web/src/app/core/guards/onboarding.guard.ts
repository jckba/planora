import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.services';

export const onboardingGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.hasOnboardingToken()) {
    const nextStep = authService.getOnboardingNextStep();

    if (nextStep === 'PROFILE_COMPLETION') {
      return true;
    }

    if (nextStep === 'EMAIL_VERIFICATION') {
      return router.createUrlTree(['/verify-email']);
    }

    authService.clearSession();
    return router.createUrlTree(['/login']);
  }

  if (authService.hasAccessToken()) {
    return router.createUrlTree(['/dashboard']);
  }

  return router.createUrlTree(['/login']);
};
