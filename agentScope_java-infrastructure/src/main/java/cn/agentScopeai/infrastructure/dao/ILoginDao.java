package cn.agentScopeai.infrastructure.dao;

import cn.agentScopeai.infrastructure.dao.po.UserPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ILoginDao {

    UserPo isLogin(@Param("userPhone") String userPhone, @Param("password") String password);

    void insert(String userPhone, String password);

}
