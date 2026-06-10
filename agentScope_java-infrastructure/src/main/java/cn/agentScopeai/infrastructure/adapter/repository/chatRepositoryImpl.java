package cn.agentScopeai.infrastructure.adapter.repository;

import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.domain.agent.adapter.repository.chatRepository;
import cn.agentScopeai.domain.agent.model.entity.ListSessions;
import cn.agentScopeai.infrastructure.dao.IAgentSessionDao;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.state.SimpleSessionKey;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class chatRepositoryImpl implements chatRepository {
    @Resource
    private DatabaseSession databaseSession;

    @Resource
    private IAgentSessionDao agentSessionDao;

    @Override
    public List<ListSessions> listMessageBySessionId(String sessionId, String userId) {
        InMemoryMemory memory = new InMemoryMemory();
        try {
            databaseSession.bindUserId(userId);
            memory.loadFrom(databaseSession, SimpleSessionKey.of(sessionId));
        } finally {
            databaseSession.clearUserId();
        }
        List<Msg> messages = memory.getMessages();
        List<ListSessions> result = new ArrayList<>();
        for (Msg msg : messages) {
            ListSessions session = new ListSessions();
            session.setRole(msg.getRole().toString());
            session.setMessage(msg.getTextContent());
            result.add(session);
        }
        return result;
    }

    @Override
    public List<SessionKeyVO> listSessionKeys(String userId) {
        return agentSessionDao.listDistinctSessionIds(userId);
    }

    @Override
    public void saveMessage(ReActAgent agent, String sessionId, String userId) {
        try {
            databaseSession.bindUserId(userId);
            agent.saveTo(databaseSession, SimpleSessionKey.of(sessionId));
        } finally {
            databaseSession.clearUserId();
        }
    }

    @Override
    public void loadMessage(ReActAgent agent, String sessionId, String userId) {
        try {
            databaseSession.bindUserId(userId);
            agent.loadIfExists(databaseSession, SimpleSessionKey.of(sessionId));
        } finally {
            databaseSession.clearUserId();
        }
    }

    @Override
    public void deleteSession(String sessionId, String userId) {
        agentSessionDao.deleteBySessionId(sessionId, userId);
    }
}
