package com.petstore.core.restassured.store;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.OrderDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;

public class FindPurchaseOrderByIdTest extends TestBase {
    private OrderDto newOrder;
    private int orderId;

    @BeforeMethod
    public void createOrderPrecondition(Method method) {
        int randomId = ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
        int randomPetId = ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
        newOrder = OrderDto.builder()
                .id(randomId)
                .petId(randomPetId)
                .quantity(1)
                .status("placed")
                .complete(true)
                .build();

        orderId = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newOrder)
                .when()
                .post(ApiEndpoints.STORE_ORDER)
                .then()
                .log().status()
                .assertThat()
                .statusCode(200)
                .body("id", equalTo(newOrder.getId()))
                .extract().jsonPath().getInt("id");

        System.out.println("Created order ID: " + orderId);
    }

    @Test
    public void findPurchaseOrderByIdSuccessTest() {
        OrderDto retrievedOrder = given()
                .accept(ContentType.JSON)
                .pathParam("orderId", orderId)
                .when()
                .get(ApiEndpoints.STORE_ORDER_BY_ID)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(OrderDto.class);

        assertEquals(retrievedOrder.getId(), orderId, "Order ID should match");
        assertEquals(retrievedOrder.getPetId(), newOrder.getPetId(), "Pet ID should match");
        assertEquals(retrievedOrder.getQuantity(), newOrder.getQuantity(), "Quantity should match");
        assertEquals(retrievedOrder.getStatus(), newOrder.getStatus(), "Order status should match");
        assertEquals(retrievedOrder.isComplete(), newOrder.isComplete(), "Complete field should match");
    }

    // Mismatch with swagger documentation: API returns 404 "Order not found" instead of 400
    @Test(dataProvider = "invalidOrderIds", dataProviderClass = DataProviders.class)
    public void findPurchaseOrderByInvalidIdNegativeTest(String invalidOrderId) {
        given()
                .accept(ContentType.JSON)
                .pathParam("orderId", invalidOrderId)
                .when()
                .get(ApiEndpoints.STORE_ORDER_BY_ID)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404);
    }
}
