# Smart Parking Allocation System - Beginner Friendly Version

## Overview
A simple Java Spring Boot system for parking spot allocation. Perfect for beginners to learn Java, Spring Boot, and REST APIs. Uses H2 in-memory database and simple Java synchronization for easy setup.

## Technology Stack - Beginner Friendly
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.0
- **Database**: H2 (in-memory, no setup needed)
- **Locking**: Java synchronized blocks (simple threading)
- **ORM**: JPA/Hibernate
- **Build Tool**: Maven

## No External Dependencies Required!
Everything runs locally with no need for PostgreSQL, Redis, or cloud services.

## Quick Start for Beginners

### Prerequisites
- Java 17+ (comes with most Linux distributions)
- Maven 3.6+ (install with: `sudo pacman -S maven` on Arch Linux)

### Run the Application
1. **Open terminal in project folder:**
   ```bash
   cd /path/to/AutoParking
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

That's it! The application will start on http://localhost:8080

## API Endpoints

### Allocate a Parking Spot
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"vehicleType":"STANDARD","customerType":"REGULAR"}' \
  http://localhost:8080/parking/allocate
```

### Release a Parking Spot
```bash
curl -X PUT http://localhost:8080/parking/L1-001/release
```

### Get System Status
```bash
curl http://localhost:8080/parking/status
```

### Get Spot Suggestions
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"vehicleType":"SUV","customerType":"VIP","preferredLevel":1}' \
  http://localhost:8080/parking/suggestions?limit=3
```

## How It Works

### Parking Allocation Logic
1. **Customer Types**: REGULAR, VIP, HANDICAPPED
2. **Vehicle Types**: COMPACT, STANDARD, SUV
3. **Spot Types**: COMPACT, STANDARD, HANDICAPPED, VIP
4. **Algorithm**: Finds closest available spot matching customer requirements

### Concurrency Control
Uses Java `synchronized` blocks to prevent double-booking when multiple customers allocate simultaneously.

### Data Storage
- 100 parking spots across 3 levels
- Spots are created automatically when the app starts
- All data is stored in memory (lost when app restarts)

## Code Structure for Beginners

```
src/main/java/com/parking/
├── AutoParkingApplication.java     # Main application class
├── controller/
│   └── ParkingController.java      # REST API endpoints
├── model/
│   ├── Customer.java               # Customer data (vehicle type, customer type)
│   └── ParkingSpot.java            # Parking spot data (id, level, type, distance)
├── repository/
│   └── ParkingSpotRepository.java  # Database access (simple JPA)
└── service/
    └── ParkingAllocationService.java # Business logic (allocation algorithm)
```

## Learning Points

- **REST APIs**: How to create HTTP endpoints with Spring Boot
- **Database**: Basic JPA usage with H2 database
- **Concurrency**: Thread safety with synchronized blocks
- **Algorithms**: Simple sorting and filtering logic
- **Spring Boot**: Dependency injection and configuration

## Testing the System

1. **Start the app**: `mvn spring-boot:run`
2. **Check status**: Visit http://localhost:8080/parking/status
3. **Allocate spots**: Use curl commands above
4. **Try concurrency**: Open multiple terminals and allocate simultaneously

## Next Steps for Learning

1. Add more customer types or spot types
2. Implement reservation system
3. Add time-based pricing
4. Create a simple web interface
5. Add unit tests

---

*This simplified version is perfect for learning Java and Spring Boot basics without complex infrastructure setup.*
