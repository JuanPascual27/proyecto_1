package com.ingsoft.sentinel_map.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
	@Autowired
	private UserRepository repository;
	@Autowired
	private PasswordEncoder encoder;
	
	public UserEntity register(UserEntity user) {
		if (repository.findByEmail(user.getEmail()).isPresent()) {
	        throw new RuntimeException("El correo ya está registrado");
	    }
        user.setPassword(encoder.encode(user.getPassword()));
        return repository.save(user);
	}
	
	public UserEntity getByEmail(String email) {
		return repository.findByEmail(email).orElse(null);
	}
}
