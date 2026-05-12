import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableDataSource } from '@angular/material/table';

@Component({
  selector: 'app-support',
  templateUrl: './support.component.html',
  styleUrls: ['./support.component.scss']
})
export class SupportComponent implements OnInit {
  supportForm: FormGroup;
  supportTickets: any[] = [];
  isSubmitting = false;
  isLoading = false;
  dataSource: any;
  displayedColumns: string[] = ['ticketId', 'subject', 'priority', 'status', 'createdDate', 'lastUpdated', 'actions'];

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {
    this.supportForm = this.fb.group({
      subject: ['', [Validators.required, Validators.maxLength(100)]],
      priority: ['MEDIUM', Validators.required],
      description: ['', [Validators.required, Validators.maxLength(500)]]
    });
    this.dataSource = new MatTableDataSource(this.supportTickets);
  }

  ngOnInit(): void {
    this.loadSupportTickets();
  }

  loadSupportTickets(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/support/my-tickets')
      .subscribe({
        next: (response: any) => {
          this.supportTickets = response;
          this.dataSource.data = this.supportTickets;
          this.isLoading = false;
        },
        error: (error) => {
          this.snackBar.open('Failed to load support tickets', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
          this.isLoading = false;
        }
      });
  }

  loadTickets(): void {
    this.loadSupportTickets();
  }

  viewTicketDetails(ticket: any): void {
    // Implementation for viewing ticket details
    console.log('Viewing ticket details:', ticket);
  }

  onSubmit(): void {
    if (this.supportForm.valid) {
      this.isSubmitting = true;
      
      this.http.post('http://localhost:8080/api/support/create-ticket', this.supportForm.value)
        .subscribe({
          next: (response: any) => {
            this.snackBar.open('Support ticket created successfully!', 'Close', {
              duration: 3000,
              panelClass: ['success-snackbar']
            });
            this.supportForm.reset();
            this.loadSupportTickets();
            this.isSubmitting = false;
          },
          error: (error) => {
            const errorMessage = error.error?.error || 'Failed to create support ticket. Please try again.';
            this.snackBar.open(errorMessage, 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
            this.isSubmitting = false;
          }
        });
    }
  }

  submitTicket(): void {
    this.onSubmit();
  }

  getStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'OPEN': 'status-open',
      'IN_PROGRESS': 'status-progress',
      'RESOLVED': 'status-resolved',
      'CLOSED': 'status-closed'
    };
    return statusMap[status] || 'status-default';
  }

  resetForm(): void {
    this.supportForm.reset();
  }
}
