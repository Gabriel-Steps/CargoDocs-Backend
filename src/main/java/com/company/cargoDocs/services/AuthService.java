package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.userDtos.request.CreateUserDto;
import com.company.cargoDocs.dtos.userDtos.response.AccessResponseDto;
import com.company.cargoDocs.dtos.userDtos.request.LoginUserDto;
import com.company.cargoDocs.exceptions.customExceptions.authExceptions.ResourceInactiveUserLoginNotAllowedException;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.UserStatus;
import com.company.cargoDocs.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AccessResponseDto create(CreateUserDto dto){
        User user = new User(
                dto.name(),
                dto.email(),
                passwordEncoder.encode(dto.password())
        );

        repository.save(user);
        String token = jwtService.generateToken(user);

        return new AccessResponseDto(
                user.getName(),
                user.getEmail(),
                token
        );
    }

    public AccessResponseDto login(LoginUserDto dto){
        User user = repository.findByEmail(dto.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Email ou senha inválidos"
                ));

        if(user.getStatus() != UserStatus.ACTIVE)
            throw new ResourceInactiveUserLoginNotAllowedException(
                    "Usuário inativo não tem autorização de realizar login, indetificador do usuário " + user.getId()
            );

        boolean passwordMatches = passwordEncoder.matches(
                dto.password(),
                user.getPassword()
        );

        if (!passwordMatches){
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos"
            );
        }

        String token = jwtService.generateToken(user);

        return new AccessResponseDto(
                user.getName(),
                user.getEmail(),
                token
        );
    }
}
