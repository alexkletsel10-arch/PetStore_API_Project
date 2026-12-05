package com.petstore.core.restassured.store;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.PetDataFactory;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.OrderDto;
import com.petstore.dto.PetDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;

public class PlaceOrderTest extends TestBase {
    private long petId;

    @BeforeMethod
    public void createPetPrecondition(Method method) {
        if (!"placeOrderSuccessTest".equals(method.getName())) {
            return;
        }

        PetDto newPet = PetDto.builder()
                .id(ThreadLocalRandom.current().nextLong(1L, (long) Integer.MAX_VALUE + 1))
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
    public void placeOrderSuccessTest() {
        long orderId = ThreadLocalRandom.current().nextLong(1L, (long) Integer.MAX_VALUE + 1);
        Instant shipDate = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MILLIS);

        OrderDto newOrder = OrderDto.builder()
                .id(Math.toIntExact(orderId))
                .petId(Math.toIntExact(petId))
                .quantity(1)
                .shipDate(shipDate.toString())
                .status("placed")
                .complete(true)
                .build();

        OrderDto createdOrder = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newOrder)
                .log().body()
                .when()
                .post(ApiEndpoints.STORE_ORDER)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .as(OrderDto.class);

        assertEquals(createdOrder.getId(), newOrder.getId(), "Order ID should match");
        assertEquals(createdOrder.getPetId(), newOrder.getPetId(), "Pet ID should match");
        assertEquals(createdOrder.getQuantity(), newOrder.getQuantity(), "Quantity should match");
        assertEquals(createdOrder.getStatus(), newOrder.getStatus(), "Order status should match");
        assertEquals(createdOrder.isComplete(), newOrder.isComplete(), "Complete field should match");

        System.out.println("Created order ID: " + createdOrder.getId());
    }

    @Test(dataProvider = "invalidOrderData", dataProviderClass = DataProviders.class)
    public void placeOrderWithMalformedJsonNegativeTest(String invalidOrder) {
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidOrder)
                .log().body()
                .when()
                .post(ApiEndpoints.STORE_ORDER)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(400);
    }
}
