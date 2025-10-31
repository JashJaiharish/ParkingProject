# Smart Parking Management System

A digital platform designed to simplify and automate parking area management with real-time slot tracking, automated billing, and comprehensive reporting.

## Overview

The Smart Parking Management System enables easy tracking of parking slots, vehicle entries and exits, and fee calculation through a single integrated dashboard. It manages two separate parking zones:

- **Car Zone**: 30 parking slots (5 rows × 6 columns)
- **Bike Zone**: 20 parking slots (4 rows × 5 columns)

Each slot has a live status:
- 🟢 **Available** - Slot is free
- 🔴 **Occupied** - Vehicle is parked
- 🟡 **Reserved** - Slot is reserved

## Features

### Core Operations

1. **Vehicle Entry**
   - Record vehicle number and type
   - Automatic slot assignment (nearest available)
   - Unique ticket generation
   - Real-time entry recording

2. **Vehicle Exit**
   - Ticket-based exit processing
   - Automated fee calculation based on duration and vehicle type
   - Lost ticket handling with penalty fees
   - Payment processing and slot release

3. **Slot Reservation**
   - Advanced slot booking with time windows
   - Automatic reservation expiration
   - Conflict detection

4. **Lost Ticket Handling**
   - Vehicle lookup by license plate
   - Fixed penalty fee (₹100)
   - Exit processing as normal

5. **Vehicle Type-Based Pricing**
   - Cars: ₹50.00 per hour
   - Bikes: ₹20.00 per hour
   - Fees rounded to nearest ₹0.50

### Admin Features

- **Daily Reports**: Total earnings, vehicle counts, average duration
- **Analytics**: Slot usage rates, vehicle distribution
- **Charts**: Earnings trends, vehicle distribution (cars vs bikes)
- **Data Export**: Report export to files

### User Roles

- **Admin**: Full access to reports, analytics, and system configuration
- **Attendant**: Entry/exit operations, reservations, real-time dashboard

## Technology Stack

- **Backend**: Java 11+
- **Frontend**: Java Swing (Desktop GUI)
- **Database**: MySQL 5.7+
- **Build Tool**: Maven
- **Connection Pooling**: HikariCP 5.0.1
- **Password Hashing**: BCrypt (jbcrypt)
- **JDBC**: MySQL Connector/J 8.0.32

## Project Structure

```
ParkingProject/
├── pom.xml                           # Maven configuration
├── src/
│   ├── main/
│   │   ├── java/com/parking/
│   │   │   ├── ParkingManagementApp.java          # Main entry point
│   │   │   ├── ui/
│   │   │   │   ├── MainWindow.java
│   │   │   │   ├── screens/
│   │   │   │   │   ├── LoginScreen.java
│   │   │   │   │   ├── AttendantDashboard.java
│   │   │   │   │   └── AdminDashboard.java
│   │   │   │   └── components/
│   │   │   │       └── SlotStatusPanel.java
│   │   │   ├── service/
│   │   │   │   ├── UserService.java
│   │   │   │   ├── VehicleService.java
│   │   │   │   ├── SlotService.java
│   │   │   │   ├── PricingService.java
│   │   │   │   ├── TicketService.java
│   │   │   │   ├── ReservationService.java
│   │   │   │   └── ReportingService.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── VehicleRepository.java
│   │   │   │   ├── SlotRepository.java
│   │   │   │   ├── TicketRepository.java
│   │   │   │   ├── ReservationRepository.java
│   │   │   │   ├── PricingRepository.java
│   │   │   │   └── TransactionRepository.java
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── Vehicle.java
│   │   │   │   ├── ParkingSlot.java
│   │   │   │   ├── Ticket.java
│   │   │   │   ├── Reservation.java
│   │   │   │   ├── Pricing.java
│   │   │   │   ├── Transaction.java
│   │   │   │   └── enums/
│   │   │   │       ├── VehicleType.java
│   │   │   │       ├── SlotStatus.java
│   │   │   │       ├── UserRole.java
│   │   │   │       ├── VehicleStatus.java
│   │   │   │       └── PaymentStatus.java
│   │   │   ├── util/
│   │   │   │   ├── DatabaseConnection.java
│   │   │   │   ├── PasswordHasher.java
│   │   │   │   ├── SessionManager.java
│   │   │   │   └── Constants.java
│   │   │   └── exception/
│   │   │       ├── ParkingException.java
│   │   │       ├── SlotNotAvailableException.java
│   │   │       ├── InvalidTicketException.java
│   │   │       └── AuthenticationException.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── database/
│   │           └── schema.sql
│   └── test/
│       └── java/com/parking/
└── .gitignore
```

