package com.wissen.tpu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.wissen.tpu.service.FileUploadService;

@CrossOrigin(origins = { "http://localhost:4200" })
@RestController
@RequestMapping("/fileUpload")
public class FileUploadController {
	@Autowired
	FileUploadService service;

	@PostMapping(value = "/submit", consumes = "multipart/form-data")
	public ResponseEntity<String> submitForm(@RequestParam("department") String department,
			@RequestParam("number") String pensioner, @RequestParam("image") MultipartFile image) {
		service.uploadImage(department, pensioner, image);
		return ResponseEntity.ok("Successfully");

	}
}
