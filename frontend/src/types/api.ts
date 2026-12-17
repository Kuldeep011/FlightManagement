export type Role = "ADMIN" | "CUSTOMER";
export type CustomerCategory = "SILVER" | "GOLD" | "PLATINUM";
export type SeatCategory = "ECONOMY" | "BUSINESS" | "EXECUTIVE";
export type BookingStatus = "BOOKED" | "TRAVEL_COMPLETED" | "CANCELLED";

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  validationErrors?: Record<string, string>;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresInMs: number;
  userId: number;
  userName: string;
  role: Role;
}

export interface UserResponse {
  userId: number;
  userName: string;
  role: Role;
  customerCategory: CustomerCategory | null;
  phone: number;
  emailId: string;
  address1?: string;
  address2?: string;
  city?: string;
  state?: string;
  country?: string;
  zipCode?: number;
  dob?: string;
  isLogined: boolean;
}

export interface CarrierResponse {
  carrierId: number;
  carrierName: string;
  discountPercentageThirtyDaysAdvanceBooking: number;
  discountPercentageSixtyDaysAdvanceBooking: number;
  discountPercentageNinetyDaysAdvanceBooking: number;
  bulkBookingDiscount: number;
  refundPercentageForTicketCancellation2DaysBeforeTravelDate: number;
  refundPercentageForTicketCancellation10DaysBeforeTravelDate: number;
  refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate: number;
  silverUserDiscount: number;
  goldUserDiscount: number;
  platinumUserDiscount: number;
}

export interface FlightResponse {
  flightId: number;
  flightName: string;
  carrierId: number;
  carrierName: string;
  origin: string;
  destination: string;
  airFare: number;
  seatCapacityEconomyClass: number;
  seatCapacityBusinessClass: number;
  seatCapacityExecutiveClass: number;
}

export interface FlightScheduleResponse {
  flightScheduleId: number;
  flightId: number;
  flightName: string;
  carrierName: string;
  origin: string;
  destination: string;
  dateOfTravel: string;
  arrivalTime: string;
  departureTime: string;
  economyClassBookedCount: number;
  businessClassBookedCount: number;
  executiveClassBookedCount: number;
}

export interface ScheduleCancellationLossResponse {
  totalRefund: number;
  compensation: number;
  totalLoss: number;
}

export interface AvailableFlightResponse {
  flightScheduleId: number;
  flightId: number;
  flightName: string;
  carrierId: number;
  carrierName: string;
  origin: string;
  destination: string;
  dateOfTravel: string;
  arrivalTime: string;
  departureTime: string;
  airFare: number;
  availableEconomySeats: number;
  availableBusinessSeats: number;
  availableExecutiveSeats: number;
}

export interface BookingResponse {
  bookingId: number;
  flightId: number;
  flightName: string;
  carrierName: string;
  origin: string;
  destination: string;
  userId: number;
  noOfSeats: number;
  seatCategory: SeatCategory;
  dateOfTravel: string;
  arrivalTime: string;
  departureTime: string;
  bookingStatus: BookingStatus;
  bookingAmount: number;
  refundAmount: number | null;
  passengerNames: string | null;
}

export interface FareQuoteResponse {
  baseFarePerSeat: number;
  classMultiplier: number;
  grossTotal: number;
  totalDiscountAmount: number;
  finalTotalAmount: number;
  appliedDiscounts: string[];
}

export interface BookingCancellationResponse {
  bookingId: number;
  bookingStatus: BookingStatus;
  originalAmount: number;
  refundAmount: number;
}
