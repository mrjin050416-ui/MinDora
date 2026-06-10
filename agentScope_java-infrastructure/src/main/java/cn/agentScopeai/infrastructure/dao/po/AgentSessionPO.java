package cn.agentScopeai.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentSessionPO {

    private Long id;

    private String userId;

    private String sessionId;

    private String sessionRole;

    private String session_message;

    private String sessionValue;

    private Date createTime;

    private Date updateTime;

}
