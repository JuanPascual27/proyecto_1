package com.ingsoft.sentinel_map.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
	@Autowired
	private UserService service;

    @GetMapping("/me")
    public UserEntity me(Authentication auth) {
        return service.getByEmail(auth.getName());
    }
}
