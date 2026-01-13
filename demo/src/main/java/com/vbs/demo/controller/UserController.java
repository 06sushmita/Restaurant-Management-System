package com.vbs.demo.controller;


import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.OrderItemdto;

import com.vbs.demo.dto.Orderdto;
import com.vbs.demo.models.Menu;
import com.vbs.demo.models.Order;
import com.vbs.demo.models.OrderItem;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.MenuRepo;
import com.vbs.demo.repositories.OrderRepo;
import com.vbs.demo.repositories.OrderitemRepo;
import com.vbs.demo.repositories.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;

    @Autowired
    MenuRepo menuRepo;

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    OrderitemRepo orderitemRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user){
        userRepo.save(user);
        return "SignUp Successful";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u){
        User user = userRepo.findByUsername(u.getUsername());

        if(user == null){
            return "User not found";
        }
        if(!u.getPassword().equals(user.getPassword())){
            return "Password incorrect";
        }
        if(!u.getRole().equals(user.getRole())){
            return "Role incorrect";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/api/customer/menu")
    public List<Menu> items(){
        return menuRepo.findAll();
    }

    @Transactional
    @PostMapping("/api/customer/{customerId}/orders")
    public Order placeOrder(@PathVariable int customerId, @RequestBody List<OrderItemdto> req)
    {
        User c = userRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Order order = new Order();
        order.setCustomerName(c.getName());
        order.setCustomerId(c.getId());
        order.setStatus("PLACED");   // ✅ ADDED

        Order savedOrder = orderRepo.save(order);

        double totalCost = 0.0;

        for (OrderItemdto dto : req) {
            OrderItem item = new OrderItem();
            item.setOrderId(savedOrder.getId());
            item.setItemId(dto.getItemId());
            item.setQuantity(dto.getQuantity());

            Menu menuItem = menuRepo.findById(dto.getItemId())
                    .orElseThrow(() -> new RuntimeException("Item not found"));

            totalCost += menuItem.getPrice() * dto.getQuantity();
            item.setItemName(menuItem.getName());

            orderitemRepo.save(item);
        }

        savedOrder.setBill(totalCost);
        orderRepo.save(savedOrder);

        return savedOrder;
    }




    @GetMapping("/api/chef/orders")
    public List<Orderdto> getOrders() {
        List<Order> orders = orderRepo.findAll();
        List<Orderdto> orderDtos = new ArrayList<>();

        for (Order order : orders) {
            Orderdto dto = new Orderdto();
            dto.setOrderId(order.getId());
            dto.setCustomerName(order.getCustomerName());
            dto.setBill(order.getBill());
            dto.setStatus(order.getStatus());

            List<OrderItem> items = orderitemRepo.findByOrderId(order.getId());
            List<OrderItemdto> itemDtos = new ArrayList<>();

            for (OrderItem item : items) {
                OrderItemdto itemDto = new OrderItemdto();
                itemDto.setItemId(item.getItemId());
                itemDto.setItemName(item.getItemName());
                itemDto.setQuantity(item.getQuantity());
                itemDtos.add(itemDto);
            }

            dto.setItems(itemDtos);
            orderDtos.add(dto);
        }

        return orderDtos;
    }



    @PatchMapping("/api/chef/orders/{orderId}")
    public Order updateOrderStatus(@PathVariable int orderId, @RequestBody Map<String, String> body) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String status = body.get("status");
        order.setStatus(status);
        return orderRepo.save(order);
    }

    @GetMapping("/api/customer/{customerId}/orders")
    public List<Order> history(@PathVariable int customerId) {
        return orderRepo.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }
    @PutMapping("/api/orders/{orderId}/cancel")
    public Order cancelOrder(@PathVariable int orderId) {

        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if(order.getStatus().equals("READY") || order.getStatus().equals("CANCELLED")){
            throw new RuntimeException("Order cannot be cancelled");
        }

        order.setStatus("CANCELLED");
        return orderRepo.save(order);
    }

        @GetMapping("/api/orders/{orderId}")
        public Order getOrderDetails(@PathVariable int orderId) {
            return orderRepo.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
        }




}
