package com.example.action;

import java.io.IOException;

import com.example.dto.User;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.Password;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;
import lombok.Setter;

@RequestScoped
@Named
@Getter
@Setter
public class LoginBean {

    private User user;

    @Inject
    // JakartaSecurityを使った認証・認可に関する操作を扱うクラス
    private SecurityContext securityContext;

    private FacesContext facesContext = FacesContext.getCurrentInstance();

    @Inject
    private HttpServletRequest request;

    @PostConstruct
    public void init() {
        this.user = new User();
    }

    // ログイン処理
    public void login() {
        // Credentialインターフェース：認証情報を扱うインターフェース
        //  UsernamePasswordCredential：今回取り扱うパスワード認証で使用する実装クラス
        // 第一引数；ユーザー識別値（caller）、第二引数：Passwordクラスのコンストラクタにパスワードの文字列をセット
        Credential credential = new UsernamePasswordCredential(user.getUsername(), new Password(user.getPassword()));

        // authenticateメソッド：ログイン処理を実行するメソッド
        // authenticate()を実行することで、IdentityStoreのvalidate()がコンテナ内部から自動的に呼ばれる。
        // 戻り値：AuthenticationStatus⇒validate()の認証結果
        AuthenticationStatus status = securityContext.authenticate((HttpServletRequest)facesContext.getExternalContext().getRequest(), 
                                    (HttpServletResponse)facesContext.getExternalContext().getResponse(),
                                    AuthenticationParameters.withParams().credential(credential)); 
        
        try {
            // 以下、認証結果別の処理
            if (status == AuthenticationStatus.SUCCESS) {
                // 認証成功

                // SecurityContext.getCallerPrincipal()：ユーザー識別値を取得
                // SecurityContext.getCallerInRole()：ユーザーグループ取得
                // ログイン時にIdentityStore.getCallerGroups()を実行してユーザーグループをSecurityContextにキャッシュ
                facesContext.getExternalContext()
                        .getFlash()
                        .put("success", 
                                securityContext.getCallerPrincipal().getName() + "さん、おかえりなさい。");
                facesContext.getExternalContext().redirect(facesContext.getExternalContext().getRequestContextPath() + "/app/home.xhtml");
            } else if (status == AuthenticationStatus.SEND_FAILURE) {
                //　認証失敗
                facesContext.getExternalContext()
                        .getFlash()
                        .put("fail", 
                                "ユーザー名またはパスワードが違います。");

                facesContext.getExternalContext().redirect(facesContext.getExternalContext().getRequestContextPath() + "/login.xhtml");
            } else if (status == AuthenticationStatus.SEND_CONTINUE) {
                // コンテナがレスポンスを処理中
                // HTTPレスポンスは302リダイレクトで確定しているため。二重レスポンスを防ぐために以下を記述。
                facesContext.getResponseComplete();
                return;
            } else {
                // NOT_DONEの場合：何もしない
                return;
            }
        } catch(IOException e) {
            e.printStackTrace();
        }
    }


    // ログアウト処理
    public void logout() {
        // バグを防ぐため、HttpServletReqyuest.logout()とHttpSession.invalidate()を両方実行

        // HttpServletReqyuest.logout()
        try {
            request.logout();
        } catch(ServletException e) {
            e.printStackTrace();
        }

        // HttpSession.invalidate()
        HttpSession session = (HttpSession)facesContext.getExternalContext().getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // ログアウト後はログイン画面にリダイレクト
        try {
            facesContext.getExternalContext().redirect(facesContext.getExternalContext().getRequestContextPath() + "/login.xhtml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ユーザーグループ判定用メソッド
    public boolean hasPermissionn(String permission) {
        // SecurityContext.getCallerInRole()でユーザーグループを判定
        return securityContext.isCallerInRole(permission);
    }

}
