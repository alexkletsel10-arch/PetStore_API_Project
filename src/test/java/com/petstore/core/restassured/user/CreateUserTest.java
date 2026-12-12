package com.petstore.core.restassured.user;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.UserDto;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CreateUserTest extends TestBase {
    @Test(dataProvider = "validUser", dataProviderClass = DataProviders.class)
    public void createUserSuccessTest(UserDto newUser) {
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newUser)
                .log().body()
                .when()
                .post(ApiEndpoints.USER)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);
    }
}
