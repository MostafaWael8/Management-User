import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, NgIf],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class LoginComponent implements OnInit {
  username = '';
  password = '';
  error = '';
  loading = false;

  constructor(private authService: AuthService, private router: Router, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    if (this.authService.isAuthenticated()) {
      this.router.navigate(['/dashboard']);
    }
  }

  login() {
    this.error = '';
    this.loading = true;

    this.authService.login(this.username, this.password).subscribe({
      next: (response) => {
        if (this.authService.isAuthenticated()) {
          this.router.navigate(['/dashboard']);
          this.cdr.detectChanges();
        } else {
          this.error = response.message ?? 'Login succeeded but no token was returned.';
          this.cdr.detectChanges();
        }
        this.loading = false;
      },
      error: (err) => {
        console.error('[Login] login request failed', err);
        this.error = err?.error?.message ?? 'Login failed. Please verify your Spring backend and credentials.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }
}
