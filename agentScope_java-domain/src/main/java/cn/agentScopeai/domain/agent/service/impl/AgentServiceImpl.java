package cn.agentScopeai.domain.agent.service.impl;


import cn.agentScopeai.api.dto.AgentReq;
import cn.agentScopeai.domain.agent.adapter.repository.AgentRepository;
import cn.agentScopeai.domain.agent.model.entity.AgentEntity;
import cn.agentScopeai.domain.agent.model.entity.AgentList;
import cn.agentScopeai.domain.agent.service.AgentService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class AgentServiceImpl implements AgentService {

    @Resource
    private AgentRepository agentRepository;

    @Override
    public List<AgentEntity> getAgentList(String userId) {
        return agentRepository.getAgent(userId);
    }

    @Override
    public AgentList chooseAgent(Integer agentId) {
        if (agentId == null) {
            //log.info("智能体ID为空");
            return agentRepository.chooseAgent(0);
        }
        return agentRepository.chooseAgent(agentId);
    }

    @Override
    public int saveAgent(AgentReq agentReq) {
        String userId = agentReq.getUserId();
        String agentName = agentReq.getAgentName();
        String agentUrl = agentReq.getAgentUrl();
        String agentApiKey = agentReq.getAgentApiKey();
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (agentName == null || agentName.isBlank()) {
            throw new IllegalArgumentException("智能体名称不能为空");
        }
        if (agentUrl == null || agentUrl.isBlank()) {
            throw new IllegalArgumentException("智能体URL不能为空");
        }
        if (agentApiKey == null || agentApiKey.isBlank()) {
            throw new IllegalArgumentException("智能体API Key不能为空");
        }
        return agentRepository.saveAgent(userId, agentName, agentUrl, agentApiKey, agentReq.getAgentModel(), agentReq.getAgentDesc());
    }

    @Override
    public void deleteAgentById(Integer agentId) {
        agentRepository.deleteAgentById(agentId);
    }
}
