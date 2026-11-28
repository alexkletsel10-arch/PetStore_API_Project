package com.petstore.core;

import com.petstore.dto.CategoryDto;
import com.petstore.dto.TagDto;

public class PetDataFactory {
    public static CategoryDto createCategory() {
        return CategoryDto.builder()
                .id(1)
                .name("Dogs")
                .build();
    }

    public static TagDto createTag() {
        return TagDto.builder()
                .id(2)
                .name("Friendly")
                .build();
    }
}
