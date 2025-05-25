package com.quest.etna.interfaces;

import org.springframework.security.core.Authentication;
import com.quest.etna.dto.AuthenticationRequestDto;
import com.quest.etna.dto.AuthenticationResponseDto;
import com.quest.etna.dto.RefreshTokenRequestDto;
import com.quest.etna.dto.UserRegisterDto;

public interface IAuthenticationService {

  /**
   * Register a new user
   * 
   * @param request
   * @return UserRegisterDto
   */
  UserRegisterDto register(AuthenticationRequestDto request);

  /**
   * Authenticate a user
   * 
   * @param request
   * @return AuthenticationResponseDto
   */
  AuthenticationResponseDto authenticate(AuthenticationRequestDto request);

  /**
   * Refresh a token
   * 
   * @param request
   * @return AuthenticationResponseDto
   */
  AuthenticationResponseDto refreshToken(RefreshTokenRequestDto request);

  /**
   * Get the current user
   * 
   * @param authentication
   * @return UserRegisterDto
   */
  UserRegisterDto getCurrentUser(Authentication authentication);

}