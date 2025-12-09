package com.ingsoft.sentinel_map.dataset;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document("datasets")
public class DatasetEntity {
	@Id
	private String id;
	private String source;
	private String riskType;
	private String originalFileName;
	private long originalSizeBytes;
	private Instant uploadedAt;
	private String notes;
	private int featureCount;

}
