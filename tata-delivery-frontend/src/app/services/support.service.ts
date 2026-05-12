import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SupportTicket {
  ticketId?: string;
  userId?: string;
  subject: string;
  description: string;
  attachmentPath?: string;
  adminReply?: string;
  status?: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
  createdDate?: string;
  updatedDate?: string;
  resolvedDate?: string;
}

export interface SupportTicketResponse {
  message: string;
  ticket: SupportTicket;
}

@Injectable({
  providedIn: 'root'
})
export class SupportService {
  private apiUrl = '/api/support';

  constructor(private http: HttpClient) {}

  createTicket(ticket: SupportTicket): Observable<SupportTicketResponse> {
    const headers = this.getAuthHeaders();
    return this.http.post<SupportTicketResponse>(`${this.apiUrl}/create`, ticket, { headers });
  }

  getTicketById(ticketId: string): Observable<SupportTicket> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket>(`${this.apiUrl}/${ticketId}`, { headers });
  }

  getMyTickets(): Observable<SupportTicket[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket[]>(`${this.apiUrl}/my-tickets`, { headers });
  }

  getAllTickets(): Observable<SupportTicket[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket[]>(`${this.apiUrl}/all`, { headers });
  }

  updateTicketStatus(ticketId: string, status: string): Observable<SupportTicketResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<SupportTicketResponse>(`${this.apiUrl}/${ticketId}/status`, 
      { status }, { headers });
  }

  addAdminReply(ticketId: string, adminReply: string, status: string): Observable<SupportTicketResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<SupportTicketResponse>(`${this.apiUrl}/${ticketId}/reply`, 
      { adminReply, status }, { headers });
  }

  getTicketsByStatus(status: string): Observable<SupportTicket[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket[]>(`${this.apiUrl}/status/${status}`, { headers });
  }

  getUnresolvedTickets(): Observable<SupportTicket[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket[]>(`${this.apiUrl}/unresolved`, { headers });
  }

  getTodayTickets(): Observable<SupportTicket[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket[]>(`${this.apiUrl}/today`, { headers });
  }

  searchTickets(search: string): Observable<SupportTicket[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<SupportTicket[]>(`${this.apiUrl}/search?search=${search}`, { headers });
  }

  closeTicket(ticketId: string): Observable<SupportTicketResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<SupportTicketResponse>(`${this.apiUrl}/${ticketId}/close`, {}, { headers });
  }

  deleteTicket(ticketId: string): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.delete(`${this.apiUrl}/${ticketId}`, { headers });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }
}
