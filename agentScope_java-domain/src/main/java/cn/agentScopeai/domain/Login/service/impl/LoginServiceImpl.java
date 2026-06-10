package cn.agentScopeai.domain.Login.service.impl;

import cn.agentScopeai.domain.Login.adapter.repository.LoginRepository;
import cn.agentScopeai.domain.Login.model.entity.UserEntity;
import cn.agentScopeai.domain.Login.service.LoginService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;


@Service
public class LoginServiceImpl implements LoginService {

    @Resource
    private LoginRepository loginRepository;

    @Override
    public UserEntity login(String userPhone, String password) {
        return loginRepository.isLogin(userPhone,password);
    }

    @Override
    public void register(String userPhone, String password) {
        loginRepository.register(userPhone,password);
    }
}
