import {inject} from '@angular/core';
import {CanActivateFn, Router} from '@angular/router';
import {AuthService} from '../services/auth.services';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.hasAccessToken()) {
    return true;
  }

  if (authService.hasOnboardingToken()) {
    const nextStep = authService.getOnboardingNextStep();

    if (nextStep === 'EMAIL_VERIFICATION') {
      return router.createUrlTree(['/verify-email']);
    }
    if (nextStep === 'PROFILE_COMPLETION') {
      return router.createUrlTree(['/complete-registration']);
    }

    authService.clearSession();
    return router.createUrlTree(['/login']);
  }

  return router.createUrlTree(['/login']);
};
