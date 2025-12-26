package com.restaurant.domain.decorator;

import com.restaurant.domain.model.MenuItem;

public class EasternStyle extends MenuItemDecorator {
    public EasternStyle(MenuItem item) {
        super(item);
    }

    @Override
    public String getName() { return item.getName() + " (Eastern)"; }

    @Override
    public double getPrice() { return item.getPrice() + 5.5; }
}
