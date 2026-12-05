package com.example.demo.order;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Order;
import com.example.demo.repository.OrderRepository;

@SpringBootTest
public class Read_OrderAndItems {
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Test
	@Transactional(readOnly = true)
	public void read() {
		
		List<Order> orders = orderRepository.findAll();
		
		orders.forEach(order -> {
			// 訂單主檔
			System.out.println(order);
			// 訂單明細檔
			System.out.println("\t -> " + order.getItems());
		});
		
	}
	
	
}
