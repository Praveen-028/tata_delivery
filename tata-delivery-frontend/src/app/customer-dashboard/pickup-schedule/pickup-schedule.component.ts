import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableDataSource } from '@angular/material/table';

@Component({
  selector: 'app-pickup-schedule',
  templateUrl: './pickup-schedule.component.html',
  styleUrls: ['./pickup-schedule.component.scss']
})
export class PickupScheduleComponent implements OnInit {
  scheduleForm: FormGroup;
  pickupForm: FormGroup;
  scheduledPickups: any[] = [];
  isSubmitting = false;
  isLoading = false;
  dataSource: any;
  displayedColumns: string[] = ['pickupId', 'bookingId', 'pickupDate', 'pickupTime', 'pickupAddress', 'status', 'actions'];

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {
    this.scheduleForm = this.fb.group({
      bookingId: ['', Validators.required],
      pickupDate: ['', Validators.required],
      pickupTime: ['', Validators.required],
      pickupAddress: ['', Validators.required],
      contactPhone: ['', Validators.required],
      specialInstructions: ['']
    });
    
    this.pickupForm = this.scheduleForm;
    this.dataSource = new MatTableDataSource(this.scheduledPickups);
  }

  ngOnInit(): void {
    this.loadScheduledPickups();
  }

  loadScheduledPickups(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/booking/pickup-schedule')
      .subscribe({
        next: (response: any) => {
          this.scheduledPickups = response;
          this.dataSource.data = this.scheduledPickups;
          this.isLoading = false;
        },
        error: (error) => {
          this.snackBar.open('Failed to load pickup schedules', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
          this.isLoading = false;
        }
      });
  }

  onSubmit(): void {
    if (this.scheduleForm.valid) {
      this.isSubmitting = true;
      
      this.http.post('http://localhost:8080/api/booking/schedule-pickup', this.scheduleForm.value)
        .subscribe({
          next: (response: any) => {
            this.snackBar.open('Pickup scheduled successfully!', 'Close', {
              duration: 3000,
              panelClass: ['success-snackbar']
            });
            this.scheduleForm.reset();
            this.loadScheduledPickups();
            this.isSubmitting = false;
          },
          error: (error) => {
            const errorMessage = error.error?.error || 'Failed to schedule pickup. Please try again.';
            this.snackBar.open(errorMessage, 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
            this.isSubmitting = false;
          }
        });
    }
  }

  schedulePickup(): void {
    this.onSubmit();
  }

  cancelSchedule(pickupId: string): void {
    this.http.delete(`http://localhost:8080/api/booking/cancel-pickup/${pickupId}`)
      .subscribe({
        next: (response: any) => {
          this.snackBar.open('Pickup cancelled successfully!', 'Close', {
            duration: 3000,
            panelClass: ['success-snackbar']
          });
          this.loadScheduledPickups();
        },
        error: (error) => {
          this.snackBar.open('Failed to cancel pickup', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
        }
      });
  }

  cancelPickup(pickupId: string): void {
    this.cancelSchedule(pickupId);
  }

  getStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'SCHEDULED': 'status-scheduled',
      'COMPLETED': 'status-completed',
      'CANCELLED': 'status-cancelled'
    };
    return statusMap[status] || 'status-default';
  }

  resetForm(): void {
    this.scheduleForm.reset();
  }
}
