package com.example.idv.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import com.example.idv.support.Td3Mrz;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DocumentVerificationApiTest {

    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/v1/documents";
    }

    @Test
    void acceptsValidPassport() {
        Td3Mrz mrz = Td3Mrz.passport();

        given().contentType(ContentType.JSON).body(request(mrz.line1(), mrz.line2()))
        .when().post("/verify")
        .then().statusCode(200)
                .body("decision", equalTo("ACCEPTED"))
                .body("reasons", empty())
                .body("failedChecks", empty());
    }

    @Test
    void rejectsPassportWithWrongCheckDigit() {
        Td3Mrz mrz = Td3Mrz.passport();
        String line2 = mrz.line2();
        char wrong = (char) ('0' + (line2.charAt(9) - '0' + 1) % 10);
        String tampered = line2.substring(0, 9) + wrong + line2.substring(10);

        given().contentType(ContentType.JSON).body(request(mrz.line1(), tampered))
        .when().post("/verify")
        .then().statusCode(200)
                .body("decision", equalTo("REJECTED"))
                .body("reasons", contains("CHECK_DIGIT_MISMATCH"))
                .body("failedChecks", hasItem("DOCUMENT_NUMBER"));
    }

    @Test
    void returnsBadRequestForMalformedMrz() {
        Td3Mrz mrz = Td3Mrz.passport();

        given().contentType(ContentType.JSON).body(request(mrz.line1(), "TOO<SHORT"))
        .when().post("/verify")
        .then().statusCode(400)
                .body("title", equalTo("Malformed MRZ"));
    }

    private static Map<String, String> request(String line1, String line2) {
        return Map.of("mrzLine1", line1, "mrzLine2", line2);
    }
}
