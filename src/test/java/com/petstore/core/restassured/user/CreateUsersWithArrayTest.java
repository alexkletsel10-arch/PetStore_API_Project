package com.petstore.core.restassured.user;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.UserDto;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CreateUsersWithArrayTest extends TestBase {
    @Test(dataProvider = "validUsers", dataProviderClass = DataProviders.class)
    public void createUsersWithArraySuccessTest(UserDto[] users) {
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(users)
                .log().body()
                .when()
                .post(ApiEndpoints.CREATE_USERS_WITH_ARRAY)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);
    }
}
