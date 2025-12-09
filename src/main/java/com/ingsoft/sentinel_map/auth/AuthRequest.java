package com.ingsoft.sentinel_map.auth;

import lombok.Data;

@Data
public class AuthRequest {
	private String email;
	private String password;
}
