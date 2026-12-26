package com.example.demo.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.dto.OrderDto;
import com.example.demo.form.CheckoutForm;
import com.example.demo.form.OrderItemForm;
import com.example.demo.form.QuantityForm;
import com.example.demo.form.StaffForm;
import com.example.demo.service.OrderService;

import jakarta.validation.Valid;

/**
| 功能 | Spring 接收的方法 | 網址 | 隱藏欄位 |
=========================================
| 清單 | GET | /orders | 無 |
| 詳細 | GET | /orders/{orderId} | 無 |
| 建立空訂單 | POST | /orders | 無 |
| 加入明細 | POST | /orders/{orderId}/items | 無 |
| 修改數量 | PATCH | /orders/{orderId}/items/{itemId}/update | _method=PATCH |
| 刪除明細 | DELETE | /orders/{orderId}/items/{itemId}/delete | _method=DELETE |
| 指派人員 | POST | /orders/{orderId}/staffs | 無 |
| 解除指派 | DELETE | /orders/{orderId}/staffs/{staffId}/delete | _method=DELETE |
| 結帳 | POST | /orders/{orderId}/checkout | 無 |
| 取消訂單 | PATCH | /orders/{orderId}/cancel | _method=PATCH

| 狀態 | 明細增刪修改 | 結帳 | 取消 | 人員指派／解除 |
======================================================================
| PENDING_PAYMENT | 可以，且必須尚未開票 | 有明細且尚未開票時可以 | 可以 | 可以 |
| PAID | 不可以 | 不可重複結帳 | 可以，保留發票 | 可以 |
| CANCELLED | 不可以 | 不可以 | 不可重複取消 | 可以

*/
@Controller
@RequestMapping("/orders")
public class OrderController {
	
	@Autowired
	private OrderService orderService;
	
	// 清單 | GET | /orders
	@GetMapping
	public String list(Principal principal, Model model) {
		// 將資料送給前端
		model.addAttribute("orders", orderService.findAll());
		model.addAttribute("username", principal.getName());
		return "list";
	}
	
	// 詳細 | GET | /orders/{orderId}
	@GetMapping("/{orderId}")
	public String orderDetail(@PathVariable Integer orderId, Model model) {
		// 將需要預備的資料給 model
		prepareDetailModel(orderId, model);
		return "detail";
	}
	
	// 建立空訂單 | POST | /orders
	// Principal 是 Java 標準安全介面, 代表已經通過登入驗證的使用者身分
	@PostMapping
	public String create(Principal principal) {
		
		String username = principal.getName(); // 從 principal 物件中拿到 使用者帳號
		
		Integer orderId = orderService.create(username);
		
		// 建立成功, 返回到 detail.html 頁面
		return "redirect:/orders/" + orderId;
	}
	
	// 加入明細 | POST | /orders/{orderId}/items
	@PostMapping("/{orderId}/items")
	public String addItem(@PathVariable Integer orderId, 
						  @Valid OrderItemForm orderItemForm,
						  BindingResult bindingResult,
						  Model model) {
		
		// 驗證資料
		if(bindingResult.hasErrors()) {
			prepareDetailModel(orderId, model);
			model.addAttribute("anchor", "add-item-section");
			return "detail";
		}
		
		// 加入明細
		orderService.addItem(orderId, orderItemForm);
		
		// 建立成功, 返回到 detail.html 頁面
		return "redirect:/orders/" + orderId;
	}
	
	// 加入處理人員 | POST | /orders/{orderId}/staffs
	@PostMapping("/{orderId}/staffs")
	public String addStaff(@PathVariable Integer orderId, 
						   @Valid StaffForm staffForm, 
						   BindingResult bindingResult, 
						   Model model) {
		
		// 驗證資料
		if(bindingResult.hasErrors()) {
			prepareDetailModel(orderId, model);
			model.addAttribute("anchor", "add-staff-section");
			return "detail";
		}
		
		// 加入處理人員
		orderService.addStaff(orderId, staffForm);
		
		// 建立成功, 返回到 detail.html 頁面
		return "redirect:/orders/" + orderId;
	}
	
	// 結帳 | POST | /orders/{orderId}/checkout
	@PostMapping("/{orderId}/checkout")
	public String checkout(@PathVariable Integer orderId, 
						   @Valid CheckoutForm checkoutForm, 
						   BindingResult bindingResult,
						   Model model) {
		
		// 驗證資料
		if(bindingResult.hasErrors()) {
			prepareDetailModel(orderId, model);
			return "detail";
		}
		
		// 結帳
		orderService.checkout(orderId);
		
		// 建立成功, 返回到 list.html 頁面
		return "redirect:/orders";
	}
	
	// 刪除明細 | DELETE | /orders/{orderId}/items/{itemId}/delete
	@DeleteMapping("/{orderId}/items/{itemId}/delete")
	public String deleteItem(@PathVariable Integer orderId, @PathVariable Integer itemId) {
		// 刪除明細
		orderService.removeItem(orderId, itemId);
		
		// 刪除成功, 返回到 detail.html 頁面
		return "redirect:/orders/" + orderId;
	}
	
	// 解除指派 | DELETE | /orders/{orderId}/staffs/{staffId}/delete
	@DeleteMapping("/{orderId}/staffs/{staffId}/delete")
	public String removeStaff(@PathVariable Integer orderId, @PathVariable Integer staffId) {
		// 解除指派
		orderService.removeStaff(orderId, staffId);
		
		// 解除成功, 返回到 detail.html 頁面	
		return "redirect:/orders/" + orderId;
	}
	
	// 修改數量 | PATCH | /orders/{orderId}/items/{itemId}/update
	@PatchMapping("/{orderId}/items/{itemId}/update")
	public String updateQty(@PathVariable Integer orderId, 
							@PathVariable Integer itemId, 
							@Valid QuantityForm quantityForm,
							BindingResult bindingResult,
							Model model) {
		
		// 驗證資料
		if(bindingResult.hasErrors()) {
			prepareDetailModel(orderId, model);
			return "detail";
		}
		
		// 修改數量
		orderService.updateQuantity(orderId, itemId, quantityForm);
		
		// 修改數量成功, 返回到 detail.html 頁面	
		return "redirect:/orders/" + orderId;
	}
	
	// 統一準備 detail.html 所需用的訂單資料與表單預設物件
	private void prepareDetailModel(Integer orderId, Model model) {
		OrderDto orderDto = orderService.findById(orderId);
		model.addAttribute("order", orderDto);
		
		if(!model.containsAttribute("orderItemForm")) {
			model.addAttribute("orderItemForm", new OrderItemForm());
		}
		
		if(!model.containsAttribute("staffForm")) {
			model.addAttribute("staffForm", new StaffForm());
		}
		
		if(!model.containsAttribute("checkoutForm")) {
			model.addAttribute("checkoutForm", new CheckoutForm());
		}
		
		if(!model.containsAttribute("quantityForm")) {
			model.addAttribute("quantityForm", new QuantityForm());
		}
	}
}



