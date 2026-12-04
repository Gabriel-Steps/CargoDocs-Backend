package com.company.cargoDocs.dtos.userDtos.request;

import jakarta.validation.constraints.NotBlank;

public record CreateUserDto (
        @NotBlank(message =  "O campo nome é obrigatório!")
        String name,
        @NotBlank(message = "O campo e-mail é obrigatório!")
        String email,
        @NotBlank(message = "O campo senha é obrigatório!")
        String password
){
}
