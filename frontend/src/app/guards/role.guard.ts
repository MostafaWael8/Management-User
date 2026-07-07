import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const allowedRoles = route.data['allowedRoles'] as Array<string>;

  const currentUserRoles = authService.getRoles();

  if (allowedRoles && currentUserRoles.some(role => allowedRoles.includes(role))) {
    return true;
  }

  router.navigate(['/access-denied']);
  return false;
};
