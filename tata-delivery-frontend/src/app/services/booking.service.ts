import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Booking {
  bookingId?: string;
  trackingId?: string;
  userId?: string;
  receiverName: string;
  receiverAddress: string;
  receiverCity: string;
  receiverState: string;
  receiverPin: string;
  receiverMobile: string;
  parcelWeight: number;
  parcelDescription: string;
  deliveryType: 'STANDARD' | 'EXPRESS';
  pickupTime?: string;
  dropTime?: string;
  packingPreference?: string;
  amount?: number;
  paymentMethod: 'CARD' | 'UPI' | 'NET_BANKING';
  status?: 'BOOKED' | 'PICKED_UP' | 'IN_TRANSIT' | 'OUT_FOR_DELIVERY' | 'DELIVERED' | 'CANCELLED';
  bookingDate?: string;
  updatedDate?: string;
}

export interface BookingResponse {
  message: string;
  booking: Booking;
}

export interface TrackingResponse {
  trackingId: string;
  bookingId: string;
  status: string;
  receiverName: string;
  receiverCity: string;
  receiverState: string;
  bookingDate: string;
  pickupTime?: string;
  dropTime?: string;
}

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  private apiUrl = '/api/booking';

  constructor(private http: HttpClient) {}

  createBooking(booking: Booking): Observable<BookingResponse> {
    const headers = this.getAuthHeaders();
    return this.http.post<BookingResponse>(`${this.apiUrl}/create`, booking, { headers });
  }

  getBookingById(bookingId: string): Observable<Booking> {
    const headers = this.getAuthHeaders();
    return this.http.get<Booking>(`${this.apiUrl}/${bookingId}`, { headers });
  }

  trackBooking(trackingId: string): Observable<TrackingResponse> {
    return this.http.get<TrackingResponse>(`${this.apiUrl}/track/${trackingId}`);
  }

  getMyBookings(): Observable<Booking[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Booking[]>(`${this.apiUrl}/my-bookings`, { headers });
  }

  getAllBookings(): Observable<Booking[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Booking[]>(`${this.apiUrl}/all`, { headers });
  }

  updateBookingStatus(bookingId: string, status: string): Observable<BookingResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<BookingResponse>(`${this.apiUrl}/${bookingId}/status`, { status }, { headers });
  }

  updateSchedule(bookingId: string, pickupTime: string, dropTime: string): Observable<BookingResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<BookingResponse>(`${this.apiUrl}/${bookingId}/schedule`, 
      { pickupTime, dropTime }, { headers });
  }

  cancelBooking(bookingId: string): Observable<BookingResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<BookingResponse>(`${this.apiUrl}/${bookingId}/cancel`, {}, { headers });
  }

  calculateCost(weight: number, deliveryType: string): Observable<{ cost: number }> {
    return this.http.post<{ cost: number }>(`${this.apiUrl}/calculate-cost`, 
      { weight, deliveryType });
  }

  getBookingsByStatus(status: string): Observable<Booking[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Booking[]>(`${this.apiUrl}/status/${status}`, { headers });
  }

  getTodayBookings(): Observable<Booking[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Booking[]>(`${this.apiUrl}/today`, { headers });
  }

  searchBookings(query: string): Observable<Booking[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Booking[]>(`${this.apiUrl}/search?query=${query}`, { headers });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }
}
