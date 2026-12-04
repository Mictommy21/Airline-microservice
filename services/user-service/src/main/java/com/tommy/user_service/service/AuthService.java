
package com.tommy.user_service.service;

import com.tommy.payload.response.dto.UserDTO;
import com.tommy.payload.response.request.AuthResponse;

public interface AuthService {

    AuthResponse login(String email, String password) throws Exception;

    AuthResponse signup(UserDTO req) throws Exception;
}
