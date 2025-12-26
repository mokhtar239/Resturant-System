package com.restaurant.domain.catalog;

import com.restaurant.domain.model.MenuItem;
import com.restaurant.domain.model.food.*;
import com.restaurant.domain.model.drinks.*;
import com.restaurant.domain.model.sides.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuCatalog {
    
    private Map<String, MenuItem> itemsByName;
    private Map<String, List<MenuItem>> itemsByCategory;
    private static MenuCatalog instance;
    
    private MenuCatalog() {
        itemsByName = new HashMap<>();
        itemsByCategory = new HashMap<>();
        initializeDefaultMenu();
    }
    
    public static MenuCatalog getInstance() {
        if (instance == null) {
            instance = new MenuCatalog();
        }
        return instance;
    }
    
    private void initializeDefaultMenu() {
        // Burgers
        addItem(new ClassicBurger(), "Burgers");
        addItem(new CheeseBurger(), "Burgers");
        addItem(new BaconBurger(), "Burgers");
        addItem(new VeggieBurger(), "Burgers");
        addItem(new DoubleBurger(), "Burgers");
        
        // Pizzas
        addItem(new PepperoniPizza(), "Pizzas");
        addItem(new MargheritaPizza(), "Pizzas");
        addItem(new BBQChickenPizza(), "Pizzas");
        addItem(new VegetarianPizza(), "Pizzas");
        addItem(new SupremePizza(), "Pizzas");
        
        // Drinks
        addItem(new Cola(), "Drinks");
        addItem(new Lemonade(), "Drinks");
        addItem(new Coffee(), "Drinks");
        addItem(new OrangeJuice(), "Drinks");
        addItem(new Milkshake(), "Drinks");
        
        // Sides
        addItem(new FrenchFries(), "Sides");
        addItem(new OnionRings(), "Sides");
        addItem(new Coleslaw(), "Sides");
        addItem(new GarlicBread(), "Sides");
        addItem(new Salad(), "Sides");
    }
    
    public void addItem(MenuItem item, String category) {
        String key = item.getName().toLowerCase();
        itemsByName.put(key, item);
        itemsByCategory.computeIfAbsent(category, k -> new ArrayList<>()).add(item);
    }
    
    public MenuItem getItemByName(String name) {
        if (name == null) return null;
        return itemsByName.get(name.toLowerCase());
    }
    
    public boolean hasItem(String name) {
        if (name == null) return false;
        return itemsByName.containsKey(name.toLowerCase());
    }
    
    public List<MenuItem> searchByPrefix(String prefix) {
        List<MenuItem> results = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) {
            return results;
        }
        
        String lowerPrefix = prefix.toLowerCase();
        for (Map.Entry<String, MenuItem> entry : itemsByName.entrySet()) {
            if (entry.getKey().startsWith(lowerPrefix)) {
                results.add(entry.getValue());
            }
        }
        return results;
    }
    
    public List<MenuItem> searchByKeyword(String keyword) {
        List<MenuItem> results = new ArrayList<>();
        if (keyword == null || keyword.isEmpty()) {
            return results;
        }
        
        String lowerKeyword = keyword.toLowerCase();
        for (Map.Entry<String, MenuItem> entry : itemsByName.entrySet()) {
            if (entry.getKey().contains(lowerKeyword)) {
                results.add(entry.getValue());
            }
        }
        return results;
    }
    
    public List<MenuItem> getItemsByCategory(String category) {
        return itemsByCategory.getOrDefault(category, new ArrayList<>());
    }
    
    public List<String> getCategories() {
        return new ArrayList<>(itemsByCategory.keySet());
    }
    
    public List<MenuItem> getAllItems() {
        return new ArrayList<>(itemsByName.values());
    }
    
    public int getItemCount() {
        return itemsByName.size();
    }
    
    public boolean removeItem(String name) {
        if (name == null) return false;
        
        String key = name.toLowerCase();
        MenuItem removed = itemsByName.remove(key);
        
        if (removed != null) {
            for (List<MenuItem> categoryItems : itemsByCategory.values()) {
                categoryItems.removeIf(item -> item.getName().equalsIgnoreCase(name));
            }
            return true;
        }
        return false;
    }
    
    public List<MenuItem> getItemsByPriceRange(double minPrice, double maxPrice) {
        List<MenuItem> results = new ArrayList<>();
        for (MenuItem item : itemsByName.values()) {
            if (item.getPrice() >= minPrice && item.getPrice() <= maxPrice) {
                results.add(item);
            }
        }
        return results;
    }
}
