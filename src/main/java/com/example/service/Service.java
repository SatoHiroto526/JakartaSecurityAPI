package com.example.service;

import java.util.ArrayList;
import java.util.List;

import com.example.convert.Convert;
import com.example.dto.User;
import com.example.entity.UserEntity;
import com.example.repository.Repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@RequestScoped
@Transactional
public class Service {

    @Inject
    private Repository repo;

    @Inject
    private Convert convert;

    public List<User> getUser(String username) {
        List<User> dtoList = new ArrayList<>();
        List<UserEntity> entityList = repo.getUser(username);
        for (UserEntity entity : entityList) {
            dtoList.add(convert.userEntityToDto(entity));
        }
        return dtoList;
    }

    public void registerUser(User user) {
        UserEntity entity = convert.userDtoToEntity(user);
        repo.registerUser(entity);
    }
    
}
