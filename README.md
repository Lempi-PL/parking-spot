# Parking Spot Application - Documentation

## 🚀 1. Installation and Execution

### Requirements
*   **Java 21** installed on your machine.
*   (Optional) **IntelliJ IDEA** or **Maven** for building the project.

### Method 1: Running via IntelliJ (For Developers/Testers)
1.  Open the project in IntelliJ IDEA.
2.  Locate the main class: `src/main/java/com/example/parking/ParkingSpotApplication.java`.
3.  Click the **Run** button (green triangle) next to the main method.
4.  The application will start on **port 8080**. You will see the message `Started ParkingSpotApplication` in the console.

### Method 2: Running from a JAR file (For End Users)
1.  Open a terminal in the project folder and execute:
    ```bash
    mvn clean package
    ```
2.  In the `target folder`, you will find a `.jar` file (e.g., `parking-spot-0.0.1-SNAPSHOT.jar`).
3.  Run it using:
    ```bash
    java -jar target/parking-spot-0.0.1-SNAPSHOT.jar
    ```
4.  The application is ready for use.

---

## 🧠 2. System Business Logic

Before testing, it is important to understand the rules governing the parking lot:

### Entrance and Exit
* **Entrance:** The system automatically assigns the first available spot. If the vehicle has an active reservation, it assigns the reserved spot.
* **Exit:** Upon exit, the system calculates the fee based on the parking duration and sets the spot status to "Available".

### Reservations
*   A reservation is **a virtual lock** on a spot.
*   You cannot reserve a spot that is physically occupied by another vehicle (one that entered in standard mode).
*   You cannot reserve a spot that is already reserved by someone else for the same time.

### Vehicle Permissions
*   **VIP:** This status affects the payment system – the vehicle receives a 50% discount on parking fees.
*   **Blacklist:** A vehicle on the blacklist **CANNOT** enter the parking lot. The system will reject the entrance attempt with an error.

### Evacuation Mode
*   An administrator can enable "Evacuation" (global flag).
*   When this mode is active: **no vehicle can enter**.
*   This allows the parking lot to be blocked in case of failure or danger.

---

## 🗑️ 3. Data Reset

he application uses an H2 file-based database. The database file is located in the project's root directory: `./data/parkingdb.mv.db`.

**How to clear data (reset to initial state)?**
1.  Stop the application (Ctrl+C in terminal or red square in IntelliJ).
2.  Delete the `data` folder from the main project directory.
3.  Restart the application.
4.  The system will automatically detect the missing database and recreate it with 10 empty parking spots and default rates.

---

## 📖 4. API User Manual

The system does not have a Graphical User Interface (GUI). Operations are performed via HTTP requests (REST API).

### Testing Tools
I recommend using a terminal with curl (`Linux/macOS/Git Bash`) or the **Postman** application.

### Basic Endpoints

#### 1. Vehicle Entrance
```bash
curl -X POST http://localhost:8080/api/parking/enter/WA12345
```
    Response: Entrance successful. Spot No: 1. Start: [date]...
    
    Error: No available spots! or Vehicle is blacklisted!

#### 2. Vehicle Exit and Payment
```bash
curl -X POST http://localhost:8080/api/parking/exit/WA12345
```
    Response: Exit completed. Amount due: 10.00 $.

#### 3. Setting VIP Status
```bash
# Enable VIP (true) for a vehicle
curl -X POST http://localhost:8080/api/parking/admin/vip/WA12345/true
# Disable VIP
curl -X POST http://localhost:8080/api/parking/admin/vip/WA12345/false
```
#### 4. Adding to Blacklist
```bash
curl -X POST http://localhost:8080/api/parking/admin/blacklist/WA12345/true
```
    Effect: Any entrance attempt by this vehicle will be rejected.

#### 5. Spot Reservation
```bash
# Reserve Spot No 1 for vehicle "CEO" for 60 minutes
curl -X POST http://localhost:8080/api/parking/admin/reserve/PREZES/1/60
```
    Warning: If the spot is physically occupied or already reserved, the system will return an error.

#### 6. Evacuation Management
```bash
# Enable evacuation mode (block entrances)
curl -X POST http://localhost:8080/api/parking/emergency/true
# Disable evacuation mode
curl -X POST http://localhost:8080/api/parking/emergency/false
```

## 5.💡 H2 Console (Database Preview)

### If you want to see exactly what is saved in the database (tables, tickets, reservations):
    1.Open your browser.
    2. Go to: http://localhost:8080/h2-console
    3. Set the JDBC URL to: jdbc:h2:file:./data/parkingdb
    4. Click Connect.
    5. You will be able to browse tables (vehicles, tickets, reservations) and perform SQL queries manually. 

### Response Coding (HTTP Status)
* **200 OK:** Everything succeeded.
* **400 Bad Request:** Something went wrong (e.g., no space, car is blacklisted, spot occupied). The error details will be in the response.
     


