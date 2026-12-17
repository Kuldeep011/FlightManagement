package com.ams.easygo;

import com.ams.easygo.dto.auth.LoginRequest;
import com.ams.easygo.dto.auth.RegisterRequest;
import com.ams.easygo.dto.booking.BookingRequest;
import com.ams.easygo.dto.booking.FlightSearchRequest;
import com.ams.easygo.dto.carrier.CarrierRequest;
import com.ams.easygo.dto.flight.FlightRequest;
import com.ams.easygo.dto.schedule.FlightScheduleRequest;
import com.ams.easygo.entity.User;
import com.ams.easygo.entity.enums.CustomerCategory;
import com.ams.easygo.entity.enums.Role;
import com.ams.easygo.entity.enums.SeatCategory;
import com.ams.easygo.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EasygoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String customerToken;
    private Long customerId;

    @BeforeEach
    void setupUsers() throws Exception {
        if (!userRepository.existsByUserName("admin_user")) {
            User admin = new User();
            admin.setUserName("admin_user");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setPhone(9999999999L);
            admin.setEmailId("admin@easygo.com");
            admin.setLogined(false);
            userRepository.save(admin);
        }

        if (!userRepository.existsByUserName("john_doe")) {
            RegisterRequest reg = new RegisterRequest(
                    "john_doe", "secret123", CustomerCategory.GOLD,
                    9876543210L, "john@easygo.com",
                    "123 Main St", null, "Mumbai", "MH", "India", 400001L,
                    LocalDate.of(1995, 5, 15)
            );
            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(reg)))
                    .andExpect(status().isCreated());
        }

        adminToken = loginAndGetToken("admin_user", "admin123");
        MvcResult custLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("john_doe", "secret123"))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode custNode = objectMapper.readTree(custLogin.getResponse().getContentAsString()).path("data");
        customerToken = custNode.path("token").asText();
        customerId = custNode.path("userId").asLong();
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(username, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("token").asText();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void validationErrorReturns400WithFieldErrors() throws Exception {
        RegisterRequest invalid = new RegisterRequest(
                "ab", "123", CustomerCategory.SILVER,
                -1L, "not-an-email",
                null, null, null, null, null, null, null
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.userName").exists())
                .andExpect(jsonPath("$.validationErrors.emailId").exists());
    }

    @Test
    void customerCannotAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/carriers")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void endToEndCarrierFlightScheduleSearchBookingAndCancel() throws Exception {
        // 1. Admin creates Carrier
        CarrierRequest carrierReq = new CarrierRequest(
                "EasyGo Air", 5.0, 10.0, 15.0, 5.0,
                50.0, 25.0, 10.0, 5.0, 10.0, 15.0
        );
        MvcResult carrierRes = mockMvc.perform(post("/api/v1/carriers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carrierReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long carrierId = objectMapper.readTree(carrierRes.getResponse().getContentAsString())
                .path("data").path("carrierId").asLong();

        // 2. Admin creates Flight
        FlightRequest flightReq = new FlightRequest(
                "EG-101", carrierId, "DEL", "BOM", 5000.0, 100, 20, 10
        );
        MvcResult flightRes = mockMvc.perform(post("/api/v1/flights")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(flightReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long flightId = objectMapper.readTree(flightRes.getResponse().getContentAsString())
                .path("data").path("flightId").asLong();

        // 3. Admin schedules Flight
        LocalDate travelDate = LocalDate.now().plusDays(45);
        FlightScheduleRequest scheduleReq = new FlightScheduleRequest(
                flightId, travelDate, LocalTime.of(12, 30), LocalTime.of(10, 0)
        );
        mockMvc.perform(post("/api/v1/schedules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduleReq)))
                .andExpect(status().isCreated());

        // 4. Search available flights (paginated)
        FlightSearchRequest searchReq = new FlightSearchRequest("del", "bom", travelDate);
        mockMvc.perform(post("/api/v1/bookings/search?page=0&size=5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(searchReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].flightName").value("EG-101"))
                .andExpect(jsonPath("$.data.content[0].availableEconomySeats").value(100));

        // 5. Customer books 2 Economy seats
        BookingRequest bookingReq = new BookingRequest(flightId, customerId, 2, SeatCategory.ECONOMY, travelDate);
        MvcResult bookingRes = mockMvc.perform(post("/api/v1/bookings")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.bookingStatus").value("BOOKED"))
                .andReturn();
        long bookingId = objectMapper.readTree(bookingRes.getResponse().getContentAsString())
                .path("data").path("bookingId").asLong();

        // 6. Check upcoming bookings (paginated)
        mockMvc.perform(get("/api/v1/bookings/history/upcoming/" + customerId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        // 7. Cancel booking
        mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookingStatus").value("CANCELLED"));
    }

    @Test
    void idorPreventionAndTokenRevocationWork() throws Exception {
        // Create second customer
        RegisterRequest otherReg = new RegisterRequest(
                "alice_user", "secret123", CustomerCategory.SILVER,
                9123456780L, "alice@easygo.com",
                null, null, null, null, null, null, null
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(otherReg)))
                .andExpect(status().isCreated());

        String aliceToken = loginAndGetToken("alice_user", "secret123");

        // Alice cannot view john_doe's bookings (IDOR blocked -> 403)
        mockMvc.perform(get("/api/v1/bookings/history/upcoming/" + customerId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isForbidden());

        // Logout john_doe revokes his JWT -> subsequent call returns 401
        mockMvc.perform(post("/api/v1/auth/logout/" + customerId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/bookings/history/upcoming/" + customerId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isUnauthorized());
    }
}
