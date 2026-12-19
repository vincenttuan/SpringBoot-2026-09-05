package com.example.demo.model;

import java.lang.invoke.ClassSpecializer.Factory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "`user`")
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(comment = "使用者編號")
	private Integer id;
	
	@Column(comment = "使用者帳號", nullable = false, unique = true, length = 50)
	private String username;
	
	@Column(comment = "使用者密碼", nullable = false, length = 255)
	private String password;
	
	@Column(comment = "USER/ADMIN 的角色相當於 ROLE_USER/ROLE_ADMIN", nullable = false, length = 30)
	private String role;
	
	@Column(comment = "帳號使否啟用", nullable = false)
	private boolean enabled = true; // 預設值: true (已啟用)

}
