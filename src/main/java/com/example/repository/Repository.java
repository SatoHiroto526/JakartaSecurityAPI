package com.example.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.entity.UserEntity;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@RequestScoped
public class Repository {

    @PersistenceContext
    private EntityManager em;

    @Inject
    // パスワードのハッシュ化を扱うクラス
    private Pbkdf2PasswordHash passwordHash;

    @PostConstruct
    public void init() {
        // Pbkdf2PasswordHashはそのままでも強力だが、Iterations／Algorithm／SaltSizeなどのパラメータを変更（上書き）することでより強力なハッシュ化が可能
        Map<String, String> parameters = new HashMap<>();
        parameters.put("Pbkdf2PasswordHash.Iterations", "3072");
        parameters.put("Pbkdf2PasswordHash.Algorithm", "PBKDF2WithHmacSHA512");
        parameters.put("Pbkdf2PasswordHash.SaltSizeBytes", "64");
        passwordHash.initialize(parameters);
    }

    public List<UserEntity> getUser(String username) {
        String jpql = " SELECT u FROM UserEntity u WHERE username = :username ";
        return em.createQuery(jpql, UserEntity.class).setParameter("username", username).getResultList();
    }

    // パスワードをハッシュ化したうえでユーザー登録
    public void registerUser(UserEntity user) {
        Integer userId = em.createQuery(" SELECT MAX(u.id) FROM UserEntity u ", Integer.class).getSingleResult();
        if (userId == null) {
            userId = 1;
        } else {
            userId += 1;
        }
        user.setId(userId);

        // Pbkdf2PasswordHash.generate()でパスワードをハッシュ化
        String hashedPassword = passwordHash.generate(user.getPassword().toCharArray()); // Stringをchar配列に変換してからハッシュ化
        user.setPassword(hashedPassword);

        // 登録
        em.persist(user);
    }
    
}
