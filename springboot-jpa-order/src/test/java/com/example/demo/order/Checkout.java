package com.example.demo.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Invoice;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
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
		// 訂單
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("查無訂單"));
		
		// 發票號碼
		String invoiceNo = "GH00000001";
		// 建立發票
		Invoice invoice = new Invoice();
		invoice.setInvoiceNo(invoiceNo);
		invoice.setOrder(order);
		
		// 設定訂單狀態
		order.setStatus(OrderStatus.PAID);
		
		// 儲存發票
		Invoice savedInvoice = invoiceRepository.save(invoice);
		
		// 同步給 order 做反向關聯
		order.setInvoice(savedInvoice);
		
		System.out.println("訂單編號: " + order.getId());
		System.out.println("訂單狀態: " + order.getStatus());
		System.out.println("發票號碼: " + savedInvoice.getInvoiceNo());
		
	}
	
	
}
