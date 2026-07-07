import { NgIf } from '@angular/common';
import { Component, signal } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { Navbar } from './components/navbar/navbar';
import { Home } from './components/home/home';
import { Footer } from './components/footer/footer';

@Component({
  selector: 'app-root',
  imports: [NgIf, Navbar, Home, Footer, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('spring-auth-demo');

  constructor(private router: Router) {}

  protected showLanding(): boolean {
    return this.router.url === '/' || this.router.url === '';
  }
}
