package com.restaurant.domain.decorator;

import com.restaurant.domain.model.MenuItem;

public class ExtraCheese extends MenuItemDecorator {
    public ExtraCheese(MenuItem item) {
        super(item);
    }

    @Override
    public String getName() { return item.getName() + " (Add-on: Extra Cheese)"; }

    @Override
    public double getPrice() { return item.getPrice() + 1.5; }
}
