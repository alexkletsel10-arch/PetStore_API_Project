package com.petstore.constants;

public final class ApiEndpoints {
    public static final String BASE_URL = "https://petstore.swagger.io";
    public static final String BASE_PATH = "/v2";

    // Pet
    public static final String PET = "/pet";
    public static final String PET_BY_ID_URL = PET + "/{petId}";
    public static final String UPLOAD_PET_IMAGE = PET_BY_ID_URL + "/uploadImage";
    public static final String FIND_PETS_BY_STATUS = PET + "/findByStatus";
    public static final String FIND_PETS_BY_TAGS = PET + "/findByTags";

    // Store
    public static final String STORE_INVENTORY = "/store/inventory";
    public static final String STORE_ORDER = "/store/order";
    public static final String STORE_ORDER_BY_ID = STORE_ORDER + "/{orderId}";

    // User
    public static final String USER = "/user";
    public static final String USER_BY_USERNAME = USER + "/{username}";
    public static final String USER_LOGIN = USER + "/login";
    public static final String USER_LOGOUT = USER + "/logout";
    public static final String CREATE_USERS_WITH_ARRAY = USER + "/createWithArray";
    public static final String CREATE_USERS_WITH_LIST = USER + "/createWithList";

    private ApiEndpoints() {
    }
}
