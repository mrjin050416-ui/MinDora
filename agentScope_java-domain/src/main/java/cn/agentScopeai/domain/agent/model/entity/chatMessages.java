package cn.agentScopeai.domain.agent.model.entity;

import lombok.Data;

@Data
public class chatMessages {


    private String userId;

    private String sessionId;

    private String sessionRole;

    private String sessionMessage;

    private String sessionValue;
}
