package com.ingsoft.sentinel_map.user;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<UserEntity, String> {
	Optional<UserEntity> findByEmail(String email);
	
	boolean existsByEmail(String email);
}
