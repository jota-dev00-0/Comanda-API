package com.jota.studies.Comanda_API.controller;

import com.jota.studies.Comanda_API.dto.UserDTO;
import com.jota.studies.Comanda_API.dto.LoginResponseDTO;
import com.jota.studies.Comanda_API.dto.RegisterDTO;
import com.jota.studies.Comanda_API.entity.User;
import com.jota.studies.Comanda_API.repository.UserRepository;
import com.jota.studies.Comanda_API.service.AuthService;
import com.jota.studies.Comanda_API.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;


    @PostMapping("/login")
    public ResponseEntity login (@RequestBody @Valid UserDTO userDTO){
        var token = authService.login(userDTO);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody @Valid RegisterDTO registerDTO){
        authService.register(registerDTO);
        return ResponseEntity.ok().build();
    }
}
