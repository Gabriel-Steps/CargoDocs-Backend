package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.userDtos.GetUsersDto;
import com.company.cargoDocs.dtos.userDtos.UpdateUserDto;
import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository repository, PasswordEncoder passwordEncoder){
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<GetUsersDto> findAll() {
        return repository.findAll()
                .stream()
                .map(user ->
                    new GetUsersDto(
                            user.getId(),
                            user.getName(),
                            user.getEmail()
                    )).toList();
    }

    public GetUsersDto findById(Long id){
        User user =  repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum usuário encontrado com o id " + id));

        return new GetUsersDto(
                user.getId(),
                user.getName(), user.getEmail()
        );
    }

    public void delete(Long id){
        User user = repository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Nenhum usuário com esse id " + id
                        ));

        repository.deleteById(id);
    }

    public GetUsersDto update(Long id, UpdateUserDto dto) {
        User user = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum usuário encontrado com esse id " + id
                ));
        user.setName(dto.name());
        user.setEmail(dto.email());

        repository.save(user);

        return new GetUsersDto(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}
