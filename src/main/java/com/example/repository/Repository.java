package com.example.repository;

import java.util.List;

import com.example.entity.UserEntity;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@RequestScoped
public class Repository {

    @PersistenceContext
    private EntityManager em;

    public List<UserEntity> getUser(String username) {
        String jpql = " SELECT u FROM UserEntity u WHERE username = :username ";
        return em.createQuery(jpql, UserEntity.class).setParameter("username", username).getResultList();
    }
    
}
