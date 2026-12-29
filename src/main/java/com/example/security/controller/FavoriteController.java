package com.example.security.controller;

import com.example.security.model.Favorite;
import com.example.security.model.Item;
import com.example.security.repository.FavoriteRepository;
import com.example.security.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/favorites")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class FavoriteController {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private ItemRepository itemRepository;

    @GetMapping
    public ResponseEntity<List<Item>> getMyFavorites(Authentication authentication) {
        String username = authentication.getName();
        List<Favorite> favorites = favoriteRepository.findByUsername(username);

        List<Item> items = favorites.stream().map(Favorite::getItem).collect(Collectors.toList());
        return ResponseEntity.ok(items);
    }

    @PostMapping("/{itemId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long itemId, Authentication authentication) {
        String username = authentication.getName();

        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Item not found");
        }

        Optional<Favorite> existing = favoriteRepository.findByUsernameAndItem_Id(username, itemId);
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Item is already in favorites");
        }

        Favorite favorite = new Favorite(username, itemOpt.get());
        favoriteRepository.save(favorite);
        return ResponseEntity.ok("Item added to favorites successfully");
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long itemId, Authentication authentication) {
        String username = authentication.getName();

        Optional<Favorite> existing = favoriteRepository.findByUsernameAndItem_Id(username, itemId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return ResponseEntity.ok("Item removed from favorites successfully");
        }

        return ResponseEntity.notFound().build();
    }
}
