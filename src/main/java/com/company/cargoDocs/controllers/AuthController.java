package com.company.cargoDocs.controllers;

import com.company.cargoDocs.dtos.ResponseApiDto;
import com.company.cargoDocs.dtos.userDtos.request.CreateUserDto;
import com.company.cargoDocs.dtos.userDtos.response.AccessResponseDto;
import com.company.cargoDocs.dtos.userDtos.request.LoginUserDto;
import com.company.cargoDocs.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service){
        this.service = service;
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseApiDto<AccessResponseDto>> login(@RequestBody @Valid LoginUserDto dto){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Usuário logado com sucesso", service.login(dto))
        );
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseApiDto<AccessResponseDto> create(@RequestBody  @Valid CreateUserDto dto){
        return new ResponseApiDto<>(true, "Usuário cadastrado com sucesso", service.create(dto));
    }
}
