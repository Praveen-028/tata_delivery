import { Component, OnInit } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { MatSnackBar } from '@angular/material/snack-bar';
import { BookingService } from '../../services/booking.service';

export interface Booking {
  bookingId: string;
  trackingId: string;
  receiverName: string;
  bookingDate: string;
  deliveryStatus: string;
  amount: number;
}

@Component({
  selector: 'app-booking-history',
  templateUrl: './booking-history.component.html',
  styleUrls: ['./booking-history.component.scss']
})
export class BookingHistoryComponent implements OnInit {
  displayedColumns: string[] = ['bookingId', 'trackingId', 'receiverName', 'bookingDate', 'deliveryStatus', 'amount', 'actions'];
  dataSource = new MatTableDataSource<Booking>();
  isLoading = false;

  constructor(
    private bookingService: BookingService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadBookingHistory();
  }

  loadBookingHistory(): void {
    this.isLoading = true;
    this.bookingService.getMyBookings()
      .subscribe({
        next: (response: any) => {
          this.dataSource.data = response;
          this.isLoading = false;
        },
        error: (error: any) => {
          this.snackBar.open('Failed to load booking history', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
          this.isLoading = false;
        }
      });
  }

  trackParcel(trackingId: string): void {
    this.snackBar.open(`Tracking parcel: ${trackingId}`, 'Close', {
      duration: 2000
    });
    // Navigate to track parcel page
  }

  downloadInvoice(bookingId: string): void {
    // Note: This method needs to be implemented in BookingService
    this.snackBar.open('Invoice download feature coming soon!', 'Close', {
      duration: 3000,
      panelClass: ['info-snackbar']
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
