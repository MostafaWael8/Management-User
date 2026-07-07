import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ManagementService, PermissionSummary } from '../../services/management.service';

@Component({
  selector: 'app-permission-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './permission-management.html',
  styleUrls: ['./permission-management.css']
})
export class PermissionManagementComponent implements OnInit {
  permissions: PermissionSummary[] = [];
  errorMessage: string = '';
  isLoading: boolean = false;

  constructor(
    private managementService: ManagementService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadPermissions();
  }

  private loadPermissions(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.managementService.getPermissions().subscribe({
      next: (data) => {
        this.permissions = data;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message ?? 'Unable to load permissions.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }
}
