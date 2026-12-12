package com.example.demo.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.OrderDto;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Staff;
import com.example.demo.repository.OrderRepository;

/**
 * 訂單核心業務邏輯服務類別。
 * 負責處理訂單的建立、查詢、新增商品明細、指派處理人員以及結帳開立發票等流程。
 * 類別層級預設套用 @Transactional，確保所有資料異動操作皆具備交易一致性。
 */
@Service
@Transactional
public class OrderService {
	
	@Autowired
	private OrderRepository orderRepository;
	
	// 查詢所有訂單
	public List<OrderDto> findAll() {
		return orderRepository.findAll().stream().map(this::toOrderDto).toList();
	}
	
	// 查詢單筆訂單資料
	public OrderDto findById(Integer orderId) {
		return toOrderDto(getOrder(orderId));
	}
	
	// -- 共用方法 -----------------------------
	// 查找訂單
	private Order getOrder(Integer orderId) {
		return orderRepository.findById(orderId).orElseThrow(() -> new NoSuchElementException("查無訂單"));
	}
	
	// 將 OrderItem 轉 OrderDto.ItemDto
	private OrderDto.ItemDto toItemDto(OrderItem item) {
		Long subTotal = (long)item.getUnitPrice() * item.getQuantity();
		return new OrderDto.ItemDto(
				item.getId(),
				item.getProduct().getId(),
				item.getProduct().getName(),
				item.getQuantity(),
				item.getUnitPrice(),
				subTotal
		);
	}
	
	// 將 Staff 轉 OrderDto.StaffDto
	private OrderDto.StaffDto toStaffDto(Staff staff) {
		return new OrderDto.StaffDto(staff.getId(), staff.getName());
	}
	
	// 將 Order 轉 OrderDto
	private OrderDto toOrderDto(Order order) {
		// 明細
		List<OrderDto.ItemDto> items = order.getItems().stream().map(this::toItemDto).toList();
		// 處理人員
		List<OrderDto.StaffDto> staffs = order.getStaffs().stream().map(this::toStaffDto).toList();
		// 總計
		long total = items.stream().mapToLong(OrderDto.ItemDto::getSubTotal).sum();
		// 發票
		String invoiceNo = order.getInvoice() == null ? null : order.getInvoice().getInvoiceNo(); 
		
		return new OrderDto(order.getId(),
				order.getStatus(),
				total,
				invoiceNo,
				items,
				staffs
		);
	}
	
	
}
