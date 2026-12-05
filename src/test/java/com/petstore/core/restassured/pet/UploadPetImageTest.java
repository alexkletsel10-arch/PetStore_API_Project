package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.PetDataFactory;
import com.petstore.core.TestBase;
import com.petstore.dto.PetDto;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static com.petstore.constants.ApiEndpoints.PET_BY_ID_URL;
import static io.restassured.RestAssured.given;
import static io.restassured.config.LogConfig.logConfig;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.testng.Assert.assertTrue;

public class UploadPetImageTest extends TestBase {
    private Long petIdToDelete;

    @Test
    public void uploadPetImageSuccessTest() {
        File image = new File("src/test/resources/images/pet-upload.png");
        assertTrue(image.isFile(), "Upload image is missing: " + image);
        assertTrue(image.length() > 0, "Upload image is empty: " + image);
        String additionalMetadata = "Pet image upload test";

        PetDto pet = PetDto.builder()
                .id(ThreadLocalRandom.current().nextLong(1L, 1L << 53))
                .category(PetDataFactory.createCategory())
                .name("Image upload test dog")
                .photoUrls(List.of("https://example.com/pet-upload.png"))
                .tags(List.of(PetDataFactory.createTag()))
                .status("available")
                .build();

        // Keep the generated ID available for cleanup if creation validation fails.
        petIdToDelete = pet.getId();
        long createdPetId = petRequest()
                .contentType(ContentType.JSON)
                .body(pet)
                .when()
                .post(ApiEndpoints.PET)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(pet.getId()))
                .body("name", equalTo(pet.getName()))
                .body("status", equalTo(pet.getStatus()))
                .extract().jsonPath().getLong("id");

        // When the image and metadata are uploaded, then the API confirms both
        petRequest()
                .contentType("multipart/form-data")
                .pathParam("petId", createdPetId)
                .multiPart("additionalMetadata", additionalMetadata)
                .multiPart("file", image, "image/png")
                .when()
                .post(ApiEndpoints.UPLOAD_PET_IMAGE)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesPattern("(?s).*\\S.*"))
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", containsString(image.getName()))
                .body("message", containsString(additionalMetadata));
    }

    @AfterMethod(enabled = false)
    public void deleteCreatedPet() {
        if (petIdToDelete == null) {
            return;
        }

        petRequest()
                .pathParam("petId", petIdToDelete)
                .when()
                .delete(PET_BY_ID_URL)
                .then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
        petIdToDelete = null;
    }

    private RequestSpecification petRequest() {
        return given()
                .accept(ContentType.JSON)
                .config(RestAssuredConfig.config()
                        .logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()));
    }
}
