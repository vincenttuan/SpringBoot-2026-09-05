package com.example.demo.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@SpringBootTest
public class Login_Matches {
	
	@Autowired
	private UserRepository userRepository;
	
	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	@Test
	public void loginCheck() {
		// 使用者帳號/密碼 
		String username = "alice";
		String password = "1111";
		
		// 模擬 SpringSecurity 驗證流程
		// 1. 查詢是否有此使用者 ?
		User user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalStateException("查無帳號"));
		
		// 2. 取得該使用者在資料庫密碼雜湊值
		String encodedPassword = user.getPassword();
		
		// 3. 密碼比對 (透過 matches)
		boolean correct = passwordEncoder.matches(password, encodedPassword);
		
		// 4. 結果輸出
		System.out.printf("帳號: %s 登入: %s%n", username, correct?"成功":"失敗");
	}
	
}
