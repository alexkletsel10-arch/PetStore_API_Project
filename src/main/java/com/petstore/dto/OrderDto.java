package com.petstore.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder

public class OrderDto {
    int id;
    int petId;
    int quantity;
    String shipDate;
    String status;
    boolean complete;
}
