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
import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;

public class GetUserByUsernameTest extends TestBase {

    // testArgs contains the parameters of the test method (the user from the DataProvider)
    @BeforeMethod
    public void createUserPrecondition(Method method, Object[] testArgs) {
        if (!"getUserByUsernameSuccessTest".equals(method.getName())) {
            return;
        }

        UserDto newUser = (UserDto) testArgs[0];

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

        System.out.println("Created username: " + newUser.getUsername());
    }

    @Test(dataProvider = "validUser", dataProviderClass = DataProviders.class)
    public void getUserByUsernameSuccessTest(UserDto newUser) {
        UserDto retrievedUser = given()
                .accept(ContentType.JSON)
                .pathParam("username", newUser.getUsername())
                .when()
                .get(ApiEndpoints.USER_BY_USERNAME)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract().as(UserDto.class);

        assertEquals(retrievedUser.getId(), newUser.getId(), "User ID should match");
        assertEquals(retrievedUser.getUsername(), newUser.getUsername(), "Username should match");
        assertEquals(retrievedUser.getFirstName(), newUser.getFirstName(), "First name should match");
        assertEquals(retrievedUser.getLastName(), newUser.getLastName(), "Last name should match");
        assertEquals(retrievedUser.getEmail(), newUser.getEmail(), "Email should match");
    }

    @Test(dataProvider = "nonExistingUsernames", dataProviderClass = DataProviders.class)
    public void getUserByNonExistingUsernameNegativeTest(String nonExistingUsername) {
        given()
                .accept(ContentType.JSON)
                .pathParam("username", nonExistingUsername)
                .when()
                .get(ApiEndpoints.USER_BY_USERNAME)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(404)
                .body("message", equalTo("User not found"));
    }
}
