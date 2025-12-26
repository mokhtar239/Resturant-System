package com.restaurant.domain.decorator;

import com.restaurant.domain.model.MenuItem;

public class ClassicStyle extends MenuItemDecorator {
    public ClassicStyle(MenuItem item) {
        super(item);
    }

    @Override
    public String getName() { return item.getName() + " (Classic)"; }

    @Override
    public double getPrice() { return item.getPrice() + 3.0; }
}
