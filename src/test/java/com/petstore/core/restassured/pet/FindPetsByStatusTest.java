package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.PetDto;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

public class FindPetsByStatusTest extends TestBase {
    @Test
    public void findAvailablePetsTest() {
        String status = "available";

        PetDto[] pets = given()
                .queryParam("status", status)
                .when()
                .get(ApiEndpoints.FIND_PETS_BY_STATUS)
                .then()
                .log().ifValidationFails()
                .assertThat().statusCode(200)
                .extract().body().as(PetDto[].class);
    }
    // Known API issue (documentation mismatch):
    // According to Swagger, GET /pet/findByStatus with an invalid status should return an error.
    // Actual API behavior: the documented error could not be reproduced.
    // The test is disabled until the API is fixed.
    @Test(dataProvider = "invalidPetStatuses", dataProviderClass = DataProviders.class, enabled = false)
    public void findPetsByInvalidStatusNegativeTest(String invalidStatus) {
        given()
                .accept(ContentType.JSON)
                .queryParam("status", invalidStatus)
                .when()
                .get(ApiEndpoints.FIND_PETS_BY_STATUS)
                .then()
                .log().status()
                .log().body()
                .statusCode(404);
    }
}
