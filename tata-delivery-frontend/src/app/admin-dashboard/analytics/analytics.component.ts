import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-analytics',
  templateUrl: './analytics.component.html',
  styleUrls: ['./analytics.component.scss']
})
export class AnalyticsComponent implements OnInit {
  analyticsData: any = {};
  isLoading = false;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadAnalytics();
  }

  loadAnalytics(): void {
    this.isLoading = true;
    this.http.get('http://localhost:8080/api/admin/analytics')
      .subscribe({
        next: (response: any) => {
          this.analyticsData = response;
          this.isLoading = false;
        },
        error: (error) => {
          // Set default analytics if API fails
          this.analyticsData = {
            totalUsers: 0,
            totalBookings: 0,
            totalRevenue: 0,
            monthlyRevenue: [],
            bookingStatusDistribution: [],
            userGrowth: []
          };
          this.isLoading = false;
        }
      });
  }
}
