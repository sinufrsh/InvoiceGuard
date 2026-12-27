
# InvoiceGuard – Verification Log

## Test Environment
- Backend: Spring Boot
- Frontend: React + Vite
- Database: MySQL
- AI extraction: Gemini API

## Test Results

| No. | Test Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| 1 | Clean invoice | Correct extraction and calculations | Pending | Pending |
| 2 | Duplicate invoice | Duplicate warning displayed; invoice marked NEEDS_REVIEW | Passed |
| 3 | Missing invoice number | Validation returned "Invoice number is required" | Passed |
| 4 | Incorrect invoice total | Total mismatch warning detected by Java validation | Passed |
| 5 | Poor-quality PDF | Extraction issues flagged | Pending | Pending |

## Manual Review
- [x] Clerk can view invoice details.
- [x] Clerk can reject an invoice with a reason.
- [x] Clerk can approve an eligible invoice.
- [x] Clerk can open the original PDF.
- [x] Reviewed invoices cannot be reviewed again.

## Known Limitations
- Gemini free-tier quota may prevent extraction.
- PDF validation relies on MIME type and file size.
- Reviewer name is hardcoded as Admin.
- Invoice files are stored locally.
- Authentication and role-based access are not implemented.
- Poor-quality PDF extraction has not been fully verified.
- Gemini free-tier quota can temporarily prevent invoice extraction.
