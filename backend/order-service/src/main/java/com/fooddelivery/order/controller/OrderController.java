package com.fooddelivery.order.controller;

import com.fooddelivery.order.dto.OrderItemDto;
import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.model.CustomUserDetails;
import com.fooddelivery.order.model.MenuItem;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.model.User;
import com.fooddelivery.order.repository.MenuItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request, Authentication authentication) {
        try {
            // 1. Получаем email из токена
            String email = authentication.getName(); // из Subject токена

            // 2. Находим пользователя по email, чтобы получить userId
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Long userId = user.getId();

            // 3. Считаем общую сумму и формируем JSON items
            double total = 0.0;
            StringBuilder itemsJson = new StringBuilder("[");
            boolean first = true;

            for (OrderItemDto itemDto : request.getItems()) {
                MenuItem menuItem = menuItemRepository.findById(itemDto.getMenuItemId())
                        .orElseThrow(() -> new RuntimeException("Menu item not found"));

                double price = menuItem.getPrice();
                int quantity = itemDto.getQuantity();
                double subtotal = price * quantity;
                total += subtotal;

                if (!first) itemsJson.append(",");
                first = false;

                itemsJson.append(String.format(
                        "{\"menuItemId\":%d,\"name\":\"%s\",\"quantity\":%d,\"price\":%.2f}",
                        menuItem.getId(), menuItem.getName(), quantity, price
                ));
            }
            itemsJson.append("]");

            // 4. Создаём заказ
            Order order = new Order();
            order.setUserId(userId);
            order.setTotalPrice(total);
            order.setStatus("CREATED");
            order.setCreatedAt(LocalDateTime.now());
            order.setItems(itemsJson.toString());

            orderRepository.save(order);

            // 5. Формируем ответ
            OrderResponse response = new OrderResponse();
            response.setOrderId(order.getId());
            response.setStatus(order.getStatus());
            response.setTotal(order.getTotalPrice());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(null);
        }
    }


    // Получение всех заказов пользователя
    @GetMapping("/user/{userId}")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // Получение заказа по ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Обновление статуса заказа
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateOrderStatus(@PathVariable Long id, @RequestBody String status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    orderRepository.save(order);
                    return ResponseEntity.ok("Order status updated to: " + status);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Получение заказов по статусу
    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable String status) {
        return orderRepository.findByStatus(status);
    }
}