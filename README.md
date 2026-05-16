# Ethiopia EV Charging System

## 1. Application Overview
The Ethiopia EV Charging System is a comprehensive, role-based desktop application designed to manage electric vehicle charging infrastructure. It bridges the gap between EV drivers, charging station owners, and system administrators, providing an end-to-end ecosystem for managing charging sessions, tracking revenue, and educating users about EV technology. 

## 2. Architecture & Tech Stack
*   **Language:** Java 
*   **GUI Framework:** JavaFX
*   **Database:** Oracle Database (via JDBC)
*   **Architecture:** Model-View-Controller (MVC) inspired, with role-based routing. The `DatabaseHelper` acts as the centralized Data Access Object (DAO) interacting with the Oracle backend, while JavaFX classes handle the Views and Controllers.

## 3. Step-by-Step Execution Flow (How it Works)

1.  **Application Launch:** The program starts in `Main.java` which initializes the JavaFX `Application` lifecycle.
2.  **Login/Registration:** The user is presented with a login screen. New users can create an account (Driver or Owner) via the registration dialog. 
3.  **Authentication:** When the user enters their credentials, `Main.java` calls `DatabaseHelper.authenticate()`. The database checks the credentials and returns the user's assigned role (`ADMIN`, `OWNER`, or `DRIVER`).
4.  **Role-Based Routing:** Based on the role returned, the application closes the login window and launches the appropriate dashboard:
    *   `ADMIN` -> Launches `AdminInterface`
    *   `OWNER` -> Launches `OwnerInterface`
    *   `DRIVER` -> Launches `DriverInterface`
5.  **Session & Interaction:** 
    *   Drivers can start/stop charging, view the map, or update their profile.
    *   Owners can add new charging stations to the network and monitor revenue.
    *   Admins oversee the entire system, registering new partners and managing accounts.
6.  **Database Synchronization:** Every action (starting a charge, updating a profile, adding a station) makes an immediate JDBC call through `DatabaseHelper.java` to ensure all data is persisted in real-time in the Oracle database.

## 4. Detailed Class Breakdown (From Beginning to End)

### 4.1 Entry Point & Core
*   **`Main.java`**
    *   **Purpose:** The entry point of the program. 
    *   **Operation:** Sets up the initial JavaFX Stage. It builds the login UI, handles user credential submission, invokes the database authentication, and routes the user to their specific interface based on their role. It also contains the UI logic for registering new accounts.

### 4.2 Database & Data Access
*   **`DatabaseHelper.java`**
    *   **Purpose:** The core data layer connecting the Java application to the Oracle database.
    *   **Operation:** Uses JDBC (`oracle.jdbc.driver.OracleDriver`) to perform all CRUD operations. It manages secure connections and executes SQL queries for:
        *   User authentication and registration.
        *   Fetching, adding, and updating Charging Stations.
        *   Starting and stopping Charging Sessions (tracking time and cost).
        *   Updating and retrieving User Profiles (bios, display names, profile photo paths).
        *   Aggregating system-wide metrics (total revenue, active stations).

### 4.3 User Interfaces (Role-Based Dashboards)
*   **`DriverInterface.java`**
    *   **Purpose:** The main dashboard for EV Drivers.
    *   **Operation:** Allows drivers to view their virtual wallet balance, select an available station from a dropdown, and initiate a charging session. It tracks the session start time, and upon clicking "Stop Session", calculates the cost based on the time elapsed and updates the database. It also displays charging history and allows navigation to the Station Map and Profile.
*   **`OwnerInterface.java`**
    *   **Purpose:** The dashboard for Station Partners/Owners.
    *   **Operation:** Allows partners to register new charging stations by inputting location, coordinates, charger type, and pricing. It provides a real-time overview of their specific stations, recent transaction history from drivers using their stations, and their total monthly revenue.
*   **`AdminInterface.java`**
    *   **Purpose:** The master control panel for System Administrators.
    *   **Operation:** Displays global system metrics (total users, active stations, total revenue). Provides administrative tools to register new Station Owners securely and to delete accounts from the system if necessary.

### 4.4 Utilities & Features
*   **`StationMap.java`**
    *   **Purpose:** A visual, interactive map of charging stations.
    *   **Operation:** Loads a background map image (`debrebirhan_map.png`) and queries `DatabaseHelper` for station coordinates. It overlays interactive buttons (green for available, red for occupied) on the map. Users can click anywhere on the map to set their location, and the system dynamically calculates and draws a line to the nearest available charging station using the Euclidean distance formula.
*   **`ProfileInterface.java`**
    *   **Purpose:** Personal profile management.
    *   **Operation:** Allows users to upload a custom profile picture (saving the file path to the database), update their display name, and write a bio. It dynamically loads existing profile data when opened.
*   **`KnowledgeCenter.java`**
    *   **Purpose:** An educational hub.
    *   **Operation:** Displays a comprehensive, 30-part guide to EV technology, batteries, charging infrastructure, and the Ethiopian EV market. It features an interactive search bar that filters the topics in real-time as the user types.
*   **`User.java`**
    *   **Purpose:** A simple data model class used to represent user objects in memory when passing data between the UI and database layers.

## 5. Running the Application
1. Ensure you have the JavaFX SDK configured in your IDE.
2. Ensure the Oracle Database is running and the JDBC driver (`ojdbc.jar`) is added to your project classpath.
3. Verify that the database connection strings in `DatabaseHelper.java` match your local Oracle XE setup.
4. Run `Main.java` to launch the application.
