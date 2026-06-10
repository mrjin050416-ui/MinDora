package cn.agentScopeai.infrastructure.dao;

import cn.agentScopeai.infrastructure.dao.po.AgentPo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IAgentDao {

    List<AgentPo> queryAgentList(String userId);

    AgentPo queryAgentListByAgentId(Integer agentId);

    Integer queryMaxAgentId();

    int save(String userId, Integer agentId, String agentName, String agentUrl,
             String agentApiKey, String agentModel, String agentDesc);

    void deleteAgentById(Integer agentId);
}
