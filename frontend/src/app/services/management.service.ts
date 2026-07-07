import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { getSpringBackendBaseUrl } from '../components/auth/spring.config';

export interface RoleSummary {
  permissions: PermissionSummary[];
  name: string;
}

export interface UserPayload {
  username: string;
  password?: string;
  email?: string;
  role: RoleSummary | null;
}

export interface PermissionSummary {
  name: string;
}

@Injectable({ providedIn: 'root' })
export class ManagementService {
  constructor(private http: HttpClient) {}

  getRoles(): Observable<RoleSummary[]> {
    return this.http.get<RoleSummary[]>(`${getSpringBackendBaseUrl()}/api/management/roles`);
  }

  createRole(payload: RoleSummary): Observable<RoleSummary> {
    return this.http.post<RoleSummary>(`${getSpringBackendBaseUrl()}/api/management/roles`, payload);
  }

  updateRole(name: string, payload: RoleSummary): Observable<RoleSummary> {
    return this.http.put<RoleSummary>(`${getSpringBackendBaseUrl()}/api/management/roles/${name}`, payload);
  }

  deleteRole(name: string): Observable<void> {
    return this.http.delete<void>(`${getSpringBackendBaseUrl()}/api/management/roles/${name}`);
  }

  createUser(payload: UserPayload): Observable<UserPayload> {
    return this.http.post<UserPayload>(`${getSpringBackendBaseUrl()}/api/user`, payload);
  }

  updateUser(username: string, payload: UserPayload): Observable<UserPayload> {
    return this.http.put<UserPayload>(`${getSpringBackendBaseUrl()}/api/user/${username}`, payload);
  }

  deleteUser(username: string): Observable<void> {
    return this.http.delete<void>(`${getSpringBackendBaseUrl()}/api/user/${username}`);
  }

  getUsers(): Observable<UserPayload[]> {
    return this.http.get<UserPayload[]>(`${getSpringBackendBaseUrl()}/api/user`);
  }

  getPermissions(): Observable<PermissionSummary[]> {
    return this.http.get<PermissionSummary[]>(`${getSpringBackendBaseUrl()}/api/management/permissions`);
  }

}
