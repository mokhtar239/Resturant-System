package com.restaurant.domain.decorator;

import com.restaurant.domain.model.MenuItem;

public abstract class MenuItemDecorator implements MenuItem {
    protected MenuItem item;

    public MenuItemDecorator(MenuItem item) {
        this.item = item;
    }

    @Override
    public String getName() { return item.getName(); }

    @Override
    public double getPrice() { return item.getPrice(); }
}
