package com.restaurant.domain.decorator;

import com.restaurant.domain.model.MenuItem;

public class ItalianStyle extends MenuItemDecorator {
    public ItalianStyle(MenuItem item) {
        super(item);
    }

    @Override
    public String getName() { return item.getName() + " (Italian)"; }

    @Override
    public double getPrice() { return item.getPrice() + 2.0; }
}
