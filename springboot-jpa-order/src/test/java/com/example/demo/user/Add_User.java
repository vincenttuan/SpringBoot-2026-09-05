package com.example.demo.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.repository.UserRepository;

@SpringBootTest
public class Add_User {
	
	@Autowired
	private UserRepository userRepository;
	
	// 建立 hash + salt 編碼器
	// BCryptPasswordEncoder = 為每組密碼自動產生隨機鹽值（Salt），並支援設定運算強度（Strength / Cost Factor），有效抵禦暴力破解與彩虹表攻擊。
	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
}
