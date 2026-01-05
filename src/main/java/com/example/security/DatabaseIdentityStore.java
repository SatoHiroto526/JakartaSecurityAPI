package com.example.security;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;

import com.example.dto.User;
import com.example.service.Service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.CallerPrincipal;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@ApplicationScoped
// IdentityStore実装クラス
// アプリケーション内で複数作成可能
public class DatabaseIdentityStore implements IdentityStore {

    @Inject
    private Service service;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    @PostConstruct
    public void init() {
        Map<String, String> parameters = new HashMap<>();
        parameters.put("Pbkdf2PasswordHash.Iterations", "3072");
        parameters.put("Pbkdf2PasswordHash.Algorithm", "PBKDF2WithHmacSHA512");
        parameters.put("Pbkdf2PasswordHash.SaltSizeBytes", "64");
        passwordHash.initialize(parameters);
    }

    @Override
    // 認証ロジック
    public CredentialValidationResult validate(Credential credential) {

        // 本クラスでサポートしていない形式に認証情報が渡されたときの処理
        if (!(credential instanceof UsernamePasswordCredential)) {
            return CredentialValidationResult.NOT_VALIDATED_RESULT;
        }

        // usernamePasswordCredential.getCaller()：ユーザーをユニークに識別する値（ユーザーIDやメールアドレスなど）
        // usernamePasswordCredential.getPassword().getValue()：パスワード
        UsernamePasswordCredential usernamePasswordCredential = (UsernamePasswordCredential) credential;
        String username = usernamePasswordCredential.getCaller();
        char[] password = usernamePasswordCredential.getPassword().getValue();

        List<User> userList = service.getUser(username);
        User user = new User();
        // ユーザーが存在しない場合
        if (userList.size() == 0) {
            return CredentialValidationResult.INVALID_RESULT;
        } else {
            user = userList.get(0);
        }

        // Pbkdf2PasswordHash.verifyでハッシュ化されたパスワードを検証
        // Pbkdf2PasswordHash.verify：第一引数：Credentialから取り出したchar[]型のパスワード、第二引数：DBなどに保存されているハッシュ化されたパスワード
        if (passwordHash.verify(password, user.getPassword())) {
            Set<String> role = new HashSet<>();
            if (user.getRole().equals("admin")) {
                role = Set.of("ADMIN");
            } else if (user.getRole().equals("user")) {
                role = Set.of("USER");
            } else {
                role = Set.of("");
            }
            return new CredentialValidationResult(new CallerPrincipal(user.getUsername()), role);
        }

        return CredentialValidationResult.INVALID_RESULT;
    }

    @Override
    // 認可ロジック
    public Set<String> getCallerGroups(CredentialValidationResult validationResult) {
        return validationResult.getCallerGroups();
    }
}