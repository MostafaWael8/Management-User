import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';
import { clearAuthStorage, hasAdminRole, isTokenValid } from './auth.utils';

export const authGuard: CanActivateFn = (route, state): boolean | UrlTree => {
  const router = inject(Router);
  const valid = isTokenValid();

  if (valid) {
    return true;
  }

  console.warn('[AuthGuard] Denied access to protected route. Clearing storage.');
  clearAuthStorage();
  return router.createUrlTree(['/login']);
};

export const adminGuard: CanActivateFn = (route, state): boolean | UrlTree => {
  const router = inject(Router);
  const valid = isTokenValid();

  if (!valid) {
    clearAuthStorage();
    return router.createUrlTree(['/login']);
  }

  if (hasAdminRole()) {
    return true;
  }

  console.warn('[AuthGuard] Admin access denied. Redirecting to dashboard.');
  return router.createUrlTree(['/dashboard']);
};

export const redirectIfNotAuthenticated: CanActivateFn = (route, state): boolean | UrlTree => {
  const router = inject(Router);
  const valid = isTokenValid();

  if (valid) {
    console.log('[AuthGuard] User already authenticated. Redirecting to dashboard.');
    return router.createUrlTree(['/dashboard']);
  }

  return true;
};
