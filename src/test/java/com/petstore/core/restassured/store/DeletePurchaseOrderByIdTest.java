package com.petstore.core.restassured.store;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.OrderDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class DeletePurchaseOrderByIdTest extends TestBase {
    private int orderId;

    @BeforeMethod
    public void createOrderPrecondition(Method method) {
        OrderDto newOrder = OrderDto.builder()
                .id(ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE))
                .petId(ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE))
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
                .body("status", equalTo(newOrder.getStatus()))
                .extract().jsonPath().getInt("id");

        System.out.println("Created order ID: " + orderId);
    }

    @Test
    public void deletePurchaseOrderByIdSuccessTest() {
        given()
                .accept(ContentType.JSON)
                .pathParam("orderId", orderId)
                .when()
                .delete(ApiEndpoints.STORE_ORDER_BY_ID)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);

        given()
                .accept(ContentType.JSON)
                .pathParam("orderId", orderId)
                .when()
                .get(ApiEndpoints.STORE_ORDER_BY_ID)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404);
    }

    @Test(dataProvider = "invalidOrderIds", dataProviderClass = DataProviders.class)
    public void deletePurchaseOrderByInvalidIdNegativeTest(String invalidOrderId) {
        given()
                .accept(ContentType.JSON)
                .pathParam("orderId", invalidOrderId)
                .when()
                .delete(ApiEndpoints.STORE_ORDER_BY_ID)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404);
    }
}
