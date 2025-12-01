package com.wissen.tpu.service;

import java.io.File;
import java.io.IOException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService {

	private static final Log logger = LogFactory.getLog(FileUploadService.class);

	@Value("${upload.path}")
	private String uploadDir;

	public void uploadImage(String department, String pensionerId, MultipartFile image) {
		String departmentDir = department.toLowerCase();
		logger.info("Saved successfully");
		String fileName = pensionerId + ".jpg";
		File departmentPath = new File(uploadDir + File.separator + departmentDir);
		File targetFile = new File(departmentPath + File.separator + fileName);
		departmentPath.mkdirs();
		try {
			image.transferTo(targetFile);
		} catch (IllegalStateException | IOException e) {
			e.printStackTrace();
		}
	}

}
