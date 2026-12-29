package com.example.security.controller;

import com.example.security.model.Item;
import com.example.security.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/items")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class ItemController {

    @Autowired
    private ItemRepository itemRepository;

    @GetMapping
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    @GetMapping("/search")
    public List<Item> searchItems(@RequestParam("name") String name) {
        return itemRepository.findByTitleContainingIgnoreCase(name);
    }
}
