package com.restaurant.domain.decorator;

import com.restaurant.domain.model.MenuItem;

public class GarlicSauce extends MenuItemDecorator {
    public GarlicSauce(MenuItem item) {
        super(item);
    }

    @Override
    public String getName() { return item.getName() + " (Add-on: Garlic Sauce)"; }

    @Override
    public double getPrice() { return item.getPrice() + 1.5; }
}
