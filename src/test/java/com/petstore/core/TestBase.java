package com.petstore.core;

import com.petstore.constants.ApiEndpoints;
import io.restassured.RestAssured;
import org.testng.annotations.BeforeMethod;

public class TestBase {
    @BeforeMethod
    public void init(){
        RestAssured.baseURI = ApiEndpoints.BASE_URL;
        RestAssured.basePath = ApiEndpoints.BASE_PATH;
    }
}

