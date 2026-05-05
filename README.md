# Digital Prescription and Pharmacy Tracking System

Full-stack hospital pharmacy application with:

- React frontend
- Java backend API
- Demo inventory mode without MySQL
- MySQL/JDBC mode for real stock updates
- Digital prescription creation and printable summary

The original Java requirements are still present: strings, arrays, constructors, static methods, inheritance, interfaces, exceptions, threads, packages, and JDBC.

## Quick Start: Run Frontend and Backend

You need two PowerShell terminals open at the same time.

### Terminal 1: Start Backend

Run this from the project folder:

```powershell
cd C:\Users\saiva\PBA
$sources = Get-ChildItem -Recurse src -Filter *.java
javac -d out $sources.FullName
java -cp out com.hospital.pharmacy.web.PharmacyApiServer --demo
```

Keep this terminal open. The backend will run at:

```text
http://localhost:8080
```

### Terminal 2: Start Frontend

Open a new PowerShell terminal and run:

```powershell
cd C:\Users\saiva\PBA\frontend
npm install
$env:VITE_API_URL="http://localhost:8080"
npm run dev
```

Open this URL in your browser:

```text
http://127.0.0.1:5173
```

Use `Ctrl + C` in each terminal to stop the frontend and backend.

## Add a New Medicine

In the web app, use the **Add Medicine to Inventory** section.

Enter:

- Medicine name
- Category: `Tablet`, `Syrup`, or `Injection`
- Strength, for example `500mg` or `100ml`
- Price
- Stock quantity

Click **Save Medicine**. The backend will:

- Generate the next medicine id automatically, for example `M004`, `M005`
- Store the medicine in MySQL when backend is running in MySQL mode
- Store the medicine in memory when backend is running in demo mode
- Refresh the inventory list in the frontend

## Project Structure

```text
src/com/hospital/pharmacy              Java backend and domain classes
src/com/hospital/pharmacy/web          Java HTTP API server
frontend                              React app
database/schema.sql                   MySQL database script
```

## Backend API

Endpoints:

```text
GET  /api/medicines
POST /api/medicines
POST /api/prescriptions
POST /api/demo/reset
```

`/api/demo/reset` works only in demo mode.

`POST /api/medicines` adds a new medicine. The backend automatically creates the next medicine id, such as `M005`.

Example request body:

```json
{
  "name": "Azithromycin",
  "category": "Tablet",
  "strength": "500mg",
  "price": 95.5,
  "stockQuantity": 20
}
```

## Run Backend in Demo Mode

Demo mode does not need MySQL.

```powershell
$sources = Get-ChildItem -Recurse src -Filter *.java
javac -d out $sources.FullName
java -cp out com.hospital.pharmacy.web.PharmacyApiServer --demo
```

Backend URL:

```text
http://localhost:8080
```

## Run Frontend

Open a second PowerShell terminal:

```powershell
cd C:\Users\saiva\PBA\frontend
npm install
$env:VITE_API_URL="http://localhost:8080"
npm run dev
```

Open the Vite URL shown in the terminal, usually:

```text
http://127.0.0.1:5173
```

## Connect Backend to MySQL

1. Install and start MySQL Server.

2. Run the database script in MySQL Workbench or MySQL command line:

```sql
SOURCE C:/Users/saiva/PBA/database/schema.sql;
```

Or paste and execute the contents of:

```text
database/schema.sql
```

3. Download MySQL Connector/J:

```text
https://dev.mysql.com/downloads/connector/j/
```

4. Use your downloaded jar path. Based on your machine, it looks like:

```text
C:\Users\saiva\Downloads\mysql-connector-j-9.7.0\mysql-connector-j-9.7.0\mysql-connector-j-9.7.0.jar
```

5. Compile backend with the connector:

```powershell
$jar = "C:\Users\saiva\Downloads\mysql-connector-j-9.7.0\mysql-connector-j-9.7.0\mysql-connector-j-9.7.0.jar"
$sources = Get-ChildItem -Recurse src -Filter *.java
javac -cp $jar -d out $sources.FullName
```

6. Run backend in MySQL mode:

```powershell
$jar = "C:\Users\saiva\Downloads\mysql-connector-j-9.7.0\mysql-connector-j-9.7.0\mysql-connector-j-9.7.0.jar"
$env:DB_URL="jdbc:mysql://localhost:3306/hospital_pharmacy"
$env:DB_USER="root"
$env:DB_PASSWORD="1918"
java -cp "out;$jar" com.hospital.pharmacy.web.PharmacyApiServer --mysql
```

Then run the React frontend the same way as above.

## Old Console Demo

The console version is still available:

```powershell
$sources = Get-ChildItem -Recurse src -Filter *.java
javac -d out $sources.FullName
java -cp out com.hospital.pharmacy.Main --demo
```

## Class Mapping

| Requirement | Implementation |
| --- | --- |
| Strings | Name formatting, prescription ID formatting, printable summary |
| Arrays | Prescription items and in-memory medicine inventory |
| Constructors | All model classes initialize data through constructors |
| Static methods | `Person.formatName`, `Medicine.normalizeName` |
| Inheritance | `Person` to `Doctor`, `Patient`, `Pharmacist`; `Medicine` to `Tablet`, `Syrup`, `Injection` |
| Interfaces | `StockCheckable`, `Inventory` |
| Exception handling | `InvalidDosageException`, `MedicineUnavailableException` |
| Threads | Console demo and web prescription processing use Java threads |
| Packages | `model`, `inventory`, `exception`, `service`, `web` |
| JDBC | `JdbcInventory` updates MySQL stock |
