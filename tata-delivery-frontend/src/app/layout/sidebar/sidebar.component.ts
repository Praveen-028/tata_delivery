import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { Subscription } from 'rxjs';

export interface MenuItem {
  title: string;
  icon: string;
  route: string;
  badge?: string;
}

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent implements OnInit, OnDestroy {
  isCollapsed = false;
  currentRoute = '';
  private routeSubscription: Subscription;

  // Customer menu items
  customerMenuItems: MenuItem[] = [
    { title: 'Dashboard', icon: 'dashboard', route: '/customer/dashboard' },
    { title: 'Book Parcel', icon: 'local_shipping', route: '/customer/book-parcel' },
    { title: 'Track Parcel', icon: 'location_on', route: '/customer/track-parcel' },
    { title: 'Booking History', icon: 'history', route: '/customer/booking-history' },
    { title: 'Pickup Scheduling', icon: 'schedule', route: '/customer/pickup-schedule' },
    { title: 'Support', icon: 'support_agent', route: '/customer/support' },
    { title: 'My Profile', icon: 'person', route: '/customer/profile' },
    { title: 'Logout', icon: 'logout', route: '/auth/login' }
  ];

  // Admin menu items
  adminMenuItems: MenuItem[] = [
    { title: 'Dashboard', icon: 'dashboard', route: '/admin/dashboard' },
    { title: 'User Management', icon: 'people', route: '/admin/users' },
    { title: 'Booking Management', icon: 'inventory', route: '/admin/bookings' },
    { title: 'Delivery Status Updates', icon: 'local_shipping', route: '/admin/delivery-status' },
    { title: 'Pickup Management', icon: 'schedule', route: '/admin/pickups' },
    { title: 'Payments', icon: 'payments', route: '/admin/payments' },
    { title: 'Support Tickets', icon: 'support', route: '/admin/support-tickets' },
    { title: 'Logout', icon: 'logout', route: '/auth/login' }
  ];

  // Determine which menu to show based on current route
  get currentMenuItems(): MenuItem[] {
    if (this.currentRoute.startsWith('/admin')) {
      return this.adminMenuItems;
    } else if (this.currentRoute.startsWith('/customer')) {
      return this.customerMenuItems;
    }
    return this.customerMenuItems; // Default to customer menu
  }

  constructor(private router: Router) {
    this.routeSubscription = new Subscription();
  }

  ngOnInit(): void {
    this.routeSubscription = this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.currentRoute = event.urlAfterRedirects;
      }
    });

    // Listen for sidebar toggle events
    window.addEventListener('toggleSidebar', this.toggleSidebar.bind(this));
  }

  ngOnDestroy(): void {
    if (this.routeSubscription) {
      this.routeSubscription.unsubscribe();
    }
    window.removeEventListener('toggleSidebar', this.toggleSidebar.bind(this));
  }

  toggleSidebar(): void {
    this.isCollapsed = !this.isCollapsed;
  }

  isActive(route: string): boolean {
    return this.currentRoute === route;
  }

  navigateTo(route: string): void {
    if (route === '/auth/login') {
      // Handle logout
      this.router.navigate(['/auth/login']);
    } else {
      this.router.navigate([route]);
    }
  }

  // Auto-collapse on small screens
  checkScreenSize(): void {
    if (window.innerWidth <= 768) {
      this.isCollapsed = true;
    }
  }
}
