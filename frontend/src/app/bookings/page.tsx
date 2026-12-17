"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  Ticket,
  AlertCircle,
  XCircle,
  ChevronLeft,
  ChevronRight,
  Plane,
  Printer,
  X,
} from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { apiRequest, ApiClientError } from "@/lib/api";
import { ConfirmDialog } from "@/components/ConfirmDialog";
import {
  BookingCancellationResponse,
  BookingResponse,
  PageResponse,
} from "@/types/api";

type HistoryTab = "upcoming" | "completed" | "cancelled";

export default function BookingsPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();

  const [tab, setTab] = useState<HistoryTab>("upcoming");
  const [data, setData] = useState<PageResponse<BookingResponse> | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [cancelMessage, setCancelMessage] = useState<string | null>(null);

  const [cancelTarget, setCancelTarget] = useState<BookingResponse | null>(
    null
  );
  const [cancelLoading, setCancelLoading] = useState(false);
  const [ticketBooking, setTicketBooking] = useState<BookingResponse | null>(
    null
  );

  const fetchHistory = useCallback(
    async (selectedTab: HistoryTab, page = 0) => {
      if (!user) return;
      setLoading(true);
      setError(null);
      try {
        const res = await apiRequest<PageResponse<BookingResponse>>(
          `/bookings/history/${selectedTab}/${user.userId}?page=${page}&size=6`
        );
        setData(res);
      } catch (err) {
        setError(
          err instanceof ApiClientError
            ? err.message
            : "Failed to load bookings"
        );
      } finally {
        setLoading(false);
      }
    },
    [user]
  );

  useEffect(() => {
    if (!authLoading && !user) {
      router.push("/login");
      return;
    }
    if (user) {
      fetchHistory(tab, 0);
    }
  }, [authLoading, user, tab, fetchHistory, router]);

  const handleConfirmCancelBooking = async () => {
    if (!cancelTarget) return;
    setCancelLoading(true);
    setError(null);
    setCancelMessage(null);
    try {
      const res = await apiRequest<BookingCancellationResponse>(
        `/bookings/${cancelTarget.bookingId}/cancel`,
        { method: "POST" }
      );
      setCancelMessage(
        `Booking #${res.bookingId} cancelled. Refund amount: ₹${res.refundAmount.toLocaleString("en-IN")}`
      );
      setCancelTarget(null);
      fetchHistory(tab, data?.page ?? 0);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Failed to cancel booking"
      );
      setCancelTarget(null);
    } finally {
      setCancelLoading(false);
    }
  };

  if (authLoading || !user) {
    return (
      <div className="mx-auto max-w-5xl px-4 py-12 text-center text-sm text-slate-500">
        Loading your bookings...
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between print:hidden">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">My Bookings</h1>
          <p className="text-sm text-slate-500">
            Manage upcoming trips, download E-Tickets, or cancel reservations
          </p>
        </div>

        <div className="inline-flex rounded-xl border border-slate-200 bg-white p-1">
          {(["upcoming", "completed", "cancelled"] as HistoryTab[]).map((t) => (
            <button
              key={t}
              onClick={() => {
                setCancelMessage(null);
                setTab(t);
              }}
              className={`rounded-lg px-4 py-1.5 text-sm font-medium capitalize transition-colors cursor-pointer ${
                tab === t
                  ? "bg-sky-600 text-white"
                  : "text-slate-600 hover:text-slate-900"
              }`}
            >
              {t}
            </button>
          ))}
        </div>
      </div>

      {cancelMessage && (
        <div className="mt-5 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-medium text-emerald-800 print:hidden">
          {cancelMessage}
        </div>
      )}

      {error && (
        <div className="mt-5 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700 print:hidden">
          <AlertCircle className="h-4 w-4 shrink-0" />
          {error}
        </div>
      )}

      <div className="mt-6 space-y-4 print:hidden">
        {loading ? (
          <div className="rounded-2xl border border-slate-200 bg-white p-10 text-center text-sm text-slate-500">
            Loading {tab} bookings...
          </div>
        ) : !data || data.content.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-12 text-center">
            <Ticket className="mx-auto h-10 w-10 text-slate-400" />
            <h3 className="mt-3 text-base font-semibold text-slate-900">
              No {tab} bookings found
            </h3>
            <p className="mt-1 text-sm text-slate-500">
              Ready for your next trip? Search available flights on the home
              page.
            </p>
          </div>
        ) : (
          data.content.map((b) => (
            <div
              key={b.bookingId}
              className="flex flex-col justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:flex-row sm:items-center"
            >
              <div className="space-y-1.5">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="text-xs font-semibold text-slate-400">
                    #{b.bookingId}
                  </span>
                  <span className="rounded-md bg-sky-100 px-2 py-0.5 text-xs font-bold text-sky-800">
                    {b.carrierName}
                  </span>
                  <span className="text-sm font-bold text-slate-900">
                    {b.flightName}
                  </span>
                  <span
                    className={`rounded-full px-2.5 py-0.5 text-[11px] font-semibold ${
                      b.bookingStatus === "BOOKED"
                        ? "bg-emerald-100 text-emerald-700"
                        : b.bookingStatus === "CANCELLED"
                        ? "bg-rose-100 text-rose-700"
                        : "bg-slate-100 text-slate-700"
                    }`}
                  >
                    {b.bookingStatus}
                  </span>
                </div>

                <div className="flex items-center gap-2 text-base font-semibold text-slate-800">
                  <Plane className="h-4 w-4 text-sky-600" />
                  {b.origin} → {b.destination}
                  <span className="text-sm font-normal text-slate-500">
                    on {b.dateOfTravel} ({b.departureTime.slice(0, 5)} –{" "}
                    {b.arrivalTime.slice(0, 5)})
                  </span>
                </div>

                <div className="text-xs text-slate-500">
                  {b.noOfSeats} × {b.seatCategory} seat(s)
                  {b.passengerNames && (
                    <span className="ml-2 text-slate-600">
                      • Passengers: {b.passengerNames}
                    </span>
                  )}
                  {b.refundAmount !== null && (
                    <span className="ml-3 font-semibold text-emerald-700">
                      • Refunded: ₹{b.refundAmount.toLocaleString("en-IN")}
                    </span>
                  )}
                </div>
              </div>

              <div className="flex items-center justify-between gap-3 border-t border-slate-100 pt-3 sm:border-t-0 sm:pt-0">
                <div className="text-left sm:text-right mr-2">
                  <div className="text-xs text-slate-500">Total Fare</div>
                  <div className="text-lg font-bold tabular-nums text-slate-900">
                    ₹{b.bookingAmount.toLocaleString("en-IN")}
                  </div>
                </div>

                {b.bookingStatus === "BOOKED" && (
                  <button
                    onClick={() => setTicketBooking(b)}
                    className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition-colors cursor-pointer"
                  >
                    <Printer className="h-4 w-4" />
                    E-Ticket
                  </button>
                )}

                {b.bookingStatus === "BOOKED" && tab === "upcoming" && (
                  <button
                    onClick={() => setCancelTarget(b)}
                    className="inline-flex items-center gap-1.5 rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition-colors cursor-pointer"
                  >
                    <XCircle className="h-4 w-4" />
                    Cancel
                  </button>
                )}
              </div>
            </div>
          ))
        )}
      </div>

      {data && data.totalPages > 1 && (
        <div className="mt-6 flex items-center justify-center gap-3 print:hidden">
          <button
            disabled={data.first}
            onClick={() => fetchHistory(tab, data.page - 1)}
            className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40 cursor-pointer"
          >
            <ChevronLeft className="h-4 w-4" />
            Prev
          </button>
          <span className="text-sm text-slate-600">
            Page {data.page + 1} of {data.totalPages}
          </span>
          <button
            disabled={data.last}
            onClick={() => fetchHistory(tab, data.page + 1)}
            className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40 cursor-pointer"
          >
            Next
            <ChevronRight className="h-4 w-4" />
          </button>
        </div>
      )}

      {/* Cancel Booking Confirmation Dialog */}
      <ConfirmDialog
        open={Boolean(cancelTarget)}
        title="Cancel this reservation?"
        description={
          cancelTarget
            ? `Are you sure you want to cancel Booking #${cancelTarget.bookingId} (${cancelTarget.flightName}: ${cancelTarget.origin} → ${cancelTarget.destination} on ${cancelTarget.dateOfTravel})? Refund will be calculated based on the carrier's cancellation policy.`
            : ""
        }
        confirmLabel="Yes, Cancel Booking"
        variant="danger"
        loading={cancelLoading}
        onConfirm={handleConfirmCancelBooking}
        onCancel={() => setCancelTarget(null)}
      />

      {/* Printable E-Ticket Modal */}
      {ticketBooking && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-sm print:bg-white print:p-0">
          <div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl border border-slate-200 print:shadow-none print:border-0">
            <div className="flex items-center justify-between border-b border-slate-200 pb-4">
              <div className="flex items-center gap-2">
                <Plane className="h-5 w-5 text-sky-600" />
                <span className="text-lg font-bold text-slate-900">
                  EasyGo E-Ticket
                </span>
              </div>
              <button
                onClick={() => setTicketBooking(null)}
                className="rounded-lg p-1 text-slate-400 hover:bg-slate-100 print:hidden cursor-pointer"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="mt-5 space-y-4 text-sm">
              <div className="flex justify-between">
                <div>
                  <div className="text-xs text-slate-500">Booking Ref</div>
                  <div className="font-bold text-slate-900">
                    #EG-{ticketBooking.bookingId}
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-xs text-slate-500">Carrier / Flight</div>
                  <div className="font-bold text-slate-900">
                    {ticketBooking.carrierName} • {ticketBooking.flightName}
                  </div>
                </div>
              </div>

              <div className="rounded-xl bg-slate-50 p-4 flex items-center justify-between">
                <div>
                  <div className="text-2xl font-bold text-slate-900">
                    {ticketBooking.origin}
                  </div>
                  <div className="text-xs text-slate-500">
                    Departs {ticketBooking.departureTime.slice(0, 5)}
                  </div>
                </div>
                <Plane className="h-5 w-5 text-sky-600" />
                <div className="text-right">
                  <div className="text-2xl font-bold text-slate-900">
                    {ticketBooking.destination}
                  </div>
                  <div className="text-xs text-slate-500">
                    Arrives {ticketBooking.arrivalTime.slice(0, 5)}
                  </div>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3 text-xs">
                <div>
                  <span className="text-slate-500 block">Travel Date</span>
                  <span className="font-semibold text-slate-900">
                    {ticketBooking.dateOfTravel}
                  </span>
                </div>
                <div>
                  <span className="text-slate-500 block">Cabin &amp; Seats</span>
                  <span className="font-semibold text-slate-900">
                    {ticketBooking.noOfSeats} × {ticketBooking.seatCategory}
                  </span>
                </div>
                <div className="col-span-2">
                  <span className="text-slate-500 block">Passenger(s)</span>
                  <span className="font-semibold text-slate-900">
                    {ticketBooking.passengerNames || user.userName}
                  </span>
                </div>
              </div>

              <div className="flex justify-between border-t border-slate-200 pt-3 font-bold text-slate-900">
                <span>Total Paid</span>
                <span>
                  ₹{ticketBooking.bookingAmount.toLocaleString("en-IN")}
                </span>
              </div>
            </div>

            <div className="mt-6 flex justify-end gap-2 print:hidden">
              <button
                onClick={() => setTicketBooking(null)}
                className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
              >
                Close
              </button>
              <button
                onClick={() => window.print()}
                className="inline-flex items-center gap-1.5 rounded-xl bg-sky-600 px-4 py-2 text-sm font-semibold text-white hover:bg-sky-700 cursor-pointer"
              >
                <Printer className="h-4 w-4" />
                Print E-Ticket
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
