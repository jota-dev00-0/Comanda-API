package com.jota.studies.Comanda_API.service;

import com.jota.studies.Comanda_API.dto.LoginResponseDTO;
import com.jota.studies.Comanda_API.dto.RegisterDTO;
import com.jota.studies.Comanda_API.dto.UserDTO;
import com.jota.studies.Comanda_API.entity.User;
import com.jota.studies.Comanda_API.repository.UserRepository;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    private final AuthenticationManager authenticationManager;

    public AuthService(AuthenticationManager authenticationManager){
        this.authenticationManager = authenticationManager;
    }

    public LoginResponseDTO login (UserDTO userDTO){
        var usernamePassword = new UsernamePasswordAuthenticationToken(userDTO.getUsername(), userDTO.getPassword());
        var auth = this.authenticationManager.authenticate(usernamePassword);

        var token = tokenService.generateToken((User) auth.getPrincipal());
        return new LoginResponseDTO(token);
    }

    public void register (RegisterDTO registerDTO){
        if (userRepository.findByUsername(registerDTO.getUsername()) != null){
            throw new RuntimeException("Usuario ja existe");
        }

        String encrypetdPassord = passwordEncoder.encode(registerDTO.getSenha());
        User user = new User(registerDTO.getUsername(), encrypetdPassord , registerDTO.getRole());

        userRepository.save(user);

    }

}
