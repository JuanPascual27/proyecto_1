package com.ingsoft.sentinel_map.dataset;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/dataset")
public class DatasetController {
	@Autowired
	private DatasetService service;

	@PostMapping(value = "/upload")
	public ResponseEntity<UploadResponse> upload(
			@RequestParam MultipartFile file,
			@RequestParam String riskType,
			@RequestParam String source,
			@RequestParam(required = false) String notes
			) {
		var resp = service.processUpload(file, riskType, source, notes);
		
		return ResponseEntity.ok(resp);
  }
}
