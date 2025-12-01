package com.furniture.shop.product.dto.response;

import com.furniture.shop.product.entity.Inventory;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class InventoryResponse {
    private String optionName;
    private int optQuantity;

    public InventoryResponse(Inventory inventory) {
        this.optionName = inventory.getOptionName();
        this.optQuantity = inventory.getOptQuantity();
    }
}
