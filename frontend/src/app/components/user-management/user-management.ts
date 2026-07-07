import { Component, OnInit, HostListener, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ManagementService, UserPayload, RoleSummary } from '../../services/management.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './user-management.html',
  styleUrl: './user-management.css'
})
export class UserManagementComponent implements OnInit {
  users: UserPayload[] = [];
  availableRoles: RoleSummary[] = [];

  userInput: UserPayload = {
    username: '',
    email: '',
    password: '',
    role: null
  };

  errorMessage: string = '';
  successMessage: string = '';
  isLoading: boolean = false;
  isEditing: boolean = false;
  currentUserPrincipal: string = '';
  isDropdownOpen: boolean = false;

  constructor(
    private authService: AuthService,
    private managementService: ManagementService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.getCurrentIdentityContext();
    this.loadDependencies();
  }

  private getCurrentIdentityContext(): void {
    this.currentUserPrincipal = this.authService.getCurrentUser() || '';
  }

  private loadDependencies(): void {
    this.isLoading = true;
    this.clearAlerts();
    this.managementService.getRoles().subscribe({
      next: (roles) => {
        this.availableRoles = roles;
        this.loadUsers();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message ?? 'Failed to seed dependent security role arrays.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  private loadUsers(): void {
    this.managementService.getUsers().subscribe({
      next: (users) => {
        this.users = users;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message ?? 'Unable to parse dynamic user collections.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  toggleDropdownMenu(event: Event): void {
    event.stopPropagation();
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  @HostListener('document:click', ['$event'])
  closeDropdownOutside(event: Event): void {
    this.isDropdownOpen = false;
  }

  isRoleSelected(role: RoleSummary): boolean {
    return this.userInput.role?.name === role.name;
  }

  selectRole(role: RoleSummary): void {
    this.userInput.role = role;
    this.isDropdownOpen = false;
  }

  removeRole(event: Event): void {
    event.stopPropagation();
    this.userInput.role = null;
  }

  saveUser(): void {
    this.clearAlerts();
    const roleString = this.userInput.role ? this.userInput.role.name : '';

    const targetPayload: any = {
      username: this.userInput.username,
      email: this.userInput.email,
      password: this.userInput.password,
      role: roleString
    };

    if (this.isEditing) {
      this.managementService.updateUser(this.userInput.username, targetPayload).subscribe({
        next: () => {
          this.successMessage = `Successfully structured account configurations for user identity: '${this.userInput.username}'.`;
          this.loadUsers();
          this.resetForm();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Identity updates structurally rejected by validation server.';
          this.cdr.detectChanges();
        }
      });
    } else {
      this.managementService.createUser(targetPayload).subscribe({
        next: (newUser) => {
          this.users = [...this.users, newUser];
          this.successMessage = `Successfully identity mapped and provisioned principal: ${newUser.username}.`;
          this.resetForm();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Access creation execution aborted.';
          this.cdr.detectChanges();
        }
      });
    }
  }

  startEdit(user: UserPayload): void {
    this.clearAlerts();
    this.isEditing = true;

    this.userInput = {
      username: user.username,
      email: user.email,
      password: '',
      role: user.role ? { ...user.role } : null
    };
  }

  deleteUser(username: string): void {
    if (username === this.currentUserPrincipal) {
      this.errorMessage = 'Self-termination rule exception. You cannot remove your active administrative user token.';
      return;
    }

    this.clearAlerts();
    if (confirm(`Confirm dynamic purge execution on target username credentials: ${username}?`)) {
      this.managementService.deleteUser(username).subscribe({
        next: () => {
          this.users = this.users.filter(u => u.username !== username);
          this.successMessage = `Revoked profile lifecycle authorization for user context: ${username}`;
          if (this.isEditing && this.userInput.username === username) {
            this.resetForm();
          }
          this.cdr.detectChanges();
        },
        error: () => {
          this.errorMessage = 'Identity deletion context invocation failed.';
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
    this.isDropdownOpen = false;
    this.userInput = {
      username: '',
      email: '',
      password: '',
      role: null
    };
    this.cdr.detectChanges();
  }
}


