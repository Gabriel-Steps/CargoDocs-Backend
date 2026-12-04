package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.userDtos.GetUsersDto;
import com.company.cargoDocs.dtos.userDtos.request.CreateUserDto;
import com.company.cargoDocs.dtos.userDtos.request.UpdateUserDto;
import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.exceptions.customExceptions.userExceptions.ResourceCannotRemoveActiveUserException;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.Role;
import com.company.cargoDocs.models.enums.UserStatus;
import com.company.cargoDocs.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository repository, PasswordEncoder passwordEncoder){
        this.userRepository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<GetUsersDto> findAll(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(user ->
                    new GetUsersDto(
                            user.getId(),
                            user.getName(),
                            user.getEmail()
                    ));
    }

    public GetUsersDto findById(UUID id){
        User user =  userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum usuário encontrado com o id " + id));

        return new GetUsersDto(
                user.getId(),
                user.getName(), user.getEmail()
        );
    }

    public void delete(UUID id){
        User user = userRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "nenhum usuário encontrado com esse identificador " + id
                        ));

        if(user.getStatus() == UserStatus.ACTIVE)
            throw new ResourceCannotRemoveActiveUserException(
                    "Não é permitido remover usuário que está com status ativo"
            );

        userRepository.delete(user);
    }

    @Transactional
    public void create(CreateUserDto dto){
        User user = new User(
                dto.name(),
                dto.email(),
                passwordEncoder.encode(dto.password())
        );

        userRepository.save(user);
    }

    @Transactional
    public void update(UUID id, UpdateUserDto dto){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum usuário encontrado com esse identificador " + id
                ));

        user.update(dto);
        userRepository.save(user);
    }

    @Transactional
    public void updateStatus(UserStatus status, UUID id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum usuário encontrado com esse identificador " + id
                ));

        user.onUpdateStatus(status);
        userRepository.save(user);
    }

    @Transactional
    public void updateRole(Role role, UUID id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum usuário encontrado com esse identificador " + id
                ));

        user.onUpdateRole(role);
        userRepository.save(user);
    }
}
