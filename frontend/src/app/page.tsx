"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  PlaneTakeoff,
  PlaneLanding,
  Calendar,
  Search,
  Users,
  CheckCircle2,
  AlertCircle,
  X,
  Sparkles,
  ArrowRight,
  ChevronLeft,
  ChevronRight,
  Tag,
} from "lucide-react";
import { apiRequest, ApiClientError } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import { ConfirmDialog } from "@/components/ConfirmDialog";
import {
  AvailableFlightResponse,
  BookingResponse,
  FareQuoteResponse,
  PageResponse,
  SeatCategory,
} from "@/types/api";

export default function HomePage() {
  const router = useRouter();
  const { user } = useAuth();

  const [origin, setOrigin] = useState("DEL");
  const [destination, setDestination] = useState("BOM");
  const [dateOfTravel, setDateOfTravel] = useState("");

  useEffect(() => {
    const d = new Date();
    d.setDate(d.getDate() + 1);
    setDateOfTravel(d.toISOString().split("T")[0]);
  }, []);

  const [results, setResults] =
    useState<PageResponse<AvailableFlightResponse> | null>(null);
  const [searching, setSearching] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);

  // Booking Modal state
  const [selectedFlight, setSelectedFlight] =
    useState<AvailableFlightResponse | null>(null);
  const [seatCategory, setSeatCategory] = useState<SeatCategory>("ECONOMY");
  const [noOfSeats, setNoOfSeats] = useState(1);
  const [passengerNames, setPassengerNames] = useState("");
  const [quote, setQuote] = useState<FareQuoteResponse | null>(null);
  const [quoteLoading, setQuoteLoading] = useState(false);
  const [bookingLoading, setBookingLoading] = useState(false);
  const [bookingError, setBookingError] = useState<string | null>(null);
  const [bookingSuccess, setBookingSuccess] = useState<BookingResponse | null>(
    null
  );
  const [confirmBookOpen, setConfirmBookOpen] = useState(false);
  const [idempotencyKey, setIdempotencyKey] = useState("");

  const runSearch = async (
    page = 0,
    customOrigin = origin,
    customDest = destination,
    customDate = dateOfTravel
  ) => {
    if (!customOrigin.trim() || !customDest.trim() || !customDate) {
      setSearchError("Origin, destination, and travel date are required.");
      return;
    }
    if (customOrigin.trim().toUpperCase() === customDest.trim().toUpperCase()) {
      setSearchError("Origin and destination must be different.");
      return;
    }
    setSearching(true);
    setSearchError(null);
    try {
      const data = await apiRequest<PageResponse<AvailableFlightResponse>>(
        `/bookings/search?page=${page}&size=6&sortBy=departureTime&sortDir=asc`,
        {
          method: "POST",
          body: JSON.stringify({
            origin: customOrigin.trim(),
            destination: customDest.trim(),
            dateOfTravel: customDate,
          }),
        }
      );
      setResults(data);
    } catch (err) {
      setSearchError(
        err instanceof ApiClientError ? err.message : "Failed to search flights"
      );
    } finally {
      setSearching(false);
    }
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    runSearch(0);
  };

  const quickRoute = (orig: string, dest: string) => {
    setOrigin(orig);
    setDestination(dest);
    runSearch(0, orig, dest, dateOfTravel);
  };

  const availableForCategory = (
    flight: AvailableFlightResponse,
    cat: SeatCategory
  ) => {
    if (cat === "ECONOMY") return flight.availableEconomySeats;
    if (cat === "BUSINESS") return flight.availableBusinessSeats;
    return flight.availableExecutiveSeats;
  };

  const fetchQuote = useCallback(
    async (
      flight: AvailableFlightResponse,
      cat: SeatCategory,
      seats: number
    ) => {
      if (!user) return;
      setQuoteLoading(true);
      try {
        const q = await apiRequest<FareQuoteResponse>("/bookings/quote", {
          method: "POST",
          body: JSON.stringify({
            flightId: flight.flightId,
            userId: user.userId,
            noOfSeats: seats,
            seatCategory: cat,
            dateOfTravel: flight.dateOfTravel,
          }),
        });
        setQuote(q);
      } catch {
        setQuote(null);
      } finally {
        setQuoteLoading(false);
      }
    },
    [user]
  );

  useEffect(() => {
    if (selectedFlight && user && !bookingSuccess) {
      fetchQuote(selectedFlight, seatCategory, noOfSeats);
    }
  }, [selectedFlight, seatCategory, noOfSeats, user, bookingSuccess, fetchQuote]);

  const openBookingModal = (flight: AvailableFlightResponse) => {
    if (!user) {
      router.push("/login");
      return;
    }
    setSelectedFlight(flight);
    setSeatCategory("ECONOMY");
    setNoOfSeats(1);
    setPassengerNames(user.userName);
    setBookingError(null);
    setBookingSuccess(null);
    setQuote(null);
    setIdempotencyKey(crypto.randomUUID());
  };

  const handleRequestBookingConfirmation = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFlight) return;
    const avail = availableForCategory(selectedFlight, seatCategory);
    if (noOfSeats < 1 || noOfSeats > 20) {
      setBookingError("Number of seats must be between 1 and 20.");
      return;
    }
    if (noOfSeats > avail) {
      setBookingError(
        `Only ${avail} ${seatCategory} seat(s) available on this flight.`
      );
      return;
    }
    setBookingError(null);
    setConfirmBookOpen(true);
  };

  const handleConfirmBooking = async () => {
    if (!selectedFlight || !user) return;
    setBookingLoading(true);
    setBookingError(null);
    setConfirmBookOpen(false);

    try {
      const created = await apiRequest<BookingResponse>("/bookings", {
        method: "POST",
        headers: {
          "Idempotency-Key": idempotencyKey,
        },
        body: JSON.stringify({
          flightId: selectedFlight.flightId,
          userId: user.userId,
          noOfSeats,
          seatCategory,
          dateOfTravel: selectedFlight.dateOfTravel,
          passengerNames: passengerNames.trim() || undefined,
        }),
      });
      setBookingSuccess(created);
      runSearch(results?.page ?? 0);
    } catch (err) {
      setBookingError(
        err instanceof ApiClientError
          ? err.message
          : "Could not complete booking"
      );
    } finally {
      setBookingLoading(false);
    }
  };

  return (
    <div>
      {/* Hero Section */}
      <section className="relative overflow-hidden bg-gradient-to-br from-slate-950 via-slate-900 to-sky-950 text-white">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_right,rgba(14,165,233,0.22),transparent_55%)]" />
        <div className="relative mx-auto max-w-7xl px-4 py-14 sm:px-6 lg:px-8 lg:py-20">
          <div className="max-w-3xl">
            <div className="inline-flex items-center gap-2 rounded-full border border-sky-400/30 bg-sky-500/10 px-3.5 py-1 text-xs font-medium text-sky-300 mb-5">
              <Sparkles className="h-3.5 w-3.5" />
              Real-time Seat Locking • Tier &amp; Advance Booking Discounts
            </div>
            <h1 className="text-4xl font-bold tracking-tight sm:text-5xl">
              Fly Smarter with{" "}
              <span className="bg-gradient-to-r from-sky-400 to-cyan-300 bg-clip-text text-transparent">
                EasyGo Airlines
              </span>
            </h1>
            <p className="mt-4 text-base text-slate-300 sm:text-lg">
              Search live flight schedules, compare Economy, Business &amp;
              Executive cabins, and book instantly with automatic loyalty &amp;
              early-bird discounts.
            </p>
          </div>

          {/* Search Card */}
          <form
            onSubmit={handleSearchSubmit}
            className="mt-10 rounded-2xl border border-white/15 bg-white/95 p-5 shadow-2xl backdrop-blur-md text-slate-900"
          >
            <div className="grid grid-cols-1 gap-4 md:grid-cols-4">
              <div>
                <label className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                  <PlaneTakeoff className="h-3.5 w-3.5 text-sky-600" />
                  Origin
                </label>
                <input
                  type="text"
                  required
                  value={origin}
                  onChange={(e) => setOrigin(e.target.value.toUpperCase())}
                  placeholder="e.g. DEL"
                  className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3.5 py-2.5 text-sm font-semibold uppercase text-slate-900 focus:border-sky-500 focus:bg-white focus:outline-none focus:ring-2 focus:ring-sky-500/20"
                />
              </div>

              <div>
                <label className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                  <PlaneLanding className="h-3.5 w-3.5 text-sky-600" />
                  Destination
                </label>
                <input
                  type="text"
                  required
                  value={destination}
                  onChange={(e) => setDestination(e.target.value.toUpperCase())}
                  placeholder="e.g. BOM"
                  className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3.5 py-2.5 text-sm font-semibold uppercase text-slate-900 focus:border-sky-500 focus:bg-white focus:outline-none focus:ring-2 focus:ring-sky-500/20"
                />
              </div>

              <div>
                <label className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                  <Calendar className="h-3.5 w-3.5 text-sky-600" />
                  Travel Date
                </label>
                <input
                  type="date"
                  required
                  value={dateOfTravel}
                  onChange={(e) => setDateOfTravel(e.target.value)}
                  className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3.5 py-2.5 text-sm font-medium text-slate-900 focus:border-sky-500 focus:bg-white focus:outline-none focus:ring-2 focus:ring-sky-500/20"
                />
              </div>

              <div className="flex items-end">
                <button
                  type="submit"
                  disabled={searching}
                  className="flex w-full items-center justify-center gap-2 rounded-xl bg-sky-600 px-5 py-2.5 text-sm font-semibold text-white shadow-md hover:bg-sky-700 disabled:opacity-60 transition-all cursor-pointer"
                >
                  <Search className="h-4 w-4" />
                  {searching ? "Searching..." : "Search Flights"}
                </button>
              </div>
            </div>

            <div className="mt-4 flex flex-wrap items-center gap-2 text-xs text-slate-500">
              <span className="font-medium">Popular Routes:</span>
              <button
                type="button"
                onClick={() => quickRoute("DEL", "BOM")}
                className="rounded-full border border-slate-200 bg-slate-50 px-3 py-1 font-medium text-slate-700 hover:border-sky-300 hover:bg-sky-50 hover:text-sky-700 transition-colors cursor-pointer"
              >
                DEL → BOM
              </button>
              <button
                type="button"
                onClick={() => quickRoute("BOM", "BLR")}
                className="rounded-full border border-slate-200 bg-slate-50 px-3 py-1 font-medium text-slate-700 hover:border-sky-300 hover:bg-sky-50 hover:text-sky-700 transition-colors cursor-pointer"
              >
                BOM → BLR
              </button>
              <button
                type="button"
                onClick={() => quickRoute("BLR", "DEL")}
                className="rounded-full border border-slate-200 bg-slate-50 px-3 py-1 font-medium text-slate-700 hover:border-sky-300 hover:bg-sky-50 hover:text-sky-700 transition-colors cursor-pointer"
              >
                BLR → DEL
              </button>
            </div>
          </form>
        </div>
      </section>

      {/* Search Results */}
      <section className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        {searchError && (
          <div className="mb-6 flex items-center gap-2.5 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            <AlertCircle className="h-5 w-5 shrink-0" />
            {searchError}
          </div>
        )}

        {results && (
          <div>
            <div className="mb-5 flex items-center justify-between">
              <h2 className="text-xl font-bold text-slate-900">
                Available Flights{" "}
                <span className="text-sm font-normal text-slate-500">
                  ({results.totalElements} found)
                </span>
              </h2>
            </div>

            {results.content.length === 0 ? (
              <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-12 text-center">
                <PlaneTakeoff className="mx-auto h-10 w-10 text-slate-400" />
                <h3 className="mt-3 text-base font-semibold text-slate-900">
                  No scheduled flights found
                </h3>
                <p className="mt-1 text-sm text-slate-500">
                  Try another route or travel date (seeded sample flights are
                  available for the next 5 days).
                </p>
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-4">
                {results.content.map((flight) => (
                  <div
                    key={flight.flightScheduleId}
                    className="flex flex-col justify-between gap-5 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm hover:border-sky-200 hover:shadow-md transition-all md:flex-row md:items-center"
                  >
                    <div className="flex-1 space-y-2">
                      <div className="flex items-center gap-2.5">
                        <span className="rounded-md bg-sky-100 px-2.5 py-0.5 text-xs font-bold text-sky-800">
                          {flight.carrierName}
                        </span>
                        <span className="text-sm font-semibold text-slate-700">
                          {flight.flightName}
                        </span>
                        <span className="text-xs text-slate-400">•</span>
                        <span className="text-xs font-medium text-slate-500">
                          {flight.dateOfTravel}
                        </span>
                      </div>

                      <div className="flex items-center gap-4 pt-1">
                        <div>
                          <div className="text-xl font-bold tabular-nums text-slate-900">
                            {flight.departureTime.slice(0, 5)}
                          </div>
                          <div className="text-xs font-semibold text-slate-500">
                            {flight.origin}
                          </div>
                        </div>

                        <div className="flex flex-1 max-w-[140px] items-center gap-1.5 text-slate-400">
                          <div className="h-px flex-1 bg-slate-300" />
                          <ArrowRight className="h-4 w-4 text-sky-600" />
                          <div className="h-px flex-1 bg-slate-300" />
                        </div>

                        <div>
                          <div className="text-xl font-bold tabular-nums text-slate-900">
                            {flight.arrivalTime.slice(0, 5)}
                          </div>
                          <div className="text-xs font-semibold text-slate-500">
                            {flight.destination}
                          </div>
                        </div>
                      </div>

                      <div className="flex flex-wrap gap-2 pt-2 text-xs">
                        <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 font-medium text-emerald-700">
                          Economy: {flight.availableEconomySeats} seats
                        </span>
                        <span className="rounded-full bg-indigo-50 px-2.5 py-0.5 font-medium text-indigo-700">
                          Business: {flight.availableBusinessSeats} seats
                        </span>
                        <span className="rounded-full bg-amber-50 px-2.5 py-0.5 font-medium text-amber-700">
                          Executive: {flight.availableExecutiveSeats} seats
                        </span>
                      </div>
                    </div>

                    <div className="flex items-center justify-between gap-5 border-t border-slate-100 pt-4 md:border-t-0 md:border-l md:pl-6 md:pt-0">
                      <div className="text-left md:text-right">
                        <div className="text-xs text-slate-500">
                          Base Fare / seat
                        </div>
                        <div className="text-2xl font-bold tabular-nums text-slate-900">
                          ₹{flight.airFare.toLocaleString("en-IN")}
                        </div>
                      </div>
                      <button
                        onClick={() => openBookingModal(flight)}
                        className="rounded-xl bg-slate-900 px-5 py-2.5 text-sm font-semibold text-white hover:bg-sky-600 transition-colors cursor-pointer"
                      >
                        {user ? "Book Now" : "Sign In to Book"}
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}

            {/* Pagination */}
            {results.totalPages > 1 && (
              <div className="mt-6 flex items-center justify-center gap-3">
                <button
                  disabled={results.first}
                  onClick={() => runSearch(results.page - 1)}
                  className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40 cursor-pointer"
                >
                  <ChevronLeft className="h-4 w-4" />
                  Prev
                </button>
                <span className="text-sm text-slate-600">
                  Page {results.page + 1} of {results.totalPages}
                </span>
                <button
                  disabled={results.last}
                  onClick={() => runSearch(results.page + 1)}
                  className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40 cursor-pointer"
                >
                  Next
                  <ChevronRight className="h-4 w-4" />
                </button>
              </div>
            )}
          </div>
        )}
      </section>

      {/* Booking Modal */}
      {selectedFlight && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-sm">
          <div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl">
            <div className="flex items-start justify-between border-b border-slate-100 pb-4">
              <div>
                <h3 className="text-lg font-bold text-slate-900">
                  Book Flight {selectedFlight.flightName}
                </h3>
                <p className="text-sm text-slate-500">
                  {selectedFlight.carrierName} • {selectedFlight.origin} →{" "}
                  {selectedFlight.destination} on {selectedFlight.dateOfTravel}
                </p>
              </div>
              <button
                onClick={() => setSelectedFlight(null)}
                className="rounded-lg p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-700 cursor-pointer"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            {bookingSuccess ? (
              <div className="py-6 text-center space-y-4">
                <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-emerald-100 text-emerald-600">
                  <CheckCircle2 className="h-7 w-7" />
                </div>
                <div>
                  <h4 className="text-lg font-bold text-slate-900">
                    Booking Confirmed!
                  </h4>
                  <p className="text-sm text-slate-500">
                    Booking ID #{bookingSuccess.bookingId} •{" "}
                    {bookingSuccess.noOfSeats} {bookingSuccess.seatCategory}{" "}
                    seat(s)
                  </p>
                </div>
                <div className="rounded-xl bg-slate-50 p-4 text-sm">
                  <div className="flex justify-between">
                    <span className="text-slate-500">Final Amount Paid</span>
                    <span className="font-bold text-slate-900">
                      ₹{bookingSuccess.bookingAmount.toLocaleString("en-IN")}
                    </span>
                  </div>
                </div>
                <div className="flex gap-3 pt-2">
                  <button
                    onClick={() => setSelectedFlight(null)}
                    className="flex-1 rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
                  >
                    Close
                  </button>
                  <button
                    onClick={() => router.push("/bookings")}
                    className="flex-1 rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-700 cursor-pointer"
                  >
                    View My Bookings
                  </button>
                </div>
              </div>
            ) : (
              <form
                onSubmit={handleRequestBookingConfirmation}
                className="mt-5 space-y-4"
              >
                {bookingError && (
                  <div className="flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
                    <AlertCircle className="h-4 w-4 shrink-0" />
                    {bookingError}
                  </div>
                )}

                <div>
                  <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Cabin Class
                  </label>
                  <div className="grid grid-cols-3 gap-2">
                    {(["ECONOMY", "BUSINESS", "EXECUTIVE"] as SeatCategory[]).map(
                      (cat) => (
                        <button
                          key={cat}
                          type="button"
                          onClick={() => setSeatCategory(cat)}
                          className={`rounded-xl border px-3 py-2.5 text-xs font-semibold transition-all cursor-pointer ${
                            seatCategory === cat
                              ? "border-sky-600 bg-sky-50 text-sky-700"
                              : "border-slate-200 bg-white text-slate-600 hover:bg-slate-50"
                          }`}
                        >
                          {cat}
                          <div className="mt-0.5 text-[10px] font-normal text-slate-500">
                            {cat === "ECONOMY"
                              ? `${selectedFlight.availableEconomySeats} left`
                              : cat === "BUSINESS"
                              ? `${selectedFlight.availableBusinessSeats} left (2x)`
                              : `${selectedFlight.availableExecutiveSeats} left (5x)`}
                          </div>
                        </button>
                      )
                    )}
                  </div>
                </div>

                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                  <div>
                    <label className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                      <Users className="h-3.5 w-3.5" />
                      Number of Seats
                    </label>
                    <input
                      type="number"
                      min={1}
                      max={20}
                      required
                      value={noOfSeats}
                      onChange={(e) =>
                        setNoOfSeats(
                          Math.min(20, Math.max(1, Number(e.target.value)))
                        )
                      }
                      className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm font-semibold focus:border-sky-500 focus:outline-none"
                    />
                  </div>
                  <div>
                    <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-500">
                      Passenger Name(s)
                    </label>
                    <input
                      type="text"
                      maxLength={500}
                      value={passengerNames}
                      onChange={(e) => setPassengerNames(e.target.value)}
                      placeholder="e.g. Kuldeep V, Priya S"
                      className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm focus:border-sky-500 focus:outline-none"
                    />
                  </div>
                </div>

                {/* Live Fare Quote Breakdown */}
                <div className="rounded-xl bg-slate-50 p-4 text-sm space-y-1.5 border border-slate-100">
                  {quoteLoading ? (
                    <div className="text-xs text-slate-500">
                      Calculating live fare quote...
                    </div>
                  ) : quote ? (
                    <>
                      <div className="flex justify-between text-slate-600">
                        <span>Gross Fare ({noOfSeats} × ₹{quote.baseFarePerSeat.toLocaleString("en-IN")} × {quote.classMultiplier}x)</span>
                        <span>₹{quote.grossTotal.toLocaleString("en-IN")}</span>
                      </div>
                      {quote.totalDiscountAmount > 0 && (
                        <div className="flex justify-between text-emerald-700 font-medium">
                          <span>Discounts Saved</span>
                          <span>-₹{quote.totalDiscountAmount.toLocaleString("en-IN")}</span>
                        </div>
                      )}
                      {quote.appliedDiscounts.length > 0 && (
                        <div className="flex flex-wrap gap-1.5 pt-1">
                          {quote.appliedDiscounts.map((d) => (
                            <span
                              key={d}
                              className="inline-flex items-center gap-1 rounded-full bg-emerald-100 px-2 py-0.5 text-[11px] font-semibold text-emerald-800"
                            >
                              <Tag className="h-3 w-3" />
                              {d}
                            </span>
                          ))}
                        </div>
                      )}
                      <div className="flex justify-between border-t border-slate-200 pt-2 text-base font-bold text-slate-900">
                        <span>Final Payable</span>
                        <span>₹{quote.finalTotalAmount.toLocaleString("en-IN")}</span>
                      </div>
                    </>
                  ) : (
                    <div className="text-xs text-slate-500">
                      Final fare with loyalty &amp; early-bird discounts will be
                      computed on checkout.
                    </div>
                  )}
                </div>

                <div className="flex gap-3 pt-2">
                  <button
                    type="button"
                    onClick={() => setSelectedFlight(null)}
                    className="flex-1 rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={bookingLoading}
                    className="flex-1 rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-700 disabled:opacity-60 cursor-pointer"
                  >
                    {bookingLoading ? "Confirming..." : "Review & Book"}
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}

      <ConfirmDialog
        open={confirmBookOpen}
        title="Confirm Flight Booking?"
        description={
          selectedFlight
            ? `Reserve ${noOfSeats} ${seatCategory} seat(s) on ${selectedFlight.flightName} (${selectedFlight.origin} → ${selectedFlight.destination}) on ${selectedFlight.dateOfTravel}${
                quote
                  ? ` for ₹${quote.finalTotalAmount.toLocaleString("en-IN")}`
                  : ""
              }?`
            : ""
        }
        confirmLabel="Confirm & Pay"
        loading={bookingLoading}
        onConfirm={handleConfirmBooking}
        onCancel={() => setConfirmBookOpen(false)}
      />
    </div>
  );
}
