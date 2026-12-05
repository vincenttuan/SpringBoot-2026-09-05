package com.example.demo.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 處理人員用
 {
 	"staffId": 98001
 }
 * */
@Data
public class StaffForm {
	
	@NotNull(message = "{staffId.required}")
	private Integer staffId;
	
}
