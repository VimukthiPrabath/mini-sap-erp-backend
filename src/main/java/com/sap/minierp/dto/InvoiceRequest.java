package com.sap.minierp.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class InvoiceRequest {
    private Long customerId;
    private List<InvoiceItemRequest> items;
}