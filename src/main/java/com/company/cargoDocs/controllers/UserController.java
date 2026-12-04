package com.company.cargoDocs.controllers;

import com.company.cargoDocs.dtos.ResponseApiDto;
import com.company.cargoDocs.dtos.userDtos.GetUsersDto;
import com.company.cargoDocs.dtos.userDtos.request.CreateUserDto;
import com.company.cargoDocs.dtos.userDtos.request.UpdateUserDto;
import com.company.cargoDocs.models.enums.Role;
import com.company.cargoDocs.models.enums.UserStatus;
import com.company.cargoDocs.services.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService service){
        this.userService = service;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ResponseApiDto<Void>> create(
            @RequestBody @Valid CreateUserDto dto){

        userService.create(dto);

        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Usuário criado com sucesso", null)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ResponseApiDto<GetUsersDto>> findById(
            @PathVariable UUID id
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, userService.findById(id))
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping
    public ResponseEntity<ResponseApiDto<Page<GetUsersDto>>> findAll(Pageable pageable){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, userService.findAll(pageable))
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ResponseApiDto<Void>> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateUserDto dto
    ){
        userService.update(id, dto);
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Usuário atualizado com sucesso", null)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseApiDto<Void>> delete(@PathVariable UUID id){

        userService.delete(id);
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Usuário removido com sucesso!", null)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseApiDto<Void>> updateStatus(
            @PathVariable UUID id,
            @RequestBody UserStatus status
            ){
        userService.updateStatus(status, id);

        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Status do usuário atualizado com sucesso", null)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/role")
    public ResponseEntity<ResponseApiDto<Void>> updateRole(
            @PathVariable UUID id,
            @RequestBody Role role
            ){
        userService.updateRole(role, id);

        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Papel do usuário atualizado com sucesso!", null)
        );
    }
}
