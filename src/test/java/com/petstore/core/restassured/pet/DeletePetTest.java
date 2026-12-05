package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.PetDataFactory;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.PetDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class DeletePetTest extends TestBase {
    private long petId;

    @BeforeMethod
    public void createPetPrecondition(Method method) {
        if (!"deletePetByIdSuccessTest".equals(method.getName())) {
            return;
        }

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
    public void deletePetByIdSuccessTest() {
        given()
                .accept(ContentType.JSON)
                .pathParam("petId", petId)
                .when()
                .delete(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);

        given()
                .accept(ContentType.JSON)
                .pathParam("petId", petId)
                .when()
                .get(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404);
    }

    @Test(dataProvider = "invalidPetIds", dataProviderClass = DataProviders.class)
    public void deletePetByInvalidIdNegativeTest(String invalidPetId) {
        // Swagger documents HTTP 400 for an invalid ID.
        // The live API returns HTTP 404 with a NumberFormatException message.
        given()
                .accept(ContentType.JSON)
                .urlEncodingEnabled(true)
                .pathParam("petId", invalidPetId)
                .log().uri()
                .when()
                .delete(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404);
    }
}
