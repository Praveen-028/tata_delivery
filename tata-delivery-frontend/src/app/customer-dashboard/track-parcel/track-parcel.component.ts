import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { BookingService } from '../../services/booking.service';

@Component({
  selector: 'app-track-parcel',
  templateUrl: './track-parcel.component.html',
  styleUrls: ['./track-parcel.component.scss']
})
export class TrackParcelComponent implements OnInit {
  trackForm: FormGroup;
  trackingResult: any = null;
  isSearching = false;
  isLoading = false;

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private snackBar: MatSnackBar
  ) {
    this.trackForm = this.fb.group({
      trackingId: ['', [Validators.required]]
    });
  }

  ngOnInit(): void {}

  onTrack(): void {
    if (this.trackForm.valid) {
      this.isSearching = true;
      this.isLoading = true;
      const trackingId = this.trackForm.get('trackingId')?.value;
      
      this.bookingService.trackBooking(trackingId)
        .subscribe({
          next: (response: any) => {
            this.trackingResult = response;
            this.isSearching = false;
            this.isLoading = false;
          },
          error: (error: any) => {
            const errorMessage = error.error?.error || 'Tracking ID not found. Please check and try again.';
            this.snackBar.open(errorMessage, 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
            this.trackingResult = null;
            this.isSearching = false;
            this.isLoading = false;
          }
        });
    }
  }

  trackParcel(): void {
    this.onTrack();
  }

  isStatusCompleted(status: string): boolean {
    if (!this.trackingResult) return false;
    
    const statusOrder = ['BOOKED', 'PICKED', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED'];
    const currentIndex = statusOrder.indexOf(this.trackingResult.status);
    const checkIndex = statusOrder.indexOf(status);
    
    return checkIndex < currentIndex;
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

  resetForm(): void {
    this.trackForm.reset();
    this.trackingResult = null;
  }
}
