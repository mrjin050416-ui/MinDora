package cn.agentScopeai.domain.agent.service;


import cn.agentScopeai.api.dto.AgentReq;
import cn.agentScopeai.domain.agent.model.entity.AgentEntity;
import cn.agentScopeai.domain.agent.model.entity.AgentList;

import java.util.List;

public interface AgentService {

    List<AgentEntity> getAgentList(String userId);

    AgentList chooseAgent(Integer agentId);

    int saveAgent(AgentReq agentReq);

    void deleteAgentById(Integer agentId);

}
