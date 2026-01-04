package com.example.convert;

import com.example.dto.User;
import com.example.entity.UserEntity;

import jakarta.enterprise.context.Dependent;

@Dependent
public class Convert {

    public User userEntityToDto(UserEntity entity) {
        User dto = new User();
        dto.setId(entity.getId());

        if (entity.getUsername() != null) {
            dto.setUsername(entity.getUsername());
        }

        if (entity.getPassword() != null) {
            dto.setPassword(entity.getPassword());
        }

        if (entity.getRole() != null) {
            dto.setRole(entity.getRole());
        }

        return dto;
    }

    public UserEntity userDtoToEntity(User dto) {
        UserEntity entity = new UserEntity();
        entity.setId(dto.getId());

        if (dto.getUsername() != null) {
            entity.setUsername(dto.getUsername());
        }

        if (dto.getPassword() != null) {
            entity.setPassword(dto.getPassword());
        }

        if (dto.getRole() != null) {
            entity.setRole(dto.getRole());
        }

        return entity;
    }
    
}
