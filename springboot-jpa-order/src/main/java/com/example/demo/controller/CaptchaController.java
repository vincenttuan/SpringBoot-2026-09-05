package com.example.demo.controller;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class CaptchaController {
	
	// Captcha session Key
	public static final String CAPTCHA_SESSION_KEY = "LOGIN_CAPTCHA";
			
	@GetMapping(value = "/captcha", produces = MediaType.IMAGE_PNG_VALUE)
	public void captcha(HttpSession session, HttpServletResponse response) throws IOException {
		// 1. 產生檢核碼
		// 寬 160, 高 60, 4 個字, 20 條干擾縣
		LineCaptcha captcha = CaptchaUtil.createLineCaptcha(160, 60, 4, 20);
		
		// 2. 將答案保存在 session 中
		session.setAttribute(CAPTCHA_SESSION_KEY, captcha.getCode());
		
		// 3. 告訴瀏覽器回應內容是 PNG 圖片
		response.setContentType(MediaType.IMAGE_PNG_VALUE);
		
		// 4. 避免瀏覽器快取舊圖片(不同瀏覽器取消cache的方式會不同, 以下列出常見的設定)
		response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		
		// 5. 將圖片輸出給瀏覽器
		captcha.write(response.getOutputStream());
	}
	
}