## Prerequisites

- Java Development Kit (JDK) 11 or higher
- MySQL Server 5.7+
- Maven 3.6+
- Git

## Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd ParkingProject
```

### 2. Setup MySQL Database

```bash
# Create database and tables using the schema script
mysql -u root -p < src/main/resources/database/schema.sql
```

### 3. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/parking_db
db.username=parking_user
db.password=parking_password
db.pool.size=10
db.connection.timeout=30000
```

### 4. Build the Project

```bash
mvn clean package
```

This creates `target/ParkingManagementApp.jar`

### 5. Run the Application

```bash
java -jar target/ParkingManagementApp.jar
```

## Database Schema

The system uses 7 main tables:

- **users**: User credentials and roles
- **parking_slots**: All parking slots with status tracking
- **vehicles**: Vehicle entry/exit records
- **tickets**: Unique parking tickets
- **reservations**: Slot reservations with time windows
- **pricing**: Vehicle type pricing rules
- **transactions**: Payment and penalty records

See `src/main/resources/database/schema.sql` for complete schema.

## Default Credentials

For testing:
- **Admin**: Username: `admin`, Password: `admin123`
- **Attendant**: Username: `attendant`, Password: `attendant123`

Note: In production, change these credentials and use environment variables for secrets.

## Key Constants

All configurable values are in `util/Constants.java`:

- Car hourly rate: ₹50.00
- Bike hourly rate: ₹20.00
- Lost ticket penalty: ₹100.00
- Fee rounding precision: ₹0.50
- Dashboard refresh interval: 2 seconds
- Reservation expiration check: Every 5 minutes

## Error Handling

The system includes comprehensive error handling:

- Database connection failures
- Invalid ticket lookups
- Slot unavailability
- Authentication failures
- Duplicate vehicle entries
- Lost ticket scenarios

## Security Features

- Passwords stored as BCrypt hashes (never plain text)
- SQL injection prevention via prepared statements
- Session management with automatic logout
- Role-based access control (ADMIN/ATTENDANT)
- Input validation on all user fields

## Building & Deployment

### Build JAR with Dependencies

```bash
mvn clean package
# Creates ParkingManagementApp.jar with all dependencies
```

### System Requirements for Running

- Java 11+ runtime
- MySQL server with parking_db database
- 512MB RAM minimum
- Network access to MySQL server

## Development Notes

### Code Style

- Follow Java naming conventions
- Use meaningful variable names
- Add comments for complex logic
- One responsibility per class

### Adding New Features

1. Define database schema changes in schema.sql
2. Create model classes
3. Implement repository layer
4. Add service business logic
5. Create UI components
6. Update Constants.java if needed

### Testing

When adding features, test:
- Database operations (CRUD)
- Service layer logic
- Edge cases and error conditions
- UI responsiveness
- Database transactions

## Troubleshooting

### Database Connection Failed
- Ensure MySQL server is running
- Verify database name: `parking_db`
- Check username/password in application.properties
- Verify JDBC URL format

### Application Crashes on Startup
- Check database is initialized with schema
- Verify all required tables exist
- Check application.properties configuration
- Look at console for detailed error messages

### UI Layout Issues
- Ensure window size is adequate
- Restart application if display is corrupted
- Check Java version compatibility

## Future Enhancements

- Email/SMS notifications for reservations
- Mobile app integration via REST API
- Real-time occupancy notifications
- Dynamic pricing based on demand
- Vehicle pre-registration system
- QR code-based tickets
- Integration with payment gateways
- Multi-location support

## License

This project is proprietary and for educational purposes.

## Support

For issues or questions, refer to the documentation or contact the development team.

---

**Version**: 1.0.0
**Last Updated**: October 2024
