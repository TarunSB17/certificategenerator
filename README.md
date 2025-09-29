# Certificate Generator

A full-stack application for generating and managing certificates.

## Project Structure

```
certificate-generator/
├── backend/          # Spring Boot backend
├── frontend/         # React TypeScript frontend
└── docker/          # Docker configuration files
```

## Prerequisites

- Java 17+
- Node.js 18+
- MySQL 8+
- Docker
- Docker Compose

## Backend Setup

1. Navigate to backend directory:
```bash
cd backend
```

2. Build and run the application:
```bash
./mvnw spring-boot:run
```

## Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

## Deployment

### Backend (Render)
1. Create a new MySQL database on Render
2. Create a new Web Service on Render
3. Set environment variables:
   - SPRING_DATASOURCE_URL
   - SPRING_DATASOURCE_USERNAME
   - SPRING_DATASOURCE_PASSWORD
   - JWT_SECRET
   - APP_PORT

### Frontend (Vercel)
1. Create a new project on Vercel
2. Set environment variables:
   - NEXT_PUBLIC_API_URL
   - NEXT_PUBLIC_APP_NAME

## Features

- User authentication (login/signup)
- Certificate generation and management
- PDF certificate generation
- Certificate template upload
- Responsive design
- JWT token-based authentication
- Input validation and error handling

## Tech Stack

### Backend
- Java 17
- Spring Boot 3.x
- Spring Security
- MySQL
- Apache PDFBox
- JWT
- Docker

### Frontend
- React 18
- TypeScript
- Material-UI
- Vite
- Docker
