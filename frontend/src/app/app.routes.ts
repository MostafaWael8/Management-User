import { Routes } from '@angular/router';
import { DashboardComponent } from './components/dashboard/dashboard';
import { LoginComponent } from './components/login/login';
import { PageNotFound } from './components/page-not-found/page-not-found';
import { roleGuard } from './guards/role.guard';
import { RoleManagementComponent as RoleManagement } from './components/role-management/role-management';
import { UserManagementComponent as UserManagement } from './components/user-management/user-management';
import { PermissionManagementComponent as PermissionManagement } from './components/permission-management/permission-management';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent },
  {
    path: 'role-management',
    component: RoleManagement,
    canActivate: [roleGuard],
    data: { allowedRoles: ['ADMIN', 'USER'] }
  },
  {
    path: 'user-management',
    component: UserManagement,
    canActivate: [roleGuard],
    data: { allowedRoles: ['ADMIN', 'USER'] }
  },
  {
    path: 'permission-management',
    component: PermissionManagement,
    canActivate: [roleGuard],
    data: { allowedRoles: ['ADMIN', 'USER'] }
  },
  {
    path: '**',
    component: PageNotFound,
  }
];
