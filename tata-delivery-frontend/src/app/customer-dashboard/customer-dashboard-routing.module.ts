import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DashboardLayoutComponent } from '../layout/dashboard-layout/dashboard-layout.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { BookParcelComponent } from './book-parcel/book-parcel.component';
import { TrackParcelComponent } from './track-parcel/track-parcel.component';
import { BookingHistoryComponent } from './booking-history/booking-history.component';
import { PickupScheduleComponent } from './pickup-schedule/pickup-schedule.component';
import { SupportComponent } from './support/support.component';
import { ProfileComponent } from './profile/profile.component';

const routes: Routes = [
  {
    path: '',
    component: DashboardLayoutComponent,
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'book-parcel', component: BookParcelComponent },
      { path: 'track-parcel', component: TrackParcelComponent },
      { path: 'booking-history', component: BookingHistoryComponent },
      { path: 'pickup-schedule', component: PickupScheduleComponent },
      { path: 'support', component: SupportComponent },
      { path: 'profile', component: ProfileComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class CustomerDashboardRoutingModule { }
