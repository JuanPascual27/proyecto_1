package com.ingsoft.sentinel_map.risk;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RiskRepository extends MongoRepository<RiskEntity, String> {
	@Query(value = "{ 'properties.riskType': ?0, 'properties.status': ?1 }")
	List<RiskEntity> findByRiskTypeAndStatus(String riskType, String status);
}
