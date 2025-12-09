package com.ingsoft.sentinel_map.risk;

import java.time.Instant;
import java.util.Map;

import org.bson.Document;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;

import lombok.Data;

@Data
@org.springframework.data.mongodb.core.mapping.Document("risks")
public class RiskEntity {
	@Id
	private String id;
	private String type = "Feature";
	@GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
	private Document geometry;
	private Map<String, Object> properties;
	private Instant createdAt;
	private Instant updatedAt;
}
