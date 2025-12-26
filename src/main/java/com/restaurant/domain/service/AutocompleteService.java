package com.restaurant.domain.service;

import com.restaurant.domain.catalog.MenuCatalog;
import com.restaurant.domain.datastructure.Trie;
import com.restaurant.domain.datastructure.Trie.AutocompleteResult;
import com.restaurant.domain.model.MenuItem;

import java.util.List;

public class AutocompleteService {
    
    private Trie menuTrie;
    private static AutocompleteService instance;
    
    private AutocompleteService() {
        menuTrie = new Trie();
        loadMenuItems();
    }
    
    public static AutocompleteService getInstance() {
        if (instance == null) {
            instance = new AutocompleteService();
        }
        return instance;
    }
    
    private void loadMenuItems() {
        MenuCatalog catalog = MenuCatalog.getInstance();
        
        for (MenuItem item : catalog.getAllItems()) {
            menuTrie.insert(item.getName(), item.getPrice());
        }
    }
    
    public List<AutocompleteResult> getSuggestions(String prefix) {
        return menuTrie.autocomplete(prefix);
    }
    
    public List<AutocompleteResult> getSuggestions(String prefix, int maxResults) {
        return menuTrie.autocomplete(prefix, maxResults);
    }
    
    public boolean itemExists(String itemName) {
        return menuTrie.search(itemName);
    }
    
    public boolean hasItemsStartingWith(String prefix) {
        return menuTrie.startsWith(prefix);
    }
    
    public void addItem(String name, double price) {
        menuTrie.insert(name, price);
    }
    
    public void removeItem(String name) {
        menuTrie.delete(name);
    }
    
    public void reload() {
        menuTrie = new Trie();
        loadMenuItems();
    }
    
    public int getItemCount() {
        return menuTrie.getWordCount();
    }
}
