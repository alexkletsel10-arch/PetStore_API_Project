package com.petstore.core.restassured.store;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

public class GetPetInventoriesByStatusTest extends TestBase {
    @Test
    public void getPetInventoriesByStatusSuccessTest() {
        Map<String, Integer> inventory = given()
                .accept(ContentType.JSON)
                .when()
                .get(ApiEndpoints.STORE_INVENTORY)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().jsonPath().getMap("", String.class, Integer.class);

        assertNotNull(inventory, "Inventory");
        assertFalse(inventory.isEmpty(), "Inventory should not be empty");

        System.out.println("Inventory: " + inventory);
    }
}
