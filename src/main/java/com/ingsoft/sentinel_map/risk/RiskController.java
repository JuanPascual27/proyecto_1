package com.ingsoft.sentinel_map.risk;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ingsoft.sentinel_map.helpers.RiskMapper;

@RestController
@RequestMapping("/risk")
public class RiskController {
	@Autowired
	private RiskRepository repository;
	
	/**
	 * GET /risk?riskType=zona_inundacion&status=active
	 */
	@GetMapping
	public FeatureCollection list(
			@RequestParam String riskType,
			@RequestParam(defaultValue = "active") String status
			) {
		var p = repository.findByRiskTypeAndStatus(riskType, status);

		List<RiskFeature> features = p.stream()
				.map(RiskMapper::toDto)
				.collect(Collectors.toList());

		FeatureCollection fc = new FeatureCollection();
		fc.setFeatures(features);
		return fc;
	}
}
