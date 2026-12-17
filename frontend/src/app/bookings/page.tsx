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
} from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { apiRequest, ApiClientError } from "@/lib/api";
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

  const handleCancelBooking = async (bookingId: number) => {
    setError(null);
    setCancelMessage(null);
    try {
      const res = await apiRequest<BookingCancellationResponse>(
        `/bookings/${bookingId}/cancel`,
        { method: "POST" }
      );
      setCancelMessage(
        `Booking #${res.bookingId} cancelled. Refund amount: ₹${res.refundAmount.toLocaleString("en-IN")}`
      );
      fetchHistory(tab, data?.page ?? 0);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Failed to cancel booking"
      );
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
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">My Bookings</h1>
          <p className="text-sm text-slate-500">
            Manage upcoming trips, review completed flights, or cancel tickets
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
        <div className="mt-5 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-medium text-emerald-800">
          {cancelMessage}
        </div>
      )}

      {error && (
        <div className="mt-5 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          <AlertCircle className="h-4 w-4 shrink-0" />
          {error}
        </div>
      )}

      <div className="mt-6 space-y-4">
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
                  {b.refundAmount !== null && (
                    <span className="ml-3 font-semibold text-emerald-700">
                      • Refunded: ₹{b.refundAmount.toLocaleString("en-IN")}
                    </span>
                  )}
                </div>
              </div>

              <div className="flex items-center justify-between gap-4 border-t border-slate-100 pt-3 sm:border-t-0 sm:pt-0">
                <div className="text-left sm:text-right">
                  <div className="text-xs text-slate-500">Total Fare</div>
                  <div className="text-lg font-bold tabular-nums text-slate-900">
                    ₹{b.bookingAmount.toLocaleString("en-IN")}
                  </div>
                </div>

                {b.bookingStatus === "BOOKED" && tab === "upcoming" && (
                  <button
                    onClick={() => handleCancelBooking(b.bookingId)}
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
        <div className="mt-6 flex items-center justify-center gap-3">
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
    </div>
  );
}
