import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MatTableDataSource } from '@angular/material/table';
import { MatSnackBar } from '@angular/material/snack-bar';

export interface SupportTicket {
  ticketId: string;
  userId: string;
  subject: string;
  description: string;
  status: string;
  createdDate: string;
  adminReply?: string;
}

@Component({
  selector: 'app-support-tickets',
  templateUrl: './support-tickets.component.html',
  styleUrls: ['./support-tickets.component.scss']
})
export class SupportTicketsComponent implements OnInit {
  displayedColumns: string[] = ['ticketId', 'userId', 'subject', 'status', 'createdDate', 'actions'];
  dataSource = new MatTableDataSource<SupportTicket>();
  isLoading = false;
  selectedTicket: SupportTicket | null = null;
  replyText: string = '';

  constructor(
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadTickets();
  }

  loadTickets(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/admin/all-tickets')
      .subscribe({
        next: (response: any) => {
          this.dataSource.data = response;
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

  updateTicketStatus(ticketId: string, newStatus: string): void {
    this.http.put(`http://localhost:8080/api/admin/ticket-status/${ticketId}`, { status: newStatus })
      .subscribe({
        next: (response: any) => {
          this.snackBar.open('Ticket status updated successfully', 'Close', {
            duration: 3000,
            panelClass: ['success-snackbar']
          });
          this.loadTickets();
        },
        error: (error) => {
          this.snackBar.open('Failed to update ticket status', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
        }
      });
  }

  replyToTicket(ticket: SupportTicket): void {
    this.selectedTicket = ticket;
    this.replyText = ticket.adminReply || '';
  }

  submitReply(): void {
    if (this.selectedTicket && this.replyText.trim()) {
      this.http.put(`http://localhost:8080/api/admin/ticket-reply/${this.selectedTicket.ticketId}`, { 
        reply: this.replyText 
      })
        .subscribe({
          next: (response: any) => {
            this.snackBar.open('Reply sent successfully', 'Close', {
              duration: 3000,
              panelClass: ['success-snackbar']
            });
            this.selectedTicket = null;
            this.replyText = '';
            this.loadTickets();
          },
          error: (error) => {
            this.snackBar.open('Failed to send reply', 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
          }
        });
    }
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

  cancelReply(): void {
    this.selectedTicket = null;
    this.replyText = '';
  }
}
