package cn.agentScopeai.infrastructure.adapter.repository;

import cn.agentScopeai.domain.Login.adapter.repository.LoginRepository;
import cn.agentScopeai.domain.Login.model.entity.UserEntity;
import cn.agentScopeai.infrastructure.dao.ILoginDao;
import cn.agentScopeai.infrastructure.dao.po.UserPo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class LoginRepositoryImpl implements LoginRepository {

    @Resource
    private ILoginDao loginDao;

    @Override
    public UserEntity isLogin(String userPhone, String password) {
        UserPo userPo = loginDao.isLogin(userPhone, password);
        if (userPo == null) {
            return null;
        }
        UserEntity userEntity = new UserEntity();
        BeanUtils.copyProperties(userPo, userEntity);
        return userEntity;
    }

    @Override
    public void register(String userPhone, String password) {
        loginDao.insert(userPhone,password);
    }
}
