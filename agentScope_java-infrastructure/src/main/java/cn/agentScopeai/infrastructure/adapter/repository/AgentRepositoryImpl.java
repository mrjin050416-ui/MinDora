package cn.agentScopeai.infrastructure.adapter.repository;

import cn.agentScopeai.domain.agent.adapter.repository.AgentRepository;
import cn.agentScopeai.domain.agent.model.entity.AgentEntity;
import cn.agentScopeai.domain.agent.model.entity.AgentList;
import cn.agentScopeai.infrastructure.dao.IAgentDao;
import cn.agentScopeai.infrastructure.dao.po.AgentPo;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Repository
public class AgentRepositoryImpl implements AgentRepository {

    @Resource
    private IAgentDao agentDao;

    @Override
    public List<AgentEntity> getAgent(String userId) {
        List<AgentPo> agentPoList = agentDao.queryAgentList(userId);
        if (agentPoList == null || agentPoList.isEmpty()) {
            return new ArrayList<>();
        }
        return agentPoList.stream().map(agentPo -> {
            AgentEntity agentEntity = new AgentEntity();
            BeanUtils.copyProperties(agentPo, agentEntity);
            return agentEntity;
        }).collect(Collectors.toList());
    }

    @Override
    public AgentList chooseAgent(Integer agentId) {
        AgentPo agentPo = agentDao.queryAgentListByAgentId(agentId);
        if (agentPo == null) {
            return null;
        }
        AgentList agentList = new AgentList();
        agentList.setAgentUrl(agentPo.getAgentUrl());
        agentList.setAgentApiKey(agentPo.getAgentApiKey());
        agentList.setAgentModel(agentPo.getAgentModel());
        return agentList;
    }

    @Override
    public int saveAgent(String userId, String agentName, String agentUrl, String agentApiKey,
                         String agentModel, String agentDesc) {
        int nextAgentId = agentDao.queryMaxAgentId() + 1;
        return agentDao.save(userId, nextAgentId, agentName, agentUrl, agentApiKey, agentModel, agentDesc);
    }

    @Override
    public void deleteAgentById(Integer agentId) {
        agentDao.deleteAgentById(agentId);
    }

}
