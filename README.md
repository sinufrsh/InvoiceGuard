
# InvoiceGuard – AI-Powered Invoice Verification System

InvoiceGuard is an AI-assisted invoice verification application designed to help businesses extract, validate, and review invoice information from PDF documents.

The system uses Google Gemini to extract structured invoice data and Java-based validation logic to identify missing fields, incorrect totals, and potential duplicate invoices.

It also provides a human review workflow where a clerk can inspect invoice details, view the original PDF, and approve or reject invoices.

## Key Features

- PDF invoice upload
- AI-powered invoice data extraction using Gemini
- Automatic validation of required invoice fields
- Subtotal, tax, and total calculation checks
- Duplicate invoice detection
- Invoice review dashboard
- Original PDF viewing
- Approve and reject workflow
- Review reason and reviewer timestamp tracking

## Technology Stack

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Spring AI
- Google Gemini API

**Frontend**
- React
- Vite
- Tailwind CSS

**Testing**
- JUnit 5
- Bean Validation



## System Workflow

1. Clerk uploads an invoice PDF.
2. Spring Boot receives and stores the original PDF.
3. Gemini extracts invoice information into structured JSON.
4. Java validation checks required fields and financial calculations.
5. Duplicate detection checks existing invoice records.
6. Invoice details, line items, warnings, and file information are stored in MySQL.
7. The dashboard displays extracted information and validation results.
8. Clerk reviews the invoice and approves or rejects it.

## Architecture

```
                 React Frontend
                       |
                       | REST API
                       v
              Spring Boot Backend
                       |
          +------------+------------+
          |            |            |
          v            v            v
      Gemini API   Validation   MySQL Database
          |         Service
          v
     Extracted JSON

                       |
                       v
                Local PDF Storage
```

## Important Design Decisions

- Gemini is responsible for extracting invoice data, not approving invoices.
- Java independently validates required fields and financial calculations.
- Invoices with warnings require human review.
- AI-extracted values are not silently corrected.
- Original PDF documents are retained for comparison during review.
- Approval and rejection actions record reviewer information and reasons.



## Prerequisites

Before running InvoiceGuard, install:

- Java 17 or compatible project JDK
- Maven
- Node.js and npm
- MySQL Server
- Google Gemini API key

## Backend Setup

1. Clone the repository.

2. Open the backend folder:

```bash
cd invoiceguard
```

3. Create a MySQL database:

```sql
CREATE DATABASE invoiceguard_db;
```

4. Configure `src/main/resources/application.properties`:

```properties
spring.application.name=InvoiceGuard

spring.datasource.url=jdbc:mysql://localhost:3306/invoiceguard_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update

spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

invoice.storage.directory=uploads
```

5. Configure your Gemini API key through environment variables. Never commit API keys to GitHub.

6. Run the backend:

```bash
mvn spring-boot:run
```

Backend URL:

http://localhost:8080

## Frontend Setup

1. Open another terminal.

2. Navigate to the frontend:

```bash
cd invoiceguard-frontend
```

3. Install dependencies:

```bash
npm install
```

4. Start the React application:

```bash
npm run dev
```

Frontend URL:

http://localhost:5173



## API Endpoints

Base URL: `http://localhost:8080/api/invoices`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/invoices` | Get all invoices |
| POST | `/api/invoices/upload` | Upload and extract invoice PDF |
| GET | `/api/invoices/{id}` | Get invoice details and line items |
| GET | `/api/invoices/{id}/file` | View original PDF |
| POST | `/api/invoices/{id}/approve` | Approve an eligible invoice |
| POST | `/api/invoices/{id}/reject` | Reject an invoice |

## Invoice Statuses

| Status | Meaning |
|---|---|
| NEEDS_REVIEW | Validation warnings or duplicate detected |
| READY_FOR_REVIEW | Automated checks passed; awaiting clerk decision |
| APPROVED | Clerk approved the invoice |
| REJECTED | Clerk rejected the invoice |

## Known Limitations

- No authentication or role-based authorization is implemented.
- Reviewer name is currently hardcoded as Admin.
- Uploaded PDFs are stored on the local filesystem.
- PDF file validation currently relies on MIME type and file size.
- Gemini free-tier quota may temporarily prevent extraction.
- Poor-quality PDF extraction has not been fully verified.
- Database schema uses Hibernate automatic updates for development.

## Testing

See [VERIFICATION.md](VERIFICATION.md) for the verification log and recorded test results.

## Future Improvements

- Add authentication and role-based access control.
- Add editable invoice corrections with a complete audit trail.
- Improve PDF validation and malware scanning.
- Introduce cloud-based document storage.
- Add automated integration tests.
- Improve extraction confidence handling and manual review.
