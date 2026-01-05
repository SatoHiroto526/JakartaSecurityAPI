package com.example.action;

import java.io.IOException;

import com.example.dto.User;
import com.example.service.Service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

@RequestScoped
@Named
@Getter
@Setter
public class RegisterBean {

    private User user;

    private FacesContext facesContext = FacesContext.getCurrentInstance();

    @Inject
    private Service service;

    @PostConstruct
    public void init() {
        this.user = new User();
    }

    // ユーザー登録処理
    public void register() {
        service.registerUser(user);
        try {
            facesContext.getExternalContext()
                        .getFlash()
                        .put("success", "1件のユーザーを登録しました。");
            facesContext.getExternalContext().redirect(facesContext.getExternalContext().getRequestContextPath() + "/admin/register.xhtml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
