
import { useEffect, useState } from "react";

const API_URL = "http://localhost:8080/api/invoices";

function StatusBadge({ status }) {
  const styles = {
    READY_FOR_REVIEW: "bg-blue-100 text-blue-700",
    NEEDS_REVIEW: "bg-amber-100 text-amber-700",
    APPROVED: "bg-green-100 text-green-700",
    REJECTED: "bg-red-100 text-red-700",
  };

  return (
    <span
      className={`rounded-full px-3 py-1 text-xs font-semibold ${styles[status] || "bg-gray-100 text-gray-700"
        }`}
    >
      {status?.replaceAll("_", " ") || "UNKNOWN"}
    </span>
  );
}

function App() {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadResult, setUploadResult] = useState(null);

  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [detailsLoading, setDetailsLoading] = useState(false);

  useEffect(() => {
    loadInvoices();
  }, []);

  async function loadInvoices() {
    try {
      const response = await fetch(API_URL);

      if (!response.ok) {
        throw new Error("Failed to fetch invoices");
      }

      const data = await response.json();
      setInvoices(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleUpload(e) {
    e.preventDefault();

    if (!selectedFile) {
      setError("Please select a PDF file.");
      return;
    }

    const formData = new FormData();
    formData.append("file", selectedFile);

    setUploading(true);
    setError("");
    setUploadResult(null);

    try {
      const response = await fetch(`${API_URL}/upload`, {
        method: "POST",
        body: formData,
      });

      const text = await response.text();
      let data;

      try {
        data = JSON.parse(text);
      } catch {
        data = text;
      }

      if (!response.ok) {
        throw new Error(
          typeof data === "string"
            ? data
            : data.message || "Invoice upload failed"
        );
      }

      setUploadResult(data);
      setSelectedFile(null);

      await loadInvoices();
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  }

  async function handleViewInvoice(id) {
    setDetailsLoading(true);
    setSelectedInvoice(null);
    setError("");

    try {
      const response = await fetch(`${API_URL}/${id}`);

      if (!response.ok) {
        throw new Error("Unable to load invoice details");
      }

      const data = await response.json();
      setSelectedInvoice(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setDetailsLoading(false);
    }
  }

  async function handleReview(action) {
    if (!selectedInvoice) return;

    const invoiceId = selectedInvoice.invoice.id;

    const reason = prompt(
      action === "approve"
        ? "Enter approval reason:"
        : "Enter rejection reason:"
    );

    if (!reason?.trim()) return;

    try {
      const response = await fetch(
        `${API_URL}/${invoiceId}/${action}`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            reviewerName: "Admin",
            reason: reason.trim(),
          }),
        }
      );

      const text = await response.text();
      let data;

      try {
        data = JSON.parse(text);
      } catch {
        data = text;
      }

      if (!response.ok) {
        throw new Error(
          typeof data === "string"
            ? data
            : data.message || "Review action failed"
        );
      }

      alert(`Invoice ${action}d successfully!`);

      await handleViewInvoice(invoiceId);
      await loadInvoices();
    } catch (err) {
      setError(err.message);
    }
  }

  const readyCount = invoices.filter(
    (i) => i.status === "READY_FOR_REVIEW"
  ).length;

  const reviewCount = invoices.filter(
    (i) => i.status === "NEEDS_REVIEW"
  ).length;

  const approvedCount = invoices.filter(
    (i) => i.status === "APPROVED"
  ).length;

  const currentInvoice = selectedInvoice?.invoice;

  const canApprove =
    currentInvoice?.status === "READY_FOR_REVIEW" &&
    (!currentInvoice.warnings ||
      currentInvoice.warnings.trim() === "");

  const alreadyReviewed =
    currentInvoice?.status === "APPROVED" ||
    currentInvoice?.status === "REJECTED";

  return (
    <div className="flex min-h-screen bg-slate-50 text-slate-800">

      {/* Sidebar */}
      <aside className="hidden w-64 flex-col bg-slate-950 p-6 text-white md:flex">
        <h1 className="text-2xl font-bold">
          Invoice<span className="text-blue-400">Guard</span>
        </h1>

        <p className="mt-2 text-xs text-slate-400">
          AI Invoice Verification
        </p>

        <nav className="mt-12 space-y-3">
          <a className="block rounded-lg bg-blue-600 px-4 py-3 font-medium">
            Dashboard
          </a>

          <a className="block rounded-lg px-4 py-3 text-slate-300 hover:bg-slate-800">
            All Invoices
          </a>

          <a className="block rounded-lg px-4 py-3 text-slate-300 hover:bg-slate-800">
            Needs Review
          </a>
        </nav>

        <div className="mt-auto text-xs text-slate-500">
          InvoiceGuard v1.0
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-6 md:p-10">

        {/* Header */}
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h2 className="text-3xl font-bold">Dashboard</h2>
            <p className="mt-1 text-sm text-slate-500">
              Monitor and verify your invoices.
            </p>
          </div>

          <form
            onSubmit={handleUpload}
            className="flex flex-wrap items-center gap-3"
          >
            <input
              type="file"
              accept="application/pdf"
              onChange={(e) =>
                setSelectedFile(e.target.files?.[0] || null)
              }
              className="max-w-56 text-sm"
            />

            <button
              type="submit"
              disabled={uploading || !selectedFile}
              className="rounded-lg bg-blue-600 px-5 py-3 font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
            >
              {uploading ? "Processing..." : "+ Upload Invoice"}
            </button>
          </form>
        </header>

        {/* Summary Cards */}
        <section className="mt-8 grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
          <SummaryCard
            title="Total Invoices"
            value={invoices.length}
          />

          <SummaryCard
            title="Ready for Review"
            value={readyCount}
          />

          <SummaryCard
            title="Needs Review"
            value={reviewCount}
          />

          <SummaryCard
            title="Approved"
            value={approvedCount}
          />
        </section>

        {/* Upload Result */}
        {uploadResult && (
          <div className="mt-6 rounded-xl border border-slate-200 bg-white p-6">
            <h3 className="text-lg font-bold">
              Extraction Result
            </h3>

            <p className="mt-2">
              Vendor: {uploadResult.invoice?.vendorName}
            </p>

            <p>
              Invoice: {uploadResult.invoice?.invoiceNumber}
            </p>

            <p>
              Total: {uploadResult.invoice?.totalAmount}
            </p>

            <p>
              Status: {uploadResult.status}
            </p>

            {uploadResult.warnings?.length > 0 && (
              <div className="mt-3 text-amber-700">
                <p className="font-semibold">Warnings:</p>

                {uploadResult.warnings.map((warning, index) => (
                  <p key={index}>• {warning}</p>
                ))}
              </div>
            )}
          </div>
        )}

        {/* Error Message */}
        {error && (
          <div className="mt-6 rounded-lg border border-red-200 bg-red-50 p-4">
            <p className="font-semibold text-red-700">
              Operation Failed
            </p>

            <p className="mt-1 text-sm text-red-600">
              {error}
            </p>

            <button
              onClick={() => setError("")}
              className="mt-2 text-sm font-semibold text-red-700 underline"
            >
              Dismiss
            </button>
          </div>
        )}

        {/* Recent Invoices */}
        <section className="mt-10 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

          <div className="border-b border-slate-200 p-6">
            <h3 className="text-lg font-bold">
              Recent Invoices
            </h3>

            <p className="mt-1 text-sm text-slate-500">
              Review extracted invoice information and verification status.
            </p>
          </div>

          {loading && (
            <p className="p-6">Loading invoices...</p>
          )}

          {!loading && (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">

                <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                  <tr>
                    <th className="px-6 py-4">Vendor</th>
                    <th className="px-6 py-4">Invoice Number</th>
                    <th className="px-6 py-4">Date</th>
                    <th className="px-6 py-4">Amount</th>
                    <th className="px-6 py-4">Status</th>
                    <th className="px-6 py-4">Action</th>
                  </tr>
                </thead>

                <tbody className="divide-y divide-slate-100">
                  {invoices.map((invoice) => (
                    <tr
                      key={invoice.id}
                      className="hover:bg-slate-50"
                    >
                      <td className="px-6 py-4 font-semibold">
                        {invoice.vendorName}
                      </td>

                      <td className="px-6 py-4">
                        {invoice.invoiceNumber}
                      </td>

                      <td className="px-6 py-4">
                        {invoice.invoiceDate}
                      </td>

                      <td className="px-6 py-4 font-medium">
                        {invoice.currency} {invoice.totalAmount}
                      </td>

                      <td className="px-6 py-4">
                        <StatusBadge status={invoice.status} />
                      </td>

                      <td className="px-6 py-4">
                        <button
                          onClick={() =>
                            handleViewInvoice(invoice.id)
                          }
                          className="font-semibold text-blue-600 hover:underline"
                        >
                          View
                        </button>
                      </td>
                    </tr>
                  ))}

                  {invoices.length === 0 && (
                    <tr>
                      <td
                        colSpan="6"
                        className="p-8 text-center text-slate-500"
                      >
                        No invoices found.
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>
          )}
        </section>

        {/* Invoice Details */}
        {detailsLoading && (
          <p className="mt-6">Loading invoice details...</p>
        )}

        {selectedInvoice && currentInvoice && (
          <section className="mt-8 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <h2 className="text-xl font-bold">
              Invoice Details
            </h2>

            <div className="mt-4 grid gap-4 sm:grid-cols-2">
              <p>
                Vendor: {currentInvoice.vendorName}
              </p>

              <p>
                Invoice Number: {currentInvoice.invoiceNumber}
              </p>

              <p>
                Date: {currentInvoice.invoiceDate}
              </p>

              <p>
                Due Date: {currentInvoice.dueDate}
              </p>

              <p>
                Subtotal: {currentInvoice.subtotal}
              </p>

              <p>
                Tax: {currentInvoice.taxAmount}
              </p>

              <p>
                Total: {currentInvoice.currency} {currentInvoice.totalAmount}
              </p>

              <p>
                Status: <StatusBadge status={currentInvoice.status} />
              </p>
            </div>

            {/* Verification Warnings */}
            {currentInvoice.warnings && (
              <div className="mt-6 rounded-lg border border-amber-200 bg-amber-50 p-4 text-amber-800">
                <h3 className="font-bold">
                  Verification Warnings
                </h3>

                <p className="mt-2 whitespace-pre-line">
                  {currentInvoice.warnings}
                </p>
              </div>
            )}

            {/* Invoice Items */}
            <h3 className="mt-6 font-bold">
              Invoice Items
            </h3>

            <div className="mt-3 overflow-x-auto">
              <table className="w-full text-sm">

                <thead>
                  <tr className="bg-slate-100 text-left">
                    <th className="p-3">Description</th>
                    <th className="p-3">Quantity</th>
                    <th className="p-3">Unit Price</th>
                    <th className="p-3">Amount</th>
                  </tr>
                </thead>

                <tbody>
                  {selectedInvoice.items?.map((item) => (
                    <tr key={item.id} className="border-b">
                      <td className="p-3">
                        {item.description}
                      </td>

                      <td className="p-3">
                        {item.quantity}
                      </td>

                      <td className="p-3">
                        {item.unitPrice}
                      </td>

                      <td className="p-3">
                        {item.amount}
                      </td>
                    </tr>
                  ))}

                  {!selectedInvoice.items?.length && (
                    <tr>
                      <td colSpan="4" className="p-4 text-center text-slate-500">
                        No line items available.
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>

            {/* Original PDF */}
            <h3 className="mt-6 font-bold">
              Original Invoice
            </h3>

            <a
              href={`${API_URL}/${currentInvoice.id}/file`}
              target="_blank"
              rel="noreferrer"
              className="mt-2 inline-block text-blue-600 underline"
            >
              Open Original PDF
            </a>

            {/* Review Actions */}
            <div className="mt-6 flex flex-wrap gap-4">

              {!alreadyReviewed && (
                <>
                  <button
                    onClick={() => handleReview("approve")}
                    disabled={!canApprove}
                    className="rounded-lg bg-green-600 px-5 py-3 font-semibold text-white hover:bg-green-700 disabled:cursor-not-allowed disabled:opacity-40"
                  >
                    Approve Invoice
                  </button>

                  <button
                    onClick={() => handleReview("reject")}
                    className="rounded-lg bg-red-600 px-5 py-3 font-semibold text-white hover:bg-red-700"
                  >
                    Reject Invoice
                  </button>
                </>
              )}

              {alreadyReviewed && (
                <p className="font-semibold text-slate-500">
                  This invoice has already been reviewed.
                </p>
              )}

            </div>

            {/* Review Information */}
            {alreadyReviewed && (
              <div className="mt-5 rounded-lg bg-slate-50 p-4">
                <h3 className="font-bold">Review Information</h3>

                <p className="mt-2">
                  Reviewed By: {currentInvoice.reviewedBy || "Not available"}
                </p>

                <p>
                  Reviewed At: {currentInvoice.reviewedAt || "Not available"}
                </p>

                <p>
                  Reason: {currentInvoice.reviewReason || "Not available"}
                </p>
              </div>
            )}

          </section>
        )}

      </main>
    </div>
  );
}

function SummaryCard({ title, value }) {
  return (
    <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <p className="text-sm font-medium text-slate-500">
        {title}
      </p>

      <p className="mt-3 text-3xl font-bold">
        {value}
      </p>
    </div>
  );
}

export default App;
