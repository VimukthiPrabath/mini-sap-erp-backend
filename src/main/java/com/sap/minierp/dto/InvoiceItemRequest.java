package com.sap.minierp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceItemRequest {
    private Long materialId;
    private Integer quantity;
}