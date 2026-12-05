package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.PetDataFactory;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.PetDto;
import com.petstore.dto.TagDto;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class GetPetByIdTest extends TestBase {
    @Test
    public void getPetByIdSuccessTest() {
        TagDto tag = PetDataFactory.createTag();
        PetDto newPet = PetDto.builder()
                .id(ThreadLocalRandom.current().nextLong(1L, 1L << 53))
                .category(PetDataFactory.createCategory())
                .name("Nuckles")
                .photoUrls(List.of("Screenshot 2026-11-20 at 21.42.40"))
                .tags(List.of(tag))
                .status("available")
                .build();

        long petId = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newPet)
                .when()
                .post(ApiEndpoints.PET)
                .then()
                .statusCode(200)
                .body("id", equalTo(newPet.getId()))
                .body("status", equalTo(newPet.getStatus()))
                .extract().jsonPath().getLong("id");

        System.out.println("Requested pet ID: " + petId);
        PetDto retrievedPet = given()
                .accept(ContentType.JSON)
                .pathParam("petId", petId)
                .when()
                .get(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().body()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(PetDto.class);

        assertEquals(retrievedPet.getId(), petId, "Pet ID");
        assertEquals(retrievedPet.getName(), newPet.getName(), "Pet name");
        assertEquals(retrievedPet.getStatus(), newPet.getStatus(), "Pet status");
        assertEquals(retrievedPet.getPhotoUrls(), newPet.getPhotoUrls(), "Photo URLs");

        assertNotNull(retrievedPet.getCategory(), "Pet category");
        assertEquals(retrievedPet.getCategory().getId(), newPet.getCategory().getId(), "Category ID");
        assertEquals(retrievedPet.getCategory().getName(), newPet.getCategory().getName(), "Category name");

        assertNotNull(retrievedPet.getTags(), "Pet tags");
        assertEquals(retrievedPet.getTags().size(), newPet.getTags().size(), "Tag count");
        TagDto retrievedTag = retrievedPet.getTags().get(0);
        assertEquals(retrievedTag.getId(), tag.getId(), "Tag ID");
        assertEquals(retrievedTag.getName(), tag.getName(), "Tag name");
    }

    @Test(dataProvider = "invalidPetIds", dataProviderClass = DataProviders.class)
    public void getPetByInvalidIdNegativeTest(String invalidPetId) {
        given()
                .accept(ContentType.JSON)
                .urlEncodingEnabled(true)
                .pathParam("petId", invalidPetId)
                .when()
                .get(ApiEndpoints.PET_BY_ID_URL)
                .then()
                .log().status()
                .log().body()
                .statusCode(404);
    }
}
