import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MatTableDataSource } from '@angular/material/table';
import { MatSnackBar } from '@angular/material/snack-bar';

export interface Booking {
  bookingId: string;
  trackingId: string;
  userId: string;
  receiverName: string;
  bookingDate: string;
  deliveryStatus: string;
  amount: number;
}

@Component({
  selector: 'app-booking-management',
  templateUrl: './booking-management.component.html',
  styleUrls: ['./booking-management.component.scss']
})
export class BookingManagementComponent implements OnInit {
  displayedColumns: string[] = ['bookingId', 'trackingId', 'userId', 'receiverName', 'bookingDate', 'deliveryStatus', 'amount', 'actions'];
  dataSource = new MatTableDataSource<Booking>();
  isLoading = false;

  constructor(
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/admin/all-bookings')
      .subscribe({
        next: (response: any) => {
          this.dataSource.data = response;
          this.isLoading = false;
        },
        error: (error) => {
          this.snackBar.open('Failed to load bookings', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
          this.isLoading = false;
        }
      });
  }

  updateBookingStatus(bookingId: string, newStatus: string): void {
    this.http.put(`http://localhost:8080/api/admin/booking-status/${bookingId}`, { status: newStatus })
      .subscribe({
        next: (response: any) => {
          this.snackBar.open('Booking status updated successfully', 'Close', {
            duration: 3000,
            panelClass: ['success-snackbar']
          });
          this.loadBookings();
        },
        error: (error) => {
          this.snackBar.open('Failed to update booking status', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
        }
      });
  }

  getStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'BOOKED': 'status-booked',
      'PICKED_UP': 'status-picked',
      'IN_TRANSIT': 'status-transit',
      'OUT_FOR_DELIVERY': 'status-out-delivery',
      'DELIVERED': 'status-delivered',
      'CANCELLED': 'status-cancelled'
    };
    return statusMap[status] || 'status-default';
  }
}
