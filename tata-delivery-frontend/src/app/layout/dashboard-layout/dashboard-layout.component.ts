import { Component, OnInit, AfterViewInit } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-dashboard-layout',
  templateUrl: './dashboard-layout.component.html',
  styleUrls: ['./dashboard-layout.component.scss']
})
export class DashboardLayoutComponent implements OnInit, AfterViewInit {
  isSidebarCollapsed = false;
  currentRoute = '';
  private routeSubscription: Subscription;

  constructor(private router: Router) {
    this.routeSubscription = new Subscription();
  }

  ngOnInit(): void {
    this.routeSubscription = this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.currentRoute = event.urlAfterRedirects;
        this.checkScreenSize();
      }
    });

    // Listen for sidebar toggle events
    window.addEventListener('toggleSidebar', this.handleSidebarToggle.bind(this));
  }

  ngAfterViewInit(): void {
    this.checkScreenSize();
  }

  ngOnDestroy(): void {
    if (this.routeSubscription) {
      this.routeSubscription.unsubscribe();
    }
    window.removeEventListener('toggleSidebar', this.handleSidebarToggle.bind(this));
  }

  handleSidebarToggle(): void {
    this.isSidebarCollapsed = !this.isSidebarCollapsed;
  }

  checkScreenSize(): void {
    if (window.innerWidth <= 768) {
      this.isSidebarCollapsed = true;
    }
  }

  get isAdminRoute(): boolean {
    return this.currentRoute.startsWith('/admin');
  }

  get isCustomerRoute(): boolean {
    return this.currentRoute.startsWith('/customer');
  }
}
