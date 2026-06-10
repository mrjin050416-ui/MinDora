package cn.agentScopeai.domain.Login.adapter.repository;

import cn.agentScopeai.domain.Login.model.entity.UserEntity;

public interface LoginRepository {


    UserEntity isLogin(String userPhone, String password);

    void register(String userPhone, String password);

}
