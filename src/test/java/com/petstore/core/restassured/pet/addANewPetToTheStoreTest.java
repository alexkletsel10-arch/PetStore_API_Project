package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.PetDataFactory;
import com.petstore.core.TestBase;
import com.petstore.dto.PetDto;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class addANewPetToTheStoreTest extends TestBase {
    @Test
    public void addNewPetPositiveTest() {
        PetDto newPet = PetDto.builder()
                .id(87569l)
                .category(PetDataFactory.createCategory())
                .name("Nuckles")
                .photoUrls(List.of("Screenshot 2026-11-20 at 21.42.40"))
                .tags(List.of(PetDataFactory.createTag()))
                .status("available")
                .build();
        given()
                .body(newPet)
                .contentType(ContentType.JSON)
                .when()
                .post(ApiEndpoints.PET)
                .then()
                .assertThat()
                .statusCode(200)
                .assertThat()
                .body("status", equalTo("available"));

    }
    @Test
    public void addNewPetNegativeTest() {
        String invalidPet = """
            {
              "id": "12356",
              "name":,
              "photoUrls": [],
              "status": "available"
            }
            """;

        given()
                .contentType(ContentType.JSON)
                .body(invalidPet)
                .when()
                .post(ApiEndpoints.PET)
                .then()
                .log().ifValidationFails()
                .statusCode(400);
    }
}
