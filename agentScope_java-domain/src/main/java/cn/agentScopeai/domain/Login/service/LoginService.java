package cn.agentScopeai.domain.Login.service;

import cn.agentScopeai.domain.Login.model.entity.UserEntity;

public interface LoginService {


    UserEntity login(String userPhone, String password);

    void register(String userPhone, String password);

}
