package cn.agentScopeai.infrastructure.adapter.repository;

import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.infrastructure.dao.IAgentSessionDao;
import cn.agentScopeai.infrastructure.dao.po.AgentSessionPO;
import cn.agentScopeai.types.common.UserContext;
import com.alibaba.fastjson.JSON;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.session.Session;
import io.agentscope.core.state.SessionKey;
import io.agentscope.core.state.SimpleSessionKey;
import io.agentscope.core.state.State;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
public class DatabaseSession implements Session {

    @Resource
    private IAgentSessionDao agentSessionDao;

    public void bindUserId(String userId) {
        UserContext.setUserId(userId);
    }

    public void clearUserId() {
        UserContext.clear();
    }

    @Override
    public void save(SessionKey sessionKey, String key, State value) {
    }

    @Override
    public void save(SessionKey sessionKey, String key, List<? extends State> values) {
        String sessionId = sessionKey.toString();
        String userId = UserContext.getUserId();
        
        // 获取数据库中已有的消息数量，避免重复插入
        List<AgentSessionPO> existing = agentSessionDao.queryBySessionId(sessionId, userId);
        int existingCount = existing != null ? existing.size() : 0;
        
        // 仅插入新增的消息
        for (int i = existingCount; i < values.size(); i++) {
            State state = values.get(i);
            if (state instanceof Msg msg) {
                AgentSessionPO agentSessionPO = new AgentSessionPO();
                agentSessionPO.setUserId(userId);
                agentSessionPO.setSessionId(sessionId);
                agentSessionPO.setSessionValue(JSON.toJSONString(values));
                
                MsgRole role = msg.getRole();
                String textContent = msg.getTextContent();
                agentSessionPO.setSessionRole(role.toString());
                agentSessionPO.setSession_message(textContent);
                agentSessionDao.insert(agentSessionPO);
            }
        }
    }

    @Override
    public <T extends State> Optional<T> get(SessionKey sessionKey, String key, Class<T> type) {
        return Optional.empty();
    }

    @Override
    public <T extends State> List<T> getList(SessionKey sessionKey, String key, Class<T> itemType) {
        String userId = UserContext.getUserId();
        List<AgentSessionPO> list = agentSessionDao.queryBySessionId(sessionKey.toString(), userId);
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        List<T> result = new ArrayList<>();
        for (AgentSessionPO po : list) {
            if (po.getSessionRole() != null && po.getSession_message() != null) {
                Msg msg = Msg.builder()
                        .role(MsgRole.valueOf(po.getSessionRole()))
                        .textContent(po.getSession_message())
                        .build();
                result.add((T) msg);
            }
        }
        return result;
    }

    @Override
    public boolean exists(SessionKey sessionKey) {
        String userId = UserContext.getUserId();
        List<AgentSessionPO> list = agentSessionDao.queryBySessionId(sessionKey.toString(), userId);
        return list != null && !list.isEmpty();
    }

    @Override
    public void delete(SessionKey sessionKey) {

    }

/*    @Override
    public void delete(SessionKey sessionKey, String userId) {
        agentSessionDao.deleteBySessionId(sessionKey.toString(), userId);
    }*/

    @Override
    public Set<SessionKey> listSessionKeys() {
        String userId = UserContext.getUserId();
        //log.info("userId = {}", userId);
        List<SessionKeyVO> sessionIds = agentSessionDao.listDistinctSessionIds(userId);
        Set<SessionKey> result = new HashSet<>();
        for (SessionKeyVO vo : sessionIds) {
            result.add(SimpleSessionKey.of(vo.getSessionId()));
        }
        return result;
    }
}
