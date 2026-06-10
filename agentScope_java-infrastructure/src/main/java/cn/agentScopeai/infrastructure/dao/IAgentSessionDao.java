package cn.agentScopeai.infrastructure.dao;

import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.infrastructure.dao.po.AgentSessionPO;
import io.agentscope.core.state.SessionKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IAgentSessionDao {

    void insert(AgentSessionPO agentSessionPO);

    List<AgentSessionPO> queryBySessionId(@Param("sessionId") String sessionId, @Param("userId") String userId);

    void deleteBySessionId(@Param("sessionId") String sessionId, @Param("userId") String userId);

    List<SessionKeyVO> listDistinctSessionIds(@Param("userId") String userId);

}
