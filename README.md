# Hospital Management System (HMS)

A modern enterprise-level Hospital Management System developed using Spring Boot, Thymeleaf, Spring Security, Hibernate, and MySQL.

## Features

- Role-Based Access Control (Admin, Doctor, Patient)
- Secure Authentication & Authorization
- Appointment Management
- Prescription Management
- Medical Report Uploads
- Admin Analytics Dashboard
- Responsive Modern UI
- File Upload Security
- PDF Report Generation
- Email Notification Support
- Search & Filter Functionality
- Custom Error Pages

## Technology Stack

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Thymeleaf
- Bootstrap
- MySQL
- Maven

## User Roles

### Admin
- Manage doctors
- Manage appointments
- View analytics dashboard

### Doctor
- View appointments
- Create prescriptions
- Manage patient reports

### Patient
- Book appointments
- View prescriptions
- Access medical reports

## Security Features

- BCrypt password encryption
- CSRF protection
- XSS prevention
- Secure file uploads
- Role-based authorization

## Setup

```bash
git clone <repository-url>
cd hospital-management-system
