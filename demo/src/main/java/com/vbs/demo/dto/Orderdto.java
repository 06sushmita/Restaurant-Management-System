package com.vbs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Orderdto {
    int orderId;
    String customerName;
    double bill;
    String Status="pending";
    List<OrderItemdto> items;
}
