package cn.agentScopeai.domain.agent.adapter.repository;


import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.domain.agent.model.entity.ListSessions;
import io.agentscope.core.ReActAgent;

import java.util.List;

public interface chatRepository {

    List<ListSessions> listMessageBySessionId(String sessionId, String userId);

    List<SessionKeyVO> listSessionKeys(String userId);

    void saveMessage(ReActAgent agent, String sessionId, String userId);

    void loadMessage(ReActAgent agent, String sessionId, String userId);

    void deleteSession(String sessionId,String userId);


}
