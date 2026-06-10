package cn.agentScopeai.trigger.http;

import cn.agentScopeai.api.dto.ChatEventVO;
import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.api.dto.chatRequest;
import cn.agentScopeai.api.response.Response;
import cn.agentScopeai.domain.agent.model.entity.AgentList;
import cn.agentScopeai.domain.agent.model.entity.ListSessions;
import cn.agentScopeai.domain.agent.service.AgentService;
import cn.agentScopeai.domain.agent.service.chatService;
import cn.agentScopeai.types.enums.ResponseCode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Slf4j
public class chatController {

    @Resource
    private chatService chatService;

    @Resource
    private AgentService agentService;

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    // produces = MediaType.TEXT_EVENT_STREAM_VALUE
    // - 如果没有这个配置 （默认情况）：
    //Spring 会把 Flux 里的所有数据攒起来，等流全部结束了，组合成一个完整的 JSON 数组 [{}, {}, {}] ，然后一次性返回给前端。前端只能干等。
    //- 加上了这个配置 ：
    //Spring 就会开启 流式推送模式 。只要 Flux 里产生了一个新的对象，Spring 就会立刻把它转换成标准的 SSE 格式字符串并推给前端。
    public Flux<ChatEventVO> chat(@RequestBody chatRequest chatRequest){
        String sessionId = chatRequest.getSessionId();
        String message = chatRequest.getMessage();
        Integer agentId = chatRequest.getAgentId();
        log.info("agentId:{}",agentId);
        AgentList agentList = agentService.chooseAgent(agentId);
        //chatService.chooseAgent(agentId);
        return chatService.chat(message,sessionId,agentList);
    }

    @PostMapping("/listDetail")
    public Response<List<ListSessions>> listMessageBySessionId(@RequestParam String sessionId){
        List<ListSessions> list = chatService.listMessageBySessionId(sessionId);
        return Response.<List<ListSessions>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .info(ResponseCode.SUCCESS.getInfo())
                .data(list)
                .build();
    }

    @GetMapping("/listSessionKey")
    public Response<List<SessionKeyVO>> listSessionKeys() {
        List<SessionKeyVO> sessionKeys = chatService.listSessionKeys();
        return Response.<List<cn.agentScopeai.api.dto.SessionKeyVO>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .info(ResponseCode.SUCCESS.getInfo())
                .data(sessionKeys)
                .build();
    }

    @DeleteMapping("/deleteSession")
    public Response<String> deleteSession(@RequestParam String sessionId,@RequestParam String userId){
        try {
            chatService.deleteSession(sessionId, userId);
            return Response.<String>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data("删除成功")
                    .build();
        } catch (Exception e) {
            return Response.<String>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .data("删除失败")
                    .build();
        }
    }

}
