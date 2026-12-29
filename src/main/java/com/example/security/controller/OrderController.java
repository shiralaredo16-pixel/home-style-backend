package com.example.security.controller;

import com.example.security.model.CustomUser;
import com.example.security.model.Item;
import com.example.security.model.Order;
import com.example.security.model.OrderItem;
import com.example.security.repository.UserRepository;
import com.example.security.repository.ItemRepository;
import com.example.security.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Order>> getMyOrders(Authentication authentication) {
        String username = authentication.getName();
        List<Order> orders = orderRepository.findByUsername(username);
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addItemToTempOrder(@RequestParam Long itemId, @RequestParam int quantity, Authentication authentication) {
        String username = authentication.getName();

        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Item not found");
        }

        Item item = itemOpt.get();

        if (item.getStock() < quantity) {
            return ResponseEntity.badRequest().body("Not enough items in stock! Only " + item.getStock() + " left.");
        }

        Order tempOrder = orderRepository.findByUsernameAndStatus(username, "TEMP").orElse(null);

        if (tempOrder == null) {
            Optional<CustomUser> userOpt = userRepository.findByUsername(username);
            String address = "Default Address";
            if (userOpt.isPresent()) {
                CustomUser user = userOpt.get();
                address = (user.getCountry() != null ? user.getCountry() : "") + ", " +
                        (user.getCity() != null ? user.getCity() : "");
            }

            tempOrder = new Order(username, address);
            tempOrder = orderRepository.save(tempOrder);
        }

        List<OrderItem> items = tempOrder.getOrderItems();
        if (items == null) {
            items = new ArrayList<>();
            tempOrder.setOrderItems(items);
        }

        OrderItem existingItem = null;
        for (OrderItem oi : items) {
            if (oi.getItem().getId().equals(itemId)) {
                existingItem = oi;
                break;
            }
        }

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            OrderItem orderItem = new OrderItem(tempOrder, item, quantity);
            items.add(orderItem);
        }

        item.setStock(item.getStock() - quantity);
        itemRepository.save(item);

        calculateOrderTotal(tempOrder);
        orderRepository.save(tempOrder);

        return ResponseEntity.ok("Item added to order successfully");
    }

    @PostMapping("/checkout/{orderId}")
    public ResponseEntity<?> checkoutOrder(@PathVariable Long orderId, Authentication authentication) {
        String username = authentication.getName();
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Order not found");
        }

        Order order = orderOpt.get();
        if (!order.getUsername().equals(username) || !order.getStatus().equals("TEMP")) {
            return ResponseEntity.badRequest().body("Invalid order or already closed");
        }

        order.setStatus("CLOSE");
        orderRepository.save(order);

        return ResponseEntity.ok("Order checked out successfully and status changed to CLOSE");
    }

    private void calculateOrderTotal(Order order) {
        double total = 0.0;
        if (order.getOrderItems() != null) {
            for (OrderItem oi : order.getOrderItems()) {
                total += oi.getItem().getPrice() * oi.getQuantity();
            }
        }
        order.setTotalPrice(total);
    }

    @DeleteMapping("/{orderId}/items/{itemId}")
    public ResponseEntity<?> removeItemFromTempOrder(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            Authentication authentication) {
        String username = authentication.getName();

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Order not found");
        }

        Order order = orderOpt.get();
        if (!order.getUsername().equals(username)) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        if (!"TEMP".equalsIgnoreCase(order.getStatus())) {
            return ResponseEntity.badRequest().body("Only TEMP orders can be modified");
        }

        List<OrderItem> orderItems = order.getOrderItems();
        if (orderItems == null || orderItems.isEmpty()) {
            orderRepository.delete(order);
            return ResponseEntity.ok("TEMP order was empty and deleted");
        }

        OrderItem target = null;
        for (OrderItem oi : orderItems) {
            if (oi.getItem() != null && oi.getItem().getId().equals(itemId)) {
                target = oi;
                break;
            }
        }

        if (target == null) {
            return ResponseEntity.badRequest().body("Item not found in order");
        }

        Item item = target.getItem();
        if (item != null) {
            item.setStock(item.getStock() + target.getQuantity());
            itemRepository.save(item);
        }

        orderItems.remove(target);

        if (orderItems.isEmpty()) {
            orderRepository.delete(order);
            return ResponseEntity.ok("Last item removed; TEMP order deleted");
        }

        calculateOrderTotal(order);
        orderRepository.save(order);

        return ResponseEntity.ok("Item removed from TEMP order");
    }
}