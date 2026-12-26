package com.hcl.people_service.service;

import com.hcl.people_service.model.User;

public interface JwtService {

    String generateToken(User user);
}
