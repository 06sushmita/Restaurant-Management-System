package com.vbs.demo.repositories;

import com.vbs.demo.models.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OrderitemRepo extends JpaRepository<OrderItem,Integer> {
    List<OrderItem> findByOrderId(int id);
}
