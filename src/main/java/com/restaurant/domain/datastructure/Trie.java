package com.restaurant.domain.datastructure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Trie {
    
    private TrieNode root;
    
    private static class TrieNode {
        Map<Character, TrieNode> children;
        boolean isEndOfWord;
        String fullWord;
        double price;
        
        public TrieNode() {
            children = new HashMap<>();
            isEndOfWord = false;
            fullWord = null;
            price = 0;
        }
    }
    
    public Trie() {
        root = new TrieNode();
    }
    
    public void insert(String word, double price) {
        if (word == null || word.isEmpty()) return;
        
        TrieNode current = root;
        String lowerWord = word.toLowerCase();
        
        for (char c : lowerWord.toCharArray()) {
            current.children.putIfAbsent(c, new TrieNode());
            current = current.children.get(c);
        }
        
        current.isEndOfWord = true;
        current.fullWord = word;
        current.price = price;
    }
    
    public void insert(String word) {
        insert(word, 0);
    }
    
    public boolean search(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }
    
    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }
    
    public List<AutocompleteResult> autocomplete(String prefix) {
        List<AutocompleteResult> results = new ArrayList<>();
        
        if (prefix == null || prefix.isEmpty()) {
            collectAllWords(root, results);
            return results;
        }
        
        TrieNode prefixNode = findNode(prefix);
        
        if (prefixNode == null) {
            return results;
        }
        
        collectAllWords(prefixNode, results);
        
        return results;
    }
    
    public List<AutocompleteResult> autocomplete(String prefix, int maxResults) {
        List<AutocompleteResult> allResults = autocomplete(prefix);
        if (allResults.size() <= maxResults) {
            return allResults;
        }
        return allResults.subList(0, maxResults);
    }
    
    private TrieNode findNode(String prefix) {
        if (prefix == null) return null;
        
        TrieNode current = root;
        String lowerPrefix = prefix.toLowerCase();
        
        for (char c : lowerPrefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return null;
            }
            current = current.children.get(c);
        }
        
        return current;
    }
    
    private void collectAllWords(TrieNode node, List<AutocompleteResult> results) {
        if (node == null) return;
        
        if (node.isEndOfWord) {
            results.add(new AutocompleteResult(node.fullWord, node.price));
        }
        
        for (TrieNode child : node.children.values()) {
            collectAllWords(child, results);
        }
    }
    
    public boolean delete(String word) {
        return delete(root, word.toLowerCase(), 0);
    }
    
    private boolean delete(TrieNode current, String word, int index) {
        if (index == word.length()) {
            if (!current.isEndOfWord) {
                return false;
            }
            current.isEndOfWord = false;
            current.fullWord = null;
            current.price = 0;
            return current.children.isEmpty();
        }
        
        char c = word.charAt(index);
        TrieNode child = current.children.get(c);
        
        if (child == null) {
            return false;
        }
        
        boolean shouldDeleteChild = delete(child, word, index + 1);
        
        if (shouldDeleteChild) {
            current.children.remove(c);
            return current.children.isEmpty() && !current.isEndOfWord;
        }
        
        return false;
    }
    
    public int getWordCount() {
        return countWords(root);
    }
    
    private int countWords(TrieNode node) {
        if (node == null) return 0;
        
        int count = node.isEndOfWord ? 1 : 0;
        
        for (TrieNode child : node.children.values()) {
            count += countWords(child);
        }
        
        return count;
    }
    
    public static class AutocompleteResult {
        private String word;
        private double price;
        
        public AutocompleteResult(String word, double price) {
            this.word = word;
            this.price = price;
        }
        
        public String getWord() {
            return word;
        }
        
        public double getPrice() {
            return price;
        }
        
        @Override
        public String toString() {
            if (price > 0) {
                return String.format("%s - $%.2f", word, price);
            }
            return word;
        }
    }
}
