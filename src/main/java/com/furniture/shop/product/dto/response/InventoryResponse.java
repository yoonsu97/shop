package com.furniture.shop.product.dto.response;

import com.furniture.shop.product.entity.Inventory;
import lombok.*;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private String optionName;
    private int optQuantity;

//    public InventoryResponse(Inventory inventory) {
//        this.id = inventory.getId();
//        this.optionName = inventory.getOptionName();
//        this.optQuantity = inventory.getOptQuantity();
//    }
}
