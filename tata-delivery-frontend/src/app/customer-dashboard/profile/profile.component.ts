import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {
  profileForm: FormGroup;
  passwordForm: FormGroup;
  isUpdating = false;
  isChangingPassword = false;
  isLoading = false;
  currentUser: any = null;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private snackBar: MatSnackBar,
    private authService: AuthService
  ) {
    this.profileForm = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(50)]],
      email: ['', [Validators.required, Validators.email]],
      mobile: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]],
      addressLine1: ['', Validators.required],
      addressLine2: [''],
      city: ['', Validators.required],
      state: ['', Validators.required],
      postalCode: ['', Validators.required]
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [
        Validators.required, 
        Validators.minLength(8),
        Validators.pattern('^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]')
      ]],
      confirmPassword: ['', Validators.required]
    }, { validator: this.passwordMatchValidator });
  }

  ngOnInit(): void {
    this.loadUserProfile();
  }

  loadUserProfile(): void {
    this.http.get('http://localhost:8080/api/user/profile')
      .subscribe({
        next: (user: any) => {
          this.currentUser = user;
          this.profileForm.patchValue(user);
        },
        error: (error) => {
          this.snackBar.open('Failed to load profile', 'Close', {
            duration: 3000,
            panelClass: ['error-snackbar']
          });
        }
      });
  }

  passwordMatchValidator(formGroup: FormGroup): void {
    const newPassword = formGroup.get('newPassword')?.value;
    const confirmPassword = formGroup.get('confirmPassword')?.value;
    
    if (newPassword !== confirmPassword) {
      formGroup.get('confirmPassword')?.setErrors({ passwordMismatch: true });
    } else {
      formGroup.get('confirmPassword')?.setErrors(null);
    }
  }

  updateProfile(): void {
    if (this.profileForm.valid) {
      this.isUpdating = true;
      
      this.http.put('http://localhost:8080/api/user/update-profile', this.profileForm.value)
        .subscribe({
          next: (response: any) => {
            this.snackBar.open('Profile updated successfully!', 'Close', {
              duration: 3000,
              panelClass: ['success-snackbar']
            });
            this.isUpdating = false;
          },
          error: (error) => {
            const errorMessage = error.error?.error || 'Failed to update profile. Please try again.';
            this.snackBar.open(errorMessage, 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
            this.isUpdating = false;
          }
        });
    }
  }

  changePassword(): void {
    if (this.passwordForm.valid) {
      this.isChangingPassword = true;
      
      const { currentPassword, newPassword } = this.passwordForm.value;
      
      this.http.post('http://localhost:8080/api/auth/change-password', { currentPassword, newPassword })
        .subscribe({
          next: (response: any) => {
            this.snackBar.open('Password changed successfully!', 'Close', {
              duration: 3000,
              panelClass: ['success-snackbar']
            });
            this.passwordForm.reset();
            this.isChangingPassword = false;
          },
          error: (error) => {
            const errorMessage = error.error?.error || 'Failed to change password. Please try again.';
            this.snackBar.open(errorMessage, 'Close', {
              duration: 3000,
              panelClass: ['error-snackbar']
            });
            this.isChangingPassword = false;
          }
        });
    }
  }

  getPasswordErrorMessage(): string {
    const control = this.passwordForm.get('newPassword');
    if (control?.hasError('required')) {
      return 'New password is required';
    }
    if (control?.hasError('minlength')) {
      return 'Password must be at least 8 characters long';
    }
    if (control?.hasError('pattern')) {
      return 'Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character';
    }
    return '';
  }

  logout(): void {
    this.authService.logout();
  }

  resetProfileForm(): void {
    if (this.currentUser) {
      this.profileForm.patchValue(this.currentUser);
    }
  }

  resetPasswordForm(): void {
    this.passwordForm.reset();
  }
}
