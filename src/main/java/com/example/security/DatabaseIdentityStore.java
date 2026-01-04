package com.example.security;

import java.util.HashSet;
import java.util.Set;
import java.util.List;

import com.example.dto.User;
import com.example.service.Service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.CallerPrincipal;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;

@ApplicationScoped
// IdentityStore実装クラス
// アプリケーション内で複数作成可能
public class DatabaseIdentityStore implements IdentityStore {

    @Inject
    private Service service;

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

        // 認証成功の際の処理
        if (new String(password).equals(user.getPassword())) {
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