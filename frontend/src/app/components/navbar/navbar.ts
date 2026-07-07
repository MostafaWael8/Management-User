import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  readonly isAuthenticated$;

  constructor(protected auth: AuthService) {
    this.isAuthenticated$ = this.auth.authState$;
  }

  logout(): void {
    this.auth.logout();
  }
}
