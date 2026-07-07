import { NgFor, NgIf } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ManagementService, RoleSummary } from '../../services/management.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgFor, NgIf],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  token = localStorage.getItem('spring_access_token') ?? '';
  tokenPreview = 'No token available';
  adminAccess = false;
  username = '';
  roles: string[] = [];
  availableRoles: RoleSummary[] = [];
  loading = false;
  error = '';

  constructor(private cdr:ChangeDetectorRef ,private router: Router, private authService: AuthService, private managementService: ManagementService) {}

  ngOnInit() {
    this.adminAccess = this.authService.isAdmin();
    this.username = this.authService.getCurrentUser() || 'Authenticated user';
    this.roles = this.authService.getRoles();
    this.tokenPreview = this.formatTokenPreview(this.token);
    this.loadRoles();
    this.loadMe();
  }

  logout() {
    this.authService.logout();
  }

  openCreateUser() {
    if (!this.authService.isAdmin()) {
      this.error = 'Only administrators can create users.';
      return;
    }

    this.router.navigate(['/create-user']);
  }

  openViewUsers() {
    if (!this.authService.isAdmin()&&!this.authService.isUser()) {
      this.error = 'Only administrators can manage users.';
      return;
    }

    this.router.navigate(['/view-users']);
  }

  private formatTokenPreview(token: string): string {
    if (!token) {
      return 'No token available';
    }

    if (token.length <= 16) {
      return token;
    }

    return `${token.slice(0, 12)}…${token.slice(-6)}`;
  }

  private loadRoles() {
    this.loading = true;
    this.managementService.getRoles().subscribe({
      next: (roles) => {
        this.availableRoles = roles;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Unable to load roles.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  private loadMe() {
    this.authService.getMe().subscribe({
      next: (user) => {
        this.username = user.username ?? user.name ?? this.username;
        this.roles = user.roles ?? this.roles;
        this.cdr.detectChanges();
      },
      error: () => {
        this.username = this.authService.getCurrentUser() || 'Authenticated user';
        this.cdr.detectChanges();
      }
    });
  }
}
