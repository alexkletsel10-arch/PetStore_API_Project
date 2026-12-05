package com.petstore.core.restassured.pet;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.dto.PetDto;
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
//     Mismatch with swagger documentation
//    @Test(dataProvider = "invalidPetStatuses", dataProviderClass = DataProviders.class)
//    public void findPetsByInvalidStatusNegativeTest(String invalidStatus) {
//        given()
//                .accept(ContentType.JSON)
//                .queryParam("status", invalidStatus)
//                .when()
//                .get(ApiEndpoints.FIND_PETS_BY_STATUS)
//                .then()
//                .log().status()
//                .log().body()
//                .statusCode(404);
//    }
}
