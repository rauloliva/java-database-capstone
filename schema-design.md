## MySQL Database Design

### Table: patients
- id: INT, Primary Key, Auto Increment
- full_name: VARCHAR(120), Not Null
- email: VARCHAR(150), Unique, Not Null
- phone: VARCHAR(20), Not Null
- date_of_birth: DATE, Not Null
- is_active: BOOLEAN, Not Null, Default TRUE
- created_at: DATETIME, Not Null

### Table: clinic_locations
- id: INT, Primary Key, Auto Increment
- name: VARCHAR(120), Not Null
- address: VARCHAR(255), Not Null
- phone: VARCHAR(20), Not Null

### Table: doctors
- id: INT, Primary Key, Auto Increment
- location_id: INT, Foreign Key → clinic_locations(id), Not Null
- full_name: VARCHAR(120), Not Null
- specialty: VARCHAR(100), Not Null
- email: VARCHAR(150), Unique, Not Null
- phone: VARCHAR(20), Not Null
- is_active: BOOLEAN, Not Null, Default TRUE

### Table: admin
- id: INT, Primary Key, Auto Increment
- full_name: VARCHAR(120), Not Null
- email: VARCHAR(150), Unique, Not Null
- password_hash: VARCHAR(255), Not Null
- role: VARCHAR(50), Not Null (e.g., 'admin', 'receptionist')
- created_at: DATETIME, Not Null

### Table: appointments
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id), Not Null
- patient_id: INT, Foreign Key → patients(id), Not Null
- location_id: INT, Foreign Key → clinic_locations(id), Not Null
- appointment_time: DATETIME, Not Null
- duration_minutes: INT, Not Null, Default 30
- status: INT, Not Null, Default 0 (0 = Scheduled, 1 = Completed, 2 = Cancelled)
- notes: TEXT, Nullable

### Table: payments
- id: INT, Primary Key, Auto Increment
- appointment_id: INT, Foreign Key → appointments(id), Unique, Not Null
- amount: DECIMAL(10, 2), Not Null
- payment_method: VARCHAR(30), Not Null (e.g., 'cash', 'card', 'transfer')
- status: INT, Not Null, Default 0 (0 = Pending, 1 = Paid, 2 = Refunded)
- paid_at: DATETIME, Nullable

### Table: doctor_availability
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id), Not Null
- day_of_week: INT, Not Null (0 = Sunday ... 6 = Saturday)
- start_time: TIME, Not Null
- end_time: TIME, Not Null

### Table: prescriptions
- id: INT, Primary Key, Auto Increment
- appointment_id: INT, Foreign Key → appointments(id), Nullable
- patient_id: INT, Foreign Key → patients(id), Not Null
- doctor_id: INT, Foreign Key → doctors(id), Not Null
- medication_details: TEXT, Not Null
- issued_at: DATETIME, Not Null

## Relationships Summary
- `clinic_locations (1)` → `(N) doctors`
- `clinic_locations (1)` → `(N) appointments`
- `doctors (1)` → `(N) appointments`
- `doctors (1)` → `(N) doctor_availability`
- `doctors (1)` → `(N) prescriptions`
- `patients (1)` → `(N) appointments`
- `patients (1)` → `(N) prescriptions`
- `appointments (1)` → `(0..1) payments`
- `appointments (0..1)` → `(N) prescriptions`

## MongoDB Collection Design

### Collection: prescriptions

```json
{
  "_id": "ObjectId('665f1a9b8e4d2c001f8a9012')",
  "patientId": 1042,
  "patientName": "Elena Rostova",
  "doctorId": 17,
  "doctorName": "Dr. Carlos Méndez",
  "appointmentId": 51,
  "issuedAt": "2026-12-16T18:30:00Z",
  "status": "active",
  "medications": [
    {
      "name": "Amoxicilina + Ácido Clavulánico",
      "dosage": "875mg / 125mg",
      "frequency": "Every 12 hours",
      "durationDays": 7,
      "instructions": "Take with food to avoid stomach upset.",
      "refillCount": 0
    },
    {
      "name": "Paracetamol",
      "dosage": "500mg",
      "frequency": "Every 6 hours as needed",
      "durationDays": 5,
      "instructions": "Do not exceed 4 tablets in 24 hours.",
      "refillCount": 1
    }
  ],
  "doctorNotes": "Patient reported mild fever and sore throat for 3 days. Follow up if symptoms persist after 72 hours.",
  "tags": ["antibiotic", "acute-infection", "outpatient", "followup-recommended"],
  "pharmacy": {
    "name": "Farmacia del Ahorro Centro",
    "location": "Av. Juárez 450, Guadalajara, Jal.",
    "fulfilled": false,
    "fulfilledAt": null
  },
  "metadata": {
    "schemaVersion": 1,
    "createdVia": "doctor-web-portal",
    "ipAddress": "192.168.1.45",
    "digitalSignatureHash": "sha256:9f86d081884c7d659a2feaa0c55ad015"
  }
}
