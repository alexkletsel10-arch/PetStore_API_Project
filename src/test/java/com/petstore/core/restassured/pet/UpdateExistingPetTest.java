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

public class UpdateExistingPetTest extends TestBase {
    @Test
    public void updatePetPositiveTest200(){
        PetDto updatePet = PetDto.builder()
                    .id(87569)
                    .category(PetDataFactory.createCategory())
                    .name("Sammie")
                    .photoUrls(List.of("Screenshot 2026-11-20 at 21.42.40"))
                    .tags(List.of(PetDataFactory.createTag()))
                    .status("pending")
                    .build();
            given()
                    .contentType(ContentType.JSON)
                    .body(updatePet)
                    .when()
                    .put(ApiEndpoints.PET)
                    .then()
                    .assertThat()
                    .statusCode(200)
                    .body("id", equalTo(87569))
                    .body("status", equalTo("pending"))
                    .body("name", equalTo("Sammie"));
        }
    @Test
    public void updatePetWithInvalidId400() {
        String invalidJson = """
            {
              "id": ,
              "name": "Sammie",
              "photoUrls": [],
              "status": "pending"
            }
            """;

        given()
                .contentType(ContentType.JSON)
                .body(invalidJson)
                .when()
                .put(ApiEndpoints.PET)
                .then()
                .log().ifValidationFails()
                .assertThat()
                .statusCode(400);
    }
    }


