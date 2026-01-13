package com.vbs.demo.repositories;

import com.vbs.demo.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OrderRepo extends JpaRepository<Order,Integer> {
    List<Order> findAllByCustomerId(int id);

    List<Order> findByCustomerIdOrderByCreatedAtDesc(int customerId);
}
