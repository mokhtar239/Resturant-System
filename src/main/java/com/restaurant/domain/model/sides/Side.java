package com.restaurant.domain.model.sides;

import com.restaurant.domain.model.MenuItem;

public abstract class Side implements MenuItem {
    protected String name;
    protected double price;
    protected String category;

    public Side(String name, double price) {
        this.name = name;
        this.price = price;
        this.category = "Sides";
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
