import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  currentUser: any = null;
  userName: string = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.userName = this.currentUser?.name || 'User';
  }

  navigateToBookParcel(): void {
    this.router.navigate(['/customer/book-parcel']);
  }

  navigateToTrackParcel(): void {
    this.router.navigate(['/customer/track-parcel']);
  }

  navigateToBookingHistory(): void {
    this.router.navigate(['/customer/booking-history']);
  }

  navigateToPickupSchedule(): void {
    this.router.navigate(['/customer/pickup-schedule']);
  }

  navigateToSupport(): void {
    this.router.navigate(['/customer/support']);
  }

  navigateToProfile(): void {
    this.router.navigate(['/customer/profile']);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/landing']);
  }
}
