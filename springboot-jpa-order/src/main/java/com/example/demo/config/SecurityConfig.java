package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	
	// 提供 SpringSecurity 來使用的密碼編碼器
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	// 讓 SpringSecurity 知道請求的存取, 登入, 登出的規則
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) {
		
		
		return null;
	}
	
}
