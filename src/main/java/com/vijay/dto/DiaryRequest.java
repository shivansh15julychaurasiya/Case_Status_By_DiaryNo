package com.vijay.dto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vijay.entity.DiaryStatusResponse;
import com.vijay.service.DiaryStatusService;


public class DiaryRequest {
	
	
	public String getDiaryNO() {
		return diaryNO;
	}

	public void setDiaryNO(String diaryNO) {
		this.diaryNO = diaryNO;
	}

	private String diaryNO;

  
}
