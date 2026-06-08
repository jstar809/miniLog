package com.asdf.minilog.controller;

import com.asdf.minilog.dto.AuthencationRequsetDto;
import com.asdf.minilog.dto.AuthencationResponceDto;
import com.asdf.minilog.dto.UserResponseDto;
import com.asdf.minilog.security.JwtUtill;
import com.asdf.minilog.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/auth")
public class AuthenticationController {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtill jwtUtill;
    private final UserDetailsService userDetailsService;
    private final UserService userService;

    public AuthenticationController(
            AuthenticationManager authenticationManager,
            JwtUtill jwtUtill,
            UserDetailsService userDetailsService,
            UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtill = jwtUtill;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthencationRequsetDto authencationRequsetDto) {
        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authencationRequsetDto.getUsername(),
                            authencationRequsetDto.getPassword()));

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(authencationRequsetDto.getUsername());
            UserResponseDto userResponseDto =
                    userService.getUserByUserName(userDetails.getUsername());
            return ResponseEntity.ok(
                    AuthencationResponceDto.builder()
                            .jwt(jwtUtill.gennerateToken(userDetails, userResponseDto.getId())));

        } catch (BadCredentialsException e) {
            log.error("Authentication failed : {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("invalid crendetials");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error ocuurid during authentication");
        }
    }
}
