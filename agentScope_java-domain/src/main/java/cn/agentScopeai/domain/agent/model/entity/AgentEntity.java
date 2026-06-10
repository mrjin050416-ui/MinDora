package cn.agentScopeai.domain.agent.model.entity;

import lombok.Data;

@Data
public class AgentEntity {

    //private String userId;

    private Integer agentId;

    private String agentName;

    private String agentUrl;

    private String agentApiKey;

    private String agentModel;

    private String agentDesc;

}
