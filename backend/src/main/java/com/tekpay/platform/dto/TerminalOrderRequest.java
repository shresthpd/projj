package com.tekpay.platform.dto;

import java.util.List;

public class TerminalOrderRequest {

    private List<TerminalOrderItemRequest> items;

    public List<TerminalOrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<TerminalOrderItemRequest> items) {
        this.items = items;
    }
}
