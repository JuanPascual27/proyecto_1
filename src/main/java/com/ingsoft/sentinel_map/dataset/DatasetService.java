package com.ingsoft.sentinel_map.dataset;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ingsoft.sentinel_map.helpers.KmlParser;
import com.ingsoft.sentinel_map.risk.RiskEntity;
import com.ingsoft.sentinel_map.risk.RiskRepository;

@Service
public class DatasetService {
	@Autowired
	private RiskRepository riskRepository;
	@Autowired
	private DatasetRepository datasetRepository;
	private KmlParser parser = new KmlParser();

	public UploadResponse processUpload(MultipartFile file, String riskType, String source, String notes) {
	    validateFile(file);
	
	    String kml;
	    try { 
	    	kml = new String(file.getBytes(), StandardCharsets.UTF_8); 
    	} catch (Exception e) { 
    		throw new IllegalArgumentException("No se pudo leer el KML", e);
		}
	
	    List<KmlParser.ParsedFeature> features;
	    try { 
	    	features = parser.parse(kml, riskType, source); 
    	} catch (Exception e) { 
    		throw new IllegalArgumentException("Error parseando KML: " + e.getMessage(), e);
		}
	    
	    int count = upsertHazards(features, source);
	    
	    DatasetEntity ds = new DatasetEntity();
	    ds.setId(UUID.randomUUID().toString());
	    ds.setSource(source);
	    ds.setRiskType(riskType);
	    ds.setOriginalFileName(file.getOriginalFilename());
	    ds.setOriginalSizeBytes(file.getSize());
	    ds.setUploadedAt(Instant.now());
	    ds.setFeatureCount(count);
	    ds.setNotes(notes);
	    datasetRepository.save(ds);
	
	    UploadResponse resp = new UploadResponse();
	    resp.setDatasetId(ds.getId());
	    resp.setRiskType(riskType);
	    resp.setSource(source);
	    resp.setFileName(file.getOriginalFilename());
	    resp.setFileSizeBytes(file.getSize());
	    resp.setFeaturesIngested(count);
	    return resp;
	}
	
	private void validateFile(MultipartFile file) {
		if (file == null || file.isEmpty()) throw new IllegalArgumentException("Archivo KML vacío");
		String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
		if (!name.endsWith(".kml")) throw new IllegalArgumentException("Solo .kml por ahora");
		if (file.getSize() > 20_000_000L) throw new IllegalArgumentException("Máximo 20MB");
	}
	
	private int upsertHazards(List<KmlParser.ParsedFeature> features, String source) {
		int count = 0;
		for (var pf : features) {
			Document geometry = pf.geometry();
			Map<String, Object> properties = new HashMap<>(pf.properties());
			properties.putIfAbsent("status", "active");
			String key = source + "::" + sha256(geometry.toJson());

			RiskEntity h = riskRepository.findById(key).orElseGet(RiskEntity::new);
		    if (h.getId() == null) {
		    	h.setId(key);
		    	h.setCreatedAt(Instant.now());
		    }
		    h.setGeometry(geometry);
		    h.setProperties(properties);
		    h.setUpdatedAt(Instant.now());
		    riskRepository.save(h);
		    count++;
	    }
		return count;
	}
	
	private String sha256(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder(bytes.length * 2);
			for (byte b : bytes) sb.append(String.format("%02x", b));
			return sb.toString();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
  }

}
