package com.example.demo.user;

import org.hibernate.annotations.Comment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@SpringBootTest
public class Add_User {
	
	@Autowired
	private UserRepository userRepository;
	
	// 建立 hash + salt 編碼器
	// BCryptPasswordEncoder = 為每組密碼自動產生隨機鹽值（Salt），並支援設定運算強度（Strength / Cost Factor），有效抵禦暴力破解與彩虹表攻擊。
	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	@Test
	@Transactional
	@Commit
	public void add() {
		// 呼叫新增使用者的方法
		createUser("admin", "1234", "ADMIN");
		createUser("alice", "1111", "USER");
		createUser("bob", "2222", "USER");
	}
	
	// 新增使用者
	private void createUser(String username, String password, String role) {
		
		// 判斷是否帳號已存在 ?
		if(userRepository.findByUsername(username).isPresent()) {
			System.out.printf("帳號 %s 已存在 !%n", username);
			return;
		}
		
		User user = new User();
		// 設定帳號
		user.setUsername(username);
		// 設定雜湊後的密碼
		user.setPassword(passwordEncoder.encode(password));
		// 設定角色
		user.setRole(role);
		// 設定啟用
		user.setEnabled(true);
		
		// 儲存
		userRepository.save(user);
		
		System.out.printf("已新增帳號: %s%n", username);
	}
	
	
}
