import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ManagementService, RoleSummary } from '../../services/management.service';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-role-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './role-management.html',
  styleUrl: './role-management.css'
})
export class RoleManagementComponent implements OnInit {
  roles: RoleSummary[] = [];
  roleNameInput: string = '';

  availablePermissions: string[] = [];
  selectedPermissions: Set<string> = new Set<string>();

  errorMessage: string = '';
  successMessage: string = '';

  isLoading: boolean = false;
  isEditing: boolean = false;
  oldRoleName: string = '';

  constructor(
    private managementService: ManagementService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadSecurityContexts();
  }

  private loadSecurityContexts(): void {
    this.isLoading = true;
    this.clearAlerts();

    forkJoin({
      roles: this.managementService.getRoles(),
      permissions: this.managementService.getPermissions()
    }).subscribe({
      next: (context) => {
        this.roles = context.roles;
        this.availablePermissions = context.permissions.map((p: any) =>
          typeof p === 'string' ? p : p.name
        );
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message ?? 'Failed to align security contexts with server records.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  private loadRoles(): void {
    this.isLoading = true;
    this.managementService.getRoles().subscribe({
      next: (roles) => {
        this.roles = roles;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message ?? 'Failed to reload roles index.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }


  togglePermission(permissionName: string): void {
    if (this.selectedPermissions.has(permissionName)) {
      this.selectedPermissions.delete(permissionName);
    } else {
      this.selectedPermissions.add(permissionName);
    }
  }

  isPermissionSelected(permissionName: string): boolean {
    return this.selectedPermissions.has(permissionName);
  }


  saveRole(): void {
    if (!this.roleNameInput.trim()) return;

    let cleanName = this.roleNameInput.trim().replace(/^ROLE_/i, '');

    const payload: RoleSummary = {
      name: cleanName,
      permissions: Array.from(this.selectedPermissions).map((perm) => ({ name: perm }))
    };

    this.clearAlerts();
    this.isLoading = true;

    if (this.isEditing) {
      this.managementService.updateRole(this.oldRoleName, payload).subscribe({
        next: () => {
          this.successMessage = `Successfully modified role configuration to 'ROLE_${cleanName.toUpperCase()}'.`;
          this.loadRoles();
          this.resetForm();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Update processing exception on server fallback layer.';
          this.isLoading = false;
          this.cdr.detectChanges();
        }
      });
    } else {
      this.managementService.createRole(payload).subscribe({
        next: () => {
          this.successMessage = `Successfully created new authority: ROLE_${cleanName.toUpperCase()}.`;
          this.loadRoles();
          this.resetForm();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Role mapping context assignment collision.';
          this.isLoading = false;
          this.cdr.detectChanges();
        }
      });
    }
  }

  startEdit(role: RoleSummary): void {
    this.clearAlerts();
    this.isEditing = true;
    this.oldRoleName = role.name;
    this.roleNameInput = role.name.replace(/^ROLE_/, '');

    this.selectedPermissions.clear();
    if (role.permissions) {
      role.permissions.forEach((p: any) => {
        const permName = typeof p === 'string' ? p : p.name;
        this.selectedPermissions.add(permName);
      });
    }
  }

  deleteRole(name: string): void {
    this.clearAlerts();
    if (confirm(`Confirm permanent removal of role data entry: ${name}?`)) {
      this.isLoading = true;
      this.managementService.deleteRole(name).subscribe({
        next: () => {
          this.roles = this.roles.filter(r => r.name !== name);
          this.successMessage = `Purged role reference: ${name}`;
          if (this.isEditing && this.oldRoleName === name) this.resetForm();
          this.isLoading = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Could not process delete execution request.';
          this.isLoading = false;
          this.cdr.detectChanges();
        }
      });
    }
  }

  clearAlerts(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }

  resetForm(): void {
    this.isEditing = false;
    this.roleNameInput = '';
    this.oldRoleName = '';
    this.selectedPermissions.clear();
  }
}
