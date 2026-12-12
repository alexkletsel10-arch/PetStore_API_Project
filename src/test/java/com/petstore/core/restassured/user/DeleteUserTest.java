package com.petstore.core.restassured.user;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.UserDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

import static io.restassured.RestAssured.given;

public class DeleteUserTest extends TestBase {

    // Precondition: create the user that will be deleted
    // testArgs contains the parameters of the test method (from the DataProvider)
    @BeforeMethod
    public void createUserPrecondition(Method method, Object[] testArgs) {
        if (!"deleteUserSuccessTest".equals(method.getName())) {
            return;
        }

        UserDto newUser = UserDto.builder()
                .username((String) testArgs[0])
                .firstName((String) testArgs[1])
                .lastName((String) testArgs[2])
                .email((String) testArgs[3])
                .password((String) testArgs[4])
                .phone((String) testArgs[5])
                .userStatus((int) testArgs[6])
                .build();

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newUser)
                .when()
                .post(ApiEndpoints.USER)
                .then()
                .log().status()
                .assertThat()
                .statusCode(200);

        System.out.println("Created username: " + testArgs[0]);
    }

    @Test(dataProvider = "deleteUser", dataProviderClass = DataProviders.class)
    public void deleteUserSuccessTest(String username, String firstName, String lastName,
                                      String email, String password, String phone, int userStatus) {
        given()
                .accept(ContentType.JSON)
                .pathParam("username", username)
                .when()
                .delete(ApiEndpoints.USER_BY_USERNAME)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);
    }

    // Expected per Swagger: 404 User not found.
    // The actual API behavior has not been verified yet, so the test is disabled.
    // Enable it after checking the real response.
    @Test(dataProvider = "invalidDeleteUsernames", dataProviderClass = DataProviders.class, enabled = false)
    public void deleteUserWithInvalidUsernameNegativeTest(String invalidUsername) {
        given()
                .accept(ContentType.JSON)
                .pathParam("username", invalidUsername)
                .when()
                .delete(ApiEndpoints.USER_BY_USERNAME)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404);
    }
}
