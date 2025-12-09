package com.ingsoft.sentinel_map.dataset;

import lombok.Data;

@Data
public class UploadResponse {
	private String datasetId;
	private String riskType;
	private String source;
	private String fileName;
	private long fileSizeBytes;
	private int featuresIngested;

}
