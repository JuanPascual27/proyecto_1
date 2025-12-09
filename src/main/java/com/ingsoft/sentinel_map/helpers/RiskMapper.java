package com.ingsoft.sentinel_map.helpers;

import java.util.Map;

import com.ingsoft.sentinel_map.risk.RiskEntity;
import com.ingsoft.sentinel_map.risk.RiskFeature;

public class RiskMapper {
	public static RiskFeature toDto(RiskEntity e) {
		RiskFeature dto = new RiskFeature();
		dto.setProperties(e.getProperties());
		dto.setGeometry((Map<String, Object>) (Object) e.getGeometry());
		return dto;
	}
}
