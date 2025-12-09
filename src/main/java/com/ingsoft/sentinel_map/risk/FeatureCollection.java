package com.ingsoft.sentinel_map.risk;

import java.util.List;

import lombok.Data;

@Data
public class FeatureCollection {
	private String type = "FeatureCollection";
	private List<RiskFeature> features;
}
