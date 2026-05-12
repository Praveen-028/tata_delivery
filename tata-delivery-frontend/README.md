# TATA Delivery - Smart Parcel Management System

A comprehensive full-stack parcel delivery management system built with Spring Boot backend and Angular frontend, featuring modern UI design with glassmorphism effects and enterprise-grade security.

## 🚀 Features

### Customer Features
- **User Registration & Authentication**: Secure login, registration, and password management
- **Parcel Booking**: Easy parcel booking with real-time cost calculation
- **Real-time Tracking**: Track parcels with live status updates
- **Booking History**: View and manage all past and current bookings
- **Pickup Scheduling**: Schedule parcel pickups at convenient times
- **Support System**: Create and track support tickets
- **Profile Management**: Update personal information and change passwords

### Admin Features
- **User Management**: Manage user accounts, activate/deactivate users
- **Booking Management**: View and update booking statuses
- **Support Ticket Management**: Handle customer support requests
- **Analytics Dashboard**: Comprehensive analytics and reporting
- **System Monitoring**: Real-time system statistics and metrics

### Technical Features
- **JWT Authentication**: Secure token-based authentication
- **Role-based Access Control**: Customer and Admin role management
- **Modern UI Design**: Glassmorphism effects with responsive design
- **Real-time Updates**: Live status tracking and notifications
- **Email Integration**: Automated email notifications
- **Database Integration**: JPA/Hibernate with Apache Derby
- **RESTful APIs**: Well-structured API endpoints

## 🛠️ Technology Stack

### Backend
- **Java 17+**
- **Spring Boot 3.x**
- **Spring Security** (JWT Authentication)
- **Spring Data JPA** (Hibernate)
- **Apache Derby Database** (Embedded Mode)
- **JavaMailSender** (Email Service)
- **Maven** (Build Tool)

### Frontend
- **Angular 16+**
- **TypeScript**
- **Angular Material** (UI Components)
- **RxJS** (Reactive Programming)
- **SCSS** (Styling)
- **Responsive Design**

## 📋 Prerequisites

- Java 17 or higher
- Node.js 16+ and npm
- Maven 3.6+
- Apache Derby (included with Spring Boot)

## 🚀 Installation & Setup

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd tata-delivery-backend
   ```

2. **Configure Database**
   - Apache Derby database is pre-configured in embedded mode
   - Database will be created automatically on first run
   - No external database setup required

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **API Documentation**
   - Swagger UI available at: `http://localhost:8080/swagger-ui.html`

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd tata-delivery-frontend
   ```

2. **Install Dependencies**
   ```bash
   npm install
   ```

3. **Run Development Server**
   ```bash
   ng serve
   ```

4. **Access Application**
   - Frontend: `http://localhost:4200`
   - Backend API: `http://localhost:8080/api`

## 🏗️ Project Structure

```
tata-delivery-frontend/
├── src/
│   ├── app/
│   │   ├── auth/                 # Authentication module
│   │   ├── landing/              # Landing page module
│   │   ├── layout/               # Shared dashboard layout
│   │   │   ├── header/           # Fixed header component
│   │   │   ├── sidebar/          # Collapsible sidebar
│   │   │   └── dashboard-layout/ # Main layout wrapper
│   │   ├── customer-dashboard/   # Customer dashboard
│   │   ├── admin-dashboard/      # Admin dashboard
│   │   ├── services/             # Angular services
│   │   ├── guards/               # Route guards
│   │   ├── interceptors/         # HTTP interceptors
│   │   ├── app-routing.module.ts # Root routing
│   │   └── app.module.ts         # Root module
│   ├── assets/                   # Static assets
│   ├── styles.scss              # Global styles
│   └── index.html               # Main HTML
├── angular.json                  # Angular configuration
├── package.json                  # Dependencies
└── README.md                     # This file
```

## 🔐 Authentication & Security

