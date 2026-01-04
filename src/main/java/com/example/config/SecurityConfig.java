package com.example.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.CustomFormAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.LoginToContinue;

@ApplicationScoped
@CustomFormAuthenticationMechanismDefinition(
    loginToContinue = @LoginToContinue(
        // 未認証ユーザーが保護リソースにアクセスした場合にリダイレクトされるページ
        loginPage = "/login.xhtml?faces-redirect=true",
        // 認証失敗時の遷移先
        errorPage = "/login.xhtml?faces-redirect=true"
    )
)
public class SecurityConfig {
    // クラス内の実装は不要
}