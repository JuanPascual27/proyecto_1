package com.ingsoft.sentinel_map.risk;

import java.util.Map;

import lombok.Data;

@Data
public class RiskFeature {
	private String type = "Feature";
	private Map<String, Object> geometry;
	private Map<String, Object> properties;
}
