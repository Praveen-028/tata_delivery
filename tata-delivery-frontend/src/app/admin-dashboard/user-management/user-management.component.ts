import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MatTableDataSource } from '@angular/material/table';
import { MatSnackBar } from '@angular/material/snack-bar';

export interface User {
  userId: string;
  name: string;
  email: string;
  mobile: string;
  role: string;
  status: string;
  createdDate: string;
}

@Component({
  selector: 'app-user-management',
  templateUrl: './user-management.component.html',
  styleUrls: ['./user-management.component.scss']
})
export class UserManagementComponent implements OnInit {
  displayedColumns: string[] = ['userId', 'name', 'email', 'mobile', 'role', 'status', 'createdDate', 'actions'];
  dataSource = new MatTableDataSource<User>();
  isLoading = false;

  constructor(
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/admin/all-users')
      .subscribe({
        next: (response: any) => {
          this.dataSource.data = response;
          this.isLoading = false;
        },
        error: (error) => {
          this.snackBar.open('Failed to load users', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
          this.isLoading = false;
        }
      });
  }

  toggleUserStatus(userId: string, currentStatus: string): void {
    const newStatus = currentStatus === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
    
    this.http.put(`http://localhost:8080/api/admin/user-status/${userId}`, { status: newStatus })
      .subscribe({
        next: (response: any) => {
          this.snackBar.open(`User ${newStatus.toLowerCase()} successfully`, 'Close', {
            duration: 3000,
            panelClass: ['success-snackbar']
          });
          this.loadUsers();
        },
        error: (error) => {
          this.snackBar.open('Failed to update user status', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
        }
      });
  }

  getStatusClass(status: string): string {
    return status === 'ACTIVE' ? 'status-active' : 'status-inactive';
  }

  getRoleClass(role: string): string {
    return role === 'ADMIN' ? 'role-admin' : 'role-customer';
  }
}
