package com.restaurant.domain.model.drinks;

import com.restaurant.domain.model.MenuItem;

public abstract class Drink implements MenuItem {
    protected String name;
    protected double price;
    protected String category;

    public Drink(String name, double price, String category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
