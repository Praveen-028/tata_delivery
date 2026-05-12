import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.scss']
})
export class AdminDashboardComponent implements OnInit {
  currentUser: any = null;
  dashboardStats: any = {};
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.loadDashboardStats();
  }

  loadDashboardStats(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/admin/dashboard-stats')
      .subscribe({
        next: (response: any) => {
          this.dashboardStats = response;
          this.isLoading = false;
        },
        error: (error) => {
          // Set default stats if API fails
          this.dashboardStats = {
            totalUsers: 0,
            totalBookings: 0,
            activeTickets: 0,
            totalRevenue: 0,
            recentBookings: [],
            recentTickets: []
          };
          this.isLoading = false;
        }
      });
  }

  navigateToUserManagement(): void {
    this.router.navigate(['/admin/users']);
  }

  navigateToBookingManagement(): void {
    this.router.navigate(['/admin/bookings']);
  }

  navigateToSupportTickets(): void {
    this.router.navigate(['/admin/tickets']);
  }

  navigateToAnalytics(): void {
    this.router.navigate(['/admin/analytics']);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/landing']);
  }

  getStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'BOOKED': 'status-booked',
      'PICKED': 'status-picked',
      'IN_TRANSIT': 'status-in-transit',
      'OUT_FOR_DELIVERY': 'status-out-for-delivery',
      'DELIVERED': 'status-delivered',
      'CANCELLED': 'status-cancelled'
    };
    return statusMap[status] || 'status-default';
  }

  getTicketStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'OPEN': 'status-open',
      'IN_PROGRESS': 'status-in-progress',
      'RESOLVED': 'status-resolved',
      'CLOSED': 'status-closed'
    };
    return statusMap[status] || 'status-default';
  }
}
