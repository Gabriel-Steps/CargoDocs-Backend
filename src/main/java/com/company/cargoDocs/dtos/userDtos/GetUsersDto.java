package com.company.cargoDocs.dtos.userDtos;

import java.util.UUID;

public record GetUsersDto(UUID id, String name, String email) {
}
