package com.ingsoft.sentinel_map.dataset;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DatasetRepository extends MongoRepository<DatasetEntity, String> {
	
}
