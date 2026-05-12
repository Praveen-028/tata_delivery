import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { BookingService } from '../../services/booking.service';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-book-parcel',
  templateUrl: './book-parcel.component.html',
  styleUrls: ['./book-parcel.component.scss']
})
export class BookParcelComponent implements OnInit {
  bookingForm: FormGroup;
  isSubmitting = false;
  isLoading = false;
  calculatedCost: number = 0;

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private userService: UserService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    this.bookingForm = this.fb.group({
      // Sender info (auto-filled)
      senderName: [{ value: '', disabled: true }],
      senderAddress: [{ value: '', disabled: true }],
      senderMobile: [{ value: '', disabled: true }],
      
      // Receiver details
      receiverName: ['', [Validators.required, Validators.maxLength(50)]],
      receiverAddress: ['', [Validators.required, Validators.maxLength(200)]],
      receiverCity: ['', [Validators.required]],
      receiverState: ['', [Validators.required]],
      receiverPin: ['', [Validators.required, Validators.pattern('^[0-9]{6}$')]],
      receiverMobile: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]],
      
      // Parcel details
      weight: ['', [Validators.required, Validators.min(0.1)]],
      content: ['', [Validators.required, Validators.maxLength(200)]],
      deliveryType: ['STANDARD', Validators.required],
      packingPreference: ['STANDARD', Validators.required],
      pickupTime: ['', Validators.required],
      dropTime: ['', Validators.required],
      
      // Payment
      paymentMethod: ['CARD', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadSenderInfo();
  }

  loadSenderInfo(): void {
    // Load sender info from user profile
    this.userService.getProfile().subscribe({
      next: (user: any) => {
        this.bookingForm.patchValue({
          senderName: user.name,
          senderAddress: `${user.addressLine1}, ${user.city}, ${user.state} - ${user.postalCode}`,
          senderMobile: user.mobile
        });
      },
      error: (error: any) => {
        console.error('Error loading user profile:', error);
      }
    });
  }

  calculateCost(): void {
    const weight = this.bookingForm.get('weight')?.value || 0;
    const deliveryType = this.bookingForm.get('deliveryType')?.value || 'STANDARD';
    
    this.bookingService.calculateCost(weight, deliveryType)
      .subscribe({
        next: (response: any) => {
          this.calculatedCost = response.cost;
        },
        error: (error: any) => {
          // Fallback calculation
          const baseRate = deliveryType === 'EXPRESS' ? 100 : 50;
          const weightCharges = Math.ceil(weight / 500) * 30;
          this.calculatedCost = baseRate + weightCharges;
        }
      });
  }

  onSubmit(): void {
    if (this.bookingForm.valid) {
      this.isSubmitting = true;
      
      const formData = { ...this.bookingForm.value };
      // Remove disabled fields from form data
      delete formData.senderName;
      delete formData.senderAddress;
      delete formData.senderMobile;
      
      this.bookingService.createBooking(formData)
        .subscribe({
          next: (response: any) => {
            this.snackBar.open(`Booking created successfully! Booking ID: ${response.booking.bookingId}`, 'Close', {
              duration: 5000,
              panelClass: ['success-snackbar']
            });
            this.router.navigate(['/customer/booking-history']);
          },
          error: (error: any) => {
            const errorMessage = error.error?.error || 'Failed to create booking. Please try again.';
            this.snackBar.open(errorMessage, 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
            this.isSubmitting = false;
          }
        });
    }
  }

  goToDashboard(): void {
    this.router.navigate(['/customer/dashboard']);
  }

  resetForm(): void {
    this.bookingForm.reset();
    this.calculatedCost = 0;
  }
}
