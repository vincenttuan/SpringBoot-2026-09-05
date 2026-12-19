package com.example.demo.service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.OrderDto;
import com.example.demo.form.OrderItemForm;
import com.example.demo.form.QuantityForm;
import com.example.demo.form.StaffForm;
import com.example.demo.model.Invoice;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.Product;
import com.example.demo.model.Staff;
import com.example.demo.model.User;
import com.example.demo.repository.InvoiceRepository;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.StaffRepository;
import com.example.demo.repository.UserRepository;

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

	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private StaffRepository staffRepository;

	@Autowired
	private InvoiceRepository invoiceRepository;
	
	@Autowired
	private OrderItemRepository orderItemRepository;

	@Autowired
	private UserRepository userRepository;
	
	// 取得授權物件(包含:帳戶資料與ROLE角色)
	private Authentication getCurrentAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}
	
	// 判斷是否是 ADMIN 的角色
	private boolean isAdmin(Authentication authentication) {
		return authentication.getAuthorities()
							 .stream()
							 .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
	}
	
	// 查詢所有訂單
	public List<OrderDto> findAll() {
		// 取得登入的授權資料
		Authentication authentication = getCurrentAuthentication();
		// 判斷角色
		if(isAdmin(authentication)) {
			// "ADMIN" 角色
			return orderRepository.findAll()
								  .stream()
								  .map(this::toOrderDto)
								  .toList();
		}
		// "USER" 角色
		return orderRepository.findAllByUsernameWithItems(authentication.getName())
							  .stream()
							  .map(this::toOrderDto)
							  .toList();
		
	}
	
	// 查詢單筆訂單資料
	public OrderDto findById(Integer orderId) {
		return toOrderDto(getOrder(orderId));
	}
	
	// 加入明細
	public void addItem(Integer orderId, OrderItemForm orderItemForm) {
		// 1.取得訂單
		Order order = getOrder(orderId);
		
		// 2.建立 orderItem
		OrderItem orderItem = buildItem(orderItemForm);
		
		// 3.將 orderItem 放入到 order 中
		order.addItem(orderItem);
		
	}
	
	// 建立訂單
	public Integer create(String username) {
		// 根據 username 找 User 物件
		User user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalStateException("查無使用者"));
		
		Order order = new Order(); // 新的空訂單(未進資料庫), 無 id
		order.setUser(user); // 在新的空訂單中設定使用者
		
		Order savedOrder = orderRepository.save(order); // 存入資料庫並得到已經在資料庫儲存好的訂單, 有 id
		return savedOrder.getId();
	}
	
	// 加入處理人員
	public void addStaff(Integer orderId, StaffForm staffForm) {
		// 1.取得訂單
		Order order = getOrder(orderId);
		
		// 2.取得人員
		Staff staff = getStaff(staffForm.getStaffId());
		
		// 3.加入人員
		order.addStaff(staff);
	}
	
	// 結帳
	public void checkout(Integer orderId) {
		// 1.取得訂單
		Order order = getOrder(orderId);
		
		// 2.設定訂單狀態
		order.setStatus(OrderStatus.PAID);
		
		// 3.取得發票號碼
		String invoiceNo = invoiceRepository.nextInvoiceNo();
		
		// 4. 建立發票檔
		Invoice invoice = new Invoice();
		invoice.setInvoiceNo(invoiceNo);
		invoice.setOrder(order);
		
		// 5.將新的發票檔存入到資料庫中
		invoiceRepository.save(invoice);
	}
	
	// 刪除明細
	public void removeItem(Integer orderId, Integer itemId) {
		// 1.取得訂單
		Order order = getOrder(orderId);
		
		// 2.取得訂單細目
		OrderItem item = getItem(itemId);
		
		// 3.移除訂單項目
		order.removeItem(item);
	}
	
	// 解除指派
	public void removeStaff(Integer orderId, Integer staffId) {
		// 1.取得訂單
		Order order = getOrder(orderId);
		
		// 2.解除指派
		order.getStaffs().removeIf(staff -> staff.getId().equals(staffId));
	}
	
	// 修改數量
	public void updateQuantity(Integer orderId, Integer itemId, QuantityForm quantityForm) {
		// 1.取得訂單
		Order order = getOrder(orderId);
		
		// 2.取得訂單細目
		OrderItem item = getItem(itemId);
		
		// 3.修改數量
		item.setQuantity(quantityForm.getQuantity());
	}
	
	// -- 共用方法 -----------------------------
	// 取得訂單細目
	private OrderItem getItem(Integer itemId) {
		return orderItemRepository.findById(itemId).orElseThrow(() -> new NoSuchElementException("查無訂單明細"));
	}
	
	// 取得處理人員
	private Staff getStaff(Integer staffId) {
		return staffRepository.findById(staffId).orElseThrow(() -> new NoSuchElementException("查無處理人員"));
	}
	
	// 建立明細
	private OrderItem buildItem(OrderItemForm orderItemForm) {
		// 取得商品
		Product product = getProduct(orderItemForm.getProductId());
		
		// 建立 orderItem
		OrderItem orderItem = new OrderItem();
		orderItem.setProduct(product); // 設定商品
		orderItem.setUnitPrice(product.getPrice()); // 設定商品單價
		orderItem.setQuantity(orderItemForm.getQuantity()); // 設定數量
		
		return orderItem;
	}
	
	// 查找商品
	private Product getProduct(Integer productId) {
		return productRepository.findById(productId).orElseThrow(() -> new NoSuchElementException("查無商品"));
	}
	
	// 查找訂單
	private Order getOrder(Integer orderId) {
		// 判斷該筆訂單的使用者是否是登入者
		Authentication authentication = getCurrentAuthentication();
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new NoSuchElementException("查無訂單"));
		
		// 管理員可以取得全部訂單
		if(isAdmin(authentication)) {
			return order;
		}
		
		// 一般使用者
		User owner = order.getUser(); // 訂單擁有者
		
		if(owner == null || !authentication.getName().equals(owner.getUsername())) {
			throw new RuntimeException("你沒有權限存取此訂單");
		}
		
		return order;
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
				order.getUser() == null ? null : order.getUser().getUsername(), 
				items,
				staffs
		);
	}
	
	
}
