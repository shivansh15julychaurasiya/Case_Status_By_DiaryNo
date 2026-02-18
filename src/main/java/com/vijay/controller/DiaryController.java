package com.vijay.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vijay.dto.DiaryRequest;
import com.vijay.entity.DiaryStatusResponse;
import com.vijay.service.DiaryStatusService;

@RestController
@RequestMapping("/efiling")
public class DiaryController {

    @Autowired
    private DiaryStatusService service;

	/*
	 * // For JSON
	 * 
	 * @PostMapping(value = "/case-status/diary", consumes = "application/json")
	 * public ResponseEntity<DiaryStatusResponse> getStatusJson(
	 * 
	 * @RequestBody DiaryRequest request) {
	 * 
	 * return ResponseEntity.ok( service.getDiaryStatus(request.getDiaryNO())); }
	 */
    
    
    
    // For x-www-form-urlencoded
    @PostMapping(value = "/case-status/diary", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<DiaryStatusResponse> getStatusForm(
            DiaryRequest request) {

        return ResponseEntity.ok(
                service.getDiaryStatus(request.getDiaryNO()));
    }
}
