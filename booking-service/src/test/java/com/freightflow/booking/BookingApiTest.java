package com.freightflow.booking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BookingApiTest {

    @LocalServerPort int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/v1/";
    }

    static String isoSlot(LocalDateTime t) {
        return t.truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private Map<String, Object> validBooking(){
        Map<String, Object> m = new HashMap<>();
        m.put("containerId", "MSKU1234567");
        m.put("gateId", "GATE-01");
        m.put("weightKg", 12000);
        m.put("slot", isoSlot(LocalDateTime.now().plusDays(1)));
        return m;
    }

    @Test
    void createBooking_returns201WithLocationAndConfirmedStatus() {
    given().contentType(ContentType.JSON).body(validBooking())
    .when().post("/bookings")
    .then().statusCode(201)
        .header("Location", containsString("/bookings/"))
        .body("id", notNullValue())
        .body("status", equalTo("CONFIRMED"));

    }

    @Test
    void invalidContainerId_returns400() {
        Map<String, Object> body = validBooking();
        body.put("containerId", "bad");
        given().contentType(ContentType.JSON).body(body)
        .when().post("/bookings")
        .then().statusCode(400);
    }

    @Test
    void UnknownBooking_returns404() {
        given().get("/bookings/does-not-exist")
        .then().statusCode(404);
    }

    @Test
    void weightAboveMax_returns400() {
         Map<String, Object> body = validBooking();
         body.put("weightKg", 30481);
         given().contentType(ContentType.JSON).body(body)
         .when().post("/bookings")
         .then().statusCode(400);
}

    @Test
    void slotLessThanTwoHoursAhead_returns400() {
         Map<String, Object> body = validBooking();
         body.put("slot", isoSlot(LocalDateTime.now().plusHours(1)));
         given().contentType(ContentType.JSON).body(body)
         .when().post("/bookings")
         .then().statusCode(400);
}

}

