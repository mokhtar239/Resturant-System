package com.restaurant.domain.model.food;

import com.restaurant.domain.model.MenuItem;

public abstract class Food implements MenuItem {
    protected String name;
    protected double price;
    protected String category;

    public Food(String name, double price, String category) {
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
