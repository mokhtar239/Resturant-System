package com.restaurant.domain.model;

import com.restaurant.domain.decorator.MenuItemDecorator;

import java.util.ArrayList;
import java.util.List;

public class OrderedItem {
    private MenuItem item;
    private List<MenuItemDecorator> addOns = new ArrayList<>();
    private int quantity;

    public OrderedItem(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }
    
    public OrderedItem(MenuItem item) {
        this(item, 1);
    }

    public void addAddOn(MenuItemDecorator addOn) {
        addOns.add(addOn);
    }

    public double calculateTotal() {
        double itemPrice = item.getPrice();
        double addOnPrice = 0;
        
        for (MenuItemDecorator addOn : addOns) {
            addOnPrice += addOn.getPrice() - item.getPrice(); 
        }
        
        return (itemPrice + addOnPrice) * quantity;
    }

    public String getDescription() {
        StringBuilder desc = new StringBuilder(item.getName());
        if (!addOns.isEmpty()) {
            desc.append(" with ");
            for (int i = 0; i < addOns.size(); i++) {
                desc.append(addOns.get(i).getName());
                if (i < addOns.size() - 1)
                    desc.append(", ");
            }
        }
        return desc.toString();
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }
}
