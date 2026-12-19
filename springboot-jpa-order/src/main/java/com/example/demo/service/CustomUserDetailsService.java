package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.model.User;

import com.example.demo.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// 1. 取得帳號資料
		User user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalStateException("查無帳號"));
		
		// 2. 轉成 UserDetail 的 User 就是 UserDetails
		// 補充: .roles("ADMIN") 會產生 ROLE_ADMIN 
		//      .roles("USER") 會產生 ROLE_USER
		//      所以資料庫只要存 "ADMIN" 或 "USER" 即可
		UserDetails userDetails = org.springframework.security.core.userdetails.User
				.withUsername(user.getUsername()) // 設定帳號
				.password(user.getPassword()) // 設定密碼
				.roles(user.getRole()) // 設定角色
				.disabled(!user.isEnabled()) // 設定啟用
				.build(); // 建立 UserDetails 物件
		
		return userDetails;
	}
	
	
	
}
