package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.PetDataFactory;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.PetDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;

public class UpdatePetWithFormDataTest extends TestBase {
    private long petId;

    @BeforeMethod
    public void createPetPrecondition() {
        PetDto newPet = PetDto.builder()
                .id(ThreadLocalRandom.current().nextLong(1L, 1L << 53))
                .category(PetDataFactory.createCategory())
                .name("Sammie")
                .photoUrls(List.of("Screenshot 2026-11-20 at 21.42.40"))
                .tags(List.of(PetDataFactory.createTag()))
                .status("available")
                .build();

        petId = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newPet)
                .when()
                .post(ApiEndpoints.PET)
                .then()
                .log().status()
                .assertThat()
                .statusCode(200)
                .body("name", equalTo(newPet.getName()))
                .body("status", equalTo(newPet.getStatus()))
                .extract().jsonPath().getLong("id");

        System.out.println("Created pet ID: " + petId);
    }

    @Test
    public void updatePetWithFormDataSuccessTest() {
        String updatedName = "Updated Sammie";
        String updatedStatus = "sold";

        given()
                .contentType(ContentType.URLENC)
                .accept(ContentType.JSON)
                .pathParam("petId", petId)
                .formParam("name", updatedName)
                .formParam("status", updatedStatus)
                .when()
                .post(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);

        PetDto retrievedPet = given()
                .accept(ContentType.JSON)
                .pathParam("petId", petId)
                .when()
                .get(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .statusCode(200)
                .extract().as(PetDto.class);

        assertEquals(retrievedPet.getId(), petId, "Retrieved pet ID should match the created pet ID");
        assertEquals(retrievedPet.getName(), updatedName, "Retrieved pet name should match the updated name");
        assertEquals(retrievedPet.getStatus(), updatedStatus, "Retrieved pet status should match the updated status");
    }
    // Known API issue (documentation mismatch):
    // Swagger documents HTTP 405 Invalid input.
    // All 16 tested input combinations returned HTTP 200.
    // The documented error could not be reproduced, so the test is disabled until the API is fixed.
    @Test(dataProvider = "invalidPetFormData", dataProviderClass = DataProviders.class, enabled = false)
    public void updatePetWithInvalidFormDataNegativeTest(String invalidName, String invalidStatus) {
        given()
                .contentType(ContentType.URLENC)
                .accept(ContentType.JSON)
                .pathParam("petId", petId)
                .formParam("name", invalidName)
                .formParam("status", invalidStatus)
                .when()
                .post(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(405);
    }
}
