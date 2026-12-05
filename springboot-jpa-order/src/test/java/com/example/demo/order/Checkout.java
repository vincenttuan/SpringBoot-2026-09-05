package com.example.demo.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repository.InvoiceRepository;
import com.example.demo.repository.OrderRepository;

/**
 * 結帳並建立發票
 * */
@SpringBootTest
public class Checkout {
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired
	private InvoiceRepository invoiceRepository;
	
	@Test
	@Transactional
	@Commit
	public void checkout() {
		// 訂單編號
		Integer orderId = 1;
		String invoiceNo = "GH00000001";
		
		// 發票號碼
		
		
		// 建立發票
		
		// 設定關聯
		
	}
	
	
}
