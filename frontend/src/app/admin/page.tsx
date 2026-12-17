"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  Building2,
  Plane,
  CalendarClock,
  Plus,
  Trash2,
  AlertCircle,
  CheckCircle2,
} from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { apiRequest, ApiClientError } from "@/lib/api";
import {
  CarrierResponse,
  FlightResponse,
  FlightScheduleResponse,
  PageResponse,
  ScheduleCancellationLossResponse,
} from "@/types/api";

type AdminTab = "carriers" | "flights" | "schedules";

export default function AdminPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();

  const [tab, setTab] = useState<AdminTab>("carriers");
  const [carriers, setCarriers] = useState<CarrierResponse[]>([]);
  const [flights, setFlights] = useState<FlightResponse[]>([]);
  const [schedules, setSchedules] = useState<FlightScheduleResponse[]>([]);

  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Carrier form
  const [carrierName, setCarrierName] = useState("");
  const [silverDisc, setSilverDisc] = useState(5);
  const [goldDisc, setGoldDisc] = useState(10);
  const [platDisc, setPlatDisc] = useState(15);

  // Flight form
  const [flightName, setFlightName] = useState("");
  const [flightCarrierId, setFlightCarrierId] = useState<number>(0);
  const [flightOrigin, setFlightOrigin] = useState("");
  const [flightDest, setFlightDest] = useState("");
  const [airFare, setAirFare] = useState(5000);
  const [ecoCap, setEcoCap] = useState(120);
  const [bizCap, setBizCap] = useState(20);
  const [execCap, setExecCap] = useState(8);

  // Schedule form
  const [schedFlightId, setSchedFlightId] = useState<number>(0);
  const [schedDate, setSchedDate] = useState("");
  const [depTime, setDepTime] = useState("09:00");
  const [arrTime, setArrTime] = useState("11:30");

  useEffect(() => {
    setSchedDate(new Date(Date.now() + 86400000 * 6).toISOString().split("T")[0]);
  }, []);

  const loadAll = useCallback(async () => {
    setError(null);
    try {
      const [cRes, fRes, sRes] = await Promise.all([
        apiRequest<PageResponse<CarrierResponse>>("/carriers?page=0&size=50"),
        apiRequest<PageResponse<FlightResponse>>("/flights?page=0&size=50"),
        apiRequest<PageResponse<FlightScheduleResponse>>(
          "/schedules?page=0&size=50"
        ),
      ]);
      setCarriers(cRes.content);
      setFlights(fRes.content);
      setSchedules(sRes.content);
      if (cRes.content.length > 0 && flightCarrierId === 0) {
        setFlightCarrierId(cRes.content[0].carrierId);
      }
      if (fRes.content.length > 0 && schedFlightId === 0) {
        setSchedFlightId(fRes.content[0].flightId);
      }
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to load admin data"
      );
    }
  }, [flightCarrierId, schedFlightId]);

  useEffect(() => {
    if (!authLoading) {
      if (!user) {
        router.push("/login");
      } else if (user.role !== "ADMIN") {
        router.push("/");
      } else {
        loadAll();
      }
    }
  }, [authLoading, user, router, loadAll]);

  const handleCreateCarrier = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setNotice(null);
    try {
      await apiRequest<CarrierResponse>("/carriers", {
        method: "POST",
        body: JSON.stringify({
          carrierName,
          discountPercentageThirtyDaysAdvanceBooking: 5,
          discountPercentageSixtyDaysAdvanceBooking: 10,
          discountPercentageNinetyDaysAdvanceBooking: 15,
          bulkBookingDiscount: 5,
          refundPercentageForTicketCancellation2DaysBeforeTravelDate: 50,
          refundPercentageForTicketCancellation10DaysBeforeTravelDate: 25,
          refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate: 10,
          silverUserDiscount: silverDisc,
          goldUserDiscount: goldDisc,
          platinumUserDiscount: platDisc,
        }),
      });
      setCarrierName("");
      setNotice("Carrier created successfully");
      loadAll();
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to create carrier"
      );
    }
  };

  const handleDeleteCarrier = async (id: number) => {
    setError(null);
    setNotice(null);
    try {
      await apiRequest<void>(`/carriers/${id}`, { method: "DELETE" });
      setNotice("Carrier deleted");
      loadAll();
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to delete carrier"
      );
    }
  };

  const handleCreateFlight = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setNotice(null);
    try {
      await apiRequest<FlightResponse>("/flights", {
        method: "POST",
        body: JSON.stringify({
          flightName,
          carrierId: flightCarrierId,
          origin: flightOrigin,
          destination: flightDest,
          airFare,
          seatCapacityEconomyClass: ecoCap,
          seatCapacityBusinessClass: bizCap,
          seatCapacityExecutiveClass: execCap,
        }),
      });
      setFlightName("");
      setFlightOrigin("");
      setFlightDest("");
      setNotice("Flight created successfully");
      loadAll();
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to create flight"
      );
    }
  };

  const handleDeleteFlight = async (id: number) => {
    setError(null);
    setNotice(null);
    try {
      await apiRequest<void>(`/flights/${id}`, { method: "DELETE" });
      setNotice("Flight deleted");
      loadAll();
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to delete flight"
      );
    }
  };

  const handleCreateSchedule = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setNotice(null);
    try {
      await apiRequest<FlightScheduleResponse>("/schedules", {
        method: "POST",
        body: JSON.stringify({
          flightId: schedFlightId,
          dateOfTravel: schedDate,
          departureTime: `${depTime}:00`,
          arrivalTime: `${arrTime}:00`,
        }),
      });
      setNotice("Flight scheduled successfully");
      loadAll();
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to schedule flight"
      );
    }
  };

  const handleDeleteSchedule = async (id: number) => {
    setError(null);
    setNotice(null);
    try {
      const res = await apiRequest<ScheduleCancellationLossResponse>(
        `/schedules/${id}`,
        { method: "DELETE" }
      );
      setNotice(
        `Schedule cancelled. Refund: ₹${res.totalRefund}, Compensation: ₹${res.compensation}, Total Loss: ₹${res.totalLoss}`
      );
      loadAll();
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to delete schedule"
      );
    }
  };

  if (authLoading || !user || user.role !== "ADMIN") {
    return (
      <div className="mx-auto max-w-6xl px-4 py-12 text-center text-sm text-slate-500">
        Verifying admin access...
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Admin Portal</h1>
          <p className="text-sm text-slate-500">
            Manage airline carriers, fleet flights, and travel schedules
          </p>
        </div>

        <div className="inline-flex rounded-xl border border-slate-200 bg-white p-1">
          <button
            onClick={() => setTab("carriers")}
            className={`inline-flex items-center gap-1.5 rounded-lg px-4 py-2 text-sm font-medium cursor-pointer ${
              tab === "carriers"
                ? "bg-slate-900 text-white"
                : "text-slate-600 hover:text-slate-900"
            }`}
          >
            <Building2 className="h-4 w-4" />
            Carriers ({carriers.length})
          </button>
          <button
            onClick={() => setTab("flights")}
            className={`inline-flex items-center gap-1.5 rounded-lg px-4 py-2 text-sm font-medium cursor-pointer ${
              tab === "flights"
                ? "bg-slate-900 text-white"
                : "text-slate-600 hover:text-slate-900"
            }`}
          >
            <Plane className="h-4 w-4" />
            Flights ({flights.length})
          </button>
          <button
            onClick={() => setTab("schedules")}
            className={`inline-flex items-center gap-1.5 rounded-lg px-4 py-2 text-sm font-medium cursor-pointer ${
              tab === "schedules"
                ? "bg-slate-900 text-white"
                : "text-slate-600 hover:text-slate-900"
            }`}
          >
            <CalendarClock className="h-4 w-4" />
            Schedules ({schedules.length})
          </button>
        </div>
      </div>

      {notice && (
        <div className="mt-5 flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
          <CheckCircle2 className="h-4 w-4 shrink-0" />
          {notice}
        </div>
      )}

      {error && (
        <div className="mt-5 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          <AlertCircle className="h-4 w-4 shrink-0" />
          {error}
        </div>
      )}

      {/* Carriers Tab */}
      {tab === "carriers" && (
        <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-3">
          <form
            onSubmit={handleCreateCarrier}
            className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm space-y-4 h-fit"
          >
            <h2 className="text-base font-bold text-slate-900">Add Carrier</h2>
            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
                Carrier Name
              </label>
              <input
                type="text"
                required
                value={carrierName}
                onChange={(e) => setCarrierName(e.target.value)}
                placeholder="e.g. Akasa Air"
                className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <div className="grid grid-cols-3 gap-2">
              <div>
                <label className="mb-1 block text-[11px] font-semibold text-slate-500">
                  Silver %
                </label>
                <input
                  type="number"
                  min={0}
                  max={100}
                  value={silverDisc}
                  onChange={(e) => setSilverDisc(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-200 px-2.5 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-[11px] font-semibold text-slate-500">
                  Gold %
                </label>
                <input
                  type="number"
                  min={0}
                  max={100}
                  value={goldDisc}
                  onChange={(e) => setGoldDisc(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-200 px-2.5 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-[11px] font-semibold text-slate-500">
                  Platinum %
                </label>
                <input
                  type="number"
                  min={0}
                  max={100}
                  value={platDisc}
                  onChange={(e) => setPlatDisc(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-200 px-2.5 py-2 text-sm"
                />
              </div>
            </div>
            <button
              type="submit"
              className="flex w-full items-center justify-center gap-1.5 rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-700 cursor-pointer"
            >
              <Plus className="h-4 w-4" />
              Create Carrier
            </button>
          </form>

          <div className="lg:col-span-2 space-y-3">
            {carriers.map((c) => (
              <div
                key={c.carrierId}
                className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
              >
                <div>
                  <div className="font-bold text-slate-900">
                    {c.carrierName}
                  </div>
                  <div className="mt-1 text-xs text-slate-500">
                    Tier Discounts: Silver {c.silverUserDiscount}% • Gold{" "}
                    {c.goldUserDiscount}% • Platinum {c.platinumUserDiscount}%
                  </div>
                </div>
                <button
                  onClick={() => handleDeleteCarrier(c.carrierId)}
                  className="rounded-lg p-2 text-slate-400 hover:bg-rose-50 hover:text-rose-600 cursor-pointer"
                  title="Delete Carrier"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Flights Tab */}
      {tab === "flights" && (
        <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-3">
          <form
            onSubmit={handleCreateFlight}
            className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm space-y-3 h-fit"
          >
            <h2 className="text-base font-bold text-slate-900">Add Flight</h2>
            <input
              type="text"
              required
              placeholder="Flight Name (e.g. QP-112)"
              value={flightName}
              onChange={(e) => setFlightName(e.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <select
              value={flightCarrierId}
              onChange={(e) => setFlightCarrierId(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm"
            >
              {carriers.map((c) => (
                <option key={c.carrierId} value={c.carrierId}>
                  {c.carrierName}
                </option>
              ))}
            </select>
            <div className="grid grid-cols-2 gap-2">
              <input
                type="text"
                required
                placeholder="Origin (DEL)"
                value={flightOrigin}
                onChange={(e) => setFlightOrigin(e.target.value.toUpperCase())}
                className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm uppercase"
              />
              <input
                type="text"
                required
                placeholder="Destination (GOI)"
                value={flightDest}
                onChange={(e) => setFlightDest(e.target.value.toUpperCase())}
                className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm uppercase"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-500">
                Base Airfare (₹)
              </label>
              <input
                type="number"
                min={1}
                required
                value={airFare}
                onChange={(e) => setAirFare(Number(e.target.value))}
                className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <div className="grid grid-cols-3 gap-2">
              <div>
                <label className="mb-1 block text-[11px] font-semibold text-slate-500">
                  Eco Seats
                </label>
                <input
                  type="number"
                  min={0}
                  value={ecoCap}
                  onChange={(e) => setEcoCap(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-200 px-2.5 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-[11px] font-semibold text-slate-500">
                  Biz Seats
                </label>
                <input
                  type="number"
                  min={0}
                  value={bizCap}
                  onChange={(e) => setBizCap(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-200 px-2.5 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-[11px] font-semibold text-slate-500">
                  Exec Seats
                </label>
                <input
                  type="number"
                  min={0}
                  value={execCap}
                  onChange={(e) => setExecCap(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-200 px-2.5 py-2 text-sm"
                />
              </div>
            </div>
            <button
              type="submit"
              className="flex w-full items-center justify-center gap-1.5 rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-700 cursor-pointer"
            >
              <Plus className="h-4 w-4" />
              Create Flight
            </button>
          </form>

          <div className="lg:col-span-2 space-y-3">
            {flights.map((f) => (
              <div
                key={f.flightId}
                className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
              >
                <div>
                  <div className="flex items-center gap-2">
                    <span className="rounded bg-sky-100 px-2 py-0.5 text-xs font-bold text-sky-800">
                      {f.carrierName}
                    </span>
                    <span className="font-bold text-slate-900">
                      {f.flightName}
                    </span>
                    <span className="text-sm font-semibold text-slate-600">
                      {f.origin} → {f.destination}
                    </span>
                  </div>
                  <div className="mt-1 text-xs text-slate-500">
                    Fare: ₹{f.airFare.toLocaleString("en-IN")} • Eco:{" "}
                    {f.seatCapacityEconomyClass} | Biz:{" "}
                    {f.seatCapacityBusinessClass} | Exec:{" "}
                    {f.seatCapacityExecutiveClass}
                  </div>
                </div>
                <button
                  onClick={() => handleDeleteFlight(f.flightId)}
                  className="rounded-lg p-2 text-slate-400 hover:bg-rose-50 hover:text-rose-600 cursor-pointer"
                  title="Delete Flight"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Schedules Tab */}
      {tab === "schedules" && (
        <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-3">
          <form
            onSubmit={handleCreateSchedule}
            className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm space-y-3 h-fit"
          >
            <h2 className="text-base font-bold text-slate-900">
              Schedule Flight
            </h2>
            <select
              value={schedFlightId}
              onChange={(e) => setSchedFlightId(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm"
            >
              {flights.map((f) => (
                <option key={f.flightId} value={f.flightId}>
                  {f.flightName} ({f.origin} → {f.destination})
                </option>
              ))}
            </select>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-500">
                Travel Date
              </label>
              <input
                type="date"
                required
                value={schedDate}
                onChange={(e) => setSchedDate(e.target.value)}
                className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <div className="grid grid-cols-2 gap-2">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-500">
                  Departure
                </label>
                <input
                  type="time"
                  required
                  value={depTime}
                  onChange={(e) => setDepTime(e.target.value)}
                  className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-500">
                  Arrival
                </label>
                <input
                  type="time"
                  required
                  value={arrTime}
                  onChange={(e) => setArrTime(e.target.value)}
                  className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
                />
              </div>
            </div>
            <button
              type="submit"
              className="flex w-full items-center justify-center gap-1.5 rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-700 cursor-pointer"
            >
              <Plus className="h-4 w-4" />
              Create Schedule
            </button>
          </form>

          <div className="lg:col-span-2 space-y-3">
            {schedules.map((s) => (
              <div
                key={s.flightScheduleId}
                className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
              >
                <div>
                  <div className="flex items-center gap-2">
                    <span className="rounded bg-sky-100 px-2 py-0.5 text-xs font-bold text-sky-800">
                      {s.carrierName}
                    </span>
                    <span className="font-bold text-slate-900">
                      {s.flightName}
                    </span>
                    <span className="text-sm font-semibold text-slate-600">
                      {s.origin} → {s.destination}
                    </span>
                  </div>
                  <div className="mt-1 text-xs text-slate-500">
                    Date: {s.dateOfTravel} • {s.departureTime.slice(0, 5)} –{" "}
                    {s.arrivalTime.slice(0, 5)} • Booked (E/B/Ex):{" "}
                    {s.economyClassBookedCount}/{s.businessClassBookedCount}/
                    {s.executiveClassBookedCount}
                  </div>
                </div>
                <button
                  onClick={() => handleDeleteSchedule(s.flightScheduleId)}
                  className="rounded-lg p-2 text-slate-400 hover:bg-rose-50 hover:text-rose-600 cursor-pointer"
                  title="Delete Schedule"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