- **JWT Token-based Authentication**
- **Password Encryption** with BCrypt
- **Role-based Access Control**
- **HTTP Interceptors** for automatic token handling
- **Route Guards** for protected routes

### Default Admin Credentials
- **User ID**: ADMIN001
- **Password**: admin123

## 📊 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `POST /api/auth/forgot-password` - Password reset request
- `POST /api/auth/reset-password` - Password reset

### Booking Management
- `POST /api/booking/create-booking` - Create new booking
- `GET /api/booking/booking-history` - Get booking history
- `GET /api/booking/calculate-cost` - Calculate delivery cost
- `PUT /api/booking/booking-status/{id}` - Update booking status

### Admin Endpoints
- `GET /api/admin/dashboard-stats` - Dashboard statistics
- `GET /api/admin/all-users` - Get all users
- `GET /api/admin/all-bookings` - Get all bookings
- `GET /api/admin/all-tickets` - Get all support tickets

## 🎨 UI/UX Features

### Modern Design Elements
- **Glassmorphism Effects**: Frosted glass appearance with backdrop filters
- **Smooth Animations**: Fade-in, slide-up, and hover effects
- **Responsive Design**: Mobile-first approach
- **Color Scheme**: TATA Yellow (#FFC107) primary color
- **Material Design**: Angular Material components

### Dashboard Layout Structure
- **Fixed Header**: Contains app logo, title, username display, and logout button
- **Collapsible Sidebar**: Context-sensitive menu with icons for navigation
- **Main Content Area**: Dynamic content loading with router outlet
- **Responsive Behavior**: Auto-collapse sidebar on small screens
- **User Experience**: Welcome message with dynamic username display

### Sidebar Navigation
**Customer Dashboard Menu:**
- Dashboard Home
- Book Parcel
- Track Parcel
- Booking History
- Pickup Scheduling
- Support
- My Profile
- Logout

**Admin Dashboard Menu:**
- Dashboard Home
- User Management
- Booking Management
- Delivery Status Updates
- Pickup Management
- Payments
- Support Tickets
- Logout

### User Experience
- **Intuitive Navigation**: Easy-to-use navigation structure
- **Real-time Feedback**: Loading states and success/error messages
- **Form Validation**: Client-side and server-side validation
- **Accessibility**: ARIA labels and keyboard navigation

## 🧪 Testing

### Backend Tests
```bash
mvn test
```

### Frontend Tests
```bash
ng test
ng e2e
```

## 📱 Responsive Design

The application is fully responsive and works seamlessly across:
- **Desktop** (1200px+)
- **Tablet** (768px - 1199px)
- **Mobile** (320px - 767px)

## 🚀 Deployment

### Backend Deployment
1. Build JAR file: `mvn clean package`
2. Deploy to application server or cloud platform
3. Configure environment variables for database and email

### Frontend Deployment
1. Build for production: `ng build --prod`
2. Deploy to web server or CDN
3. Configure API endpoint in environment files

## 📈 Performance Optimization

- **Lazy Loading**: Modules loaded on demand
- **Code Splitting**: Optimized bundle sizes
- **Image Optimization**: Compressed and optimized images
- **Caching**: HTTP caching strategies
- **Database Indexing**: Optimized database queries

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and inquiries:
- **Email**: support@tatadelivery.com
- **Phone**: +91-XXXXXXXXXX
- **Website**: www.tatadelivery.com

## 🔄 Version History

- **v1.0.0** - Initial release with core features
- **v1.1.0** - Added analytics dashboard
- **v1.2.0** - Enhanced UI/UX with glassmorphism effects
- **v1.3.0** - Improved mobile responsiveness

## 🏆 Acknowledgments

- **TATA Group** for the brand identity and inspiration
- **Angular Team** for the amazing framework
- **Spring Team** for the robust backend framework
- **Material Design Team** for the UI components

---

**TATA Delivery - Delivering Excellence, One Parcel at a Time!** 🚚✨
