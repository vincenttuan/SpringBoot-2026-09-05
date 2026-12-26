package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.example.demo.filter.CaptchaFilter;

@Configuration // 告訴 Spring 說這是一張系統設定清單
public class SecurityConfig {
	
	// 提供 SpringSecurity 來使用的密碼編碼器
	// 加入 @Bean 的原因是把該方法回傳的物件交給 Spring 來管理, 好讓 SpringSecurity 能找到此物件而不用 new
	// 本方法會產生加密物件給 SpringSecurity 取用
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	// 讓 SpringSecurity 知道請求的存取, 登入, 登出的規則
	// 本方法會產生 SecurityFilterChain 這套過濾器鏈給 SpringSecurity 取用
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) {
		// 關閉 csrf
		//http.csrf(csrf -> csrf.disable());
		
		// 條件
		// 1.設定不需要驗證的路徑, "/" 表示首頁
		// 2.其他任何請求都要驗證
		http.authorizeHttpRequests(auth -> auth
										// 設定不需要驗證的路徑, "/" 表示首頁
										.requestMatchers("/", "/docs/**", "/css/**", "/login", "/captcha").permitAll()
										// 其他任何請求都要驗證
										.anyRequest().authenticated());
		
		// 3.登入成功後要跑到的頁面 (true 表示強制)
		//http.formLogin(form -> form.defaultSuccessUrl("/orders", true).permitAll());
		// 3.自訂登入頁的設定
		http.formLogin(form -> form
				// GET: 顯示客製化登入頁面
				.loginPage("/login")
				// POST: 透過表單處理登入驗證程序 
				.loginProcessingUrl("/login")
				// 登入成功之後若無特定指派預設會到達的頁面
				.defaultSuccessUrl("/orders")
				// 登入失敗時會重導到登入頁面並加上error屬性讓網頁判讀
				.failureUrl("/login?error")
				.permitAll());
				
		
		// 4.登出位置
		http.logout(logout -> logout
				// 支援 GET 的請求, 但是就沒有 CSRF 的保護
				//.logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/logout"))
				.logoutSuccessUrl("/login?logout")
				.permitAll());
		
		// 5. 同一個帳號最多只能 N 個登入
		http.sessionManagement(session -> session
				.maximumSessions(1)
				.expiredUrl("/login?expired"));
		
		// 6. 先驗證檢核碼再驗證帳密
		http.addFilterBefore(new CaptchaFilter(), UsernamePasswordAuthenticationFilter.class);
		
		return http.build();
	}
	
}
