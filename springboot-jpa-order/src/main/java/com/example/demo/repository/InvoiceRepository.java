package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.model.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, String> {
	
	// 主鍵是 String 發票號碼, 所以可以沿著 invoice.order.id 查到某張訂單的發票
	Optional<Invoice> findByOrder_id(Integer orderId);
	
	// 尋找最大的發票號碼
	@Query(value = "SELECT MAX(invoice_no) FROM invoice", nativeQuery = true)
	Optional<String> findMaxInvoiceNo();
	
	// 取得下一個發票號碼 = 目前最大發票號碼 + 1
	default String nextInvoiceNo() {
		int next = findMaxInvoiceNo()
					.map(no -> Integer.parseInt(no.substring(2)) + 1) // no=GH00000001 取 00000001
					                                                  //    0123456789 <- index
					                                                  // no.substring(2) = 00000001 => 1
																	  // 最後 + 1
					.orElse(1);
		return String.format("GH%08d", next);
	}
}
