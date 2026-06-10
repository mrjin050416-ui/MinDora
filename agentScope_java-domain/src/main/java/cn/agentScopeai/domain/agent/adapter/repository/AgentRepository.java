package cn.agentScopeai.domain.agent.adapter.repository;

import cn.agentScopeai.domain.agent.model.entity.AgentEntity;
import cn.agentScopeai.domain.agent.model.entity.AgentList;

import java.util.List;

public interface AgentRepository {

    List<AgentEntity> getAgent(String userId);

    AgentList chooseAgent(Integer agentId);


    int saveAgent(String userId, String agentName, String agentUrl, String agentApiKey, String agentModel, String agentDesc);

    void deleteAgentById(Integer agentId);

}
