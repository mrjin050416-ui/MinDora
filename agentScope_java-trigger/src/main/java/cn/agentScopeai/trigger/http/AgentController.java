package cn.agentScopeai.trigger.http;

import cn.agentScopeai.api.dto.AgentReq;
import cn.agentScopeai.api.response.Response;
import cn.agentScopeai.domain.agent.model.entity.AgentEntity;
import cn.agentScopeai.domain.agent.service.AgentService;
import cn.agentScopeai.types.enums.ResponseCode;
import jakarta.annotation.Resource;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Slf4j
public class AgentController {

    @Resource
    private AgentService agentService;

    @GetMapping("/agengList")
    public Response<List<AgentEntity>> getAgent(@RequestParam String userId) {
        List<AgentEntity> agentList = agentService.getAgentList(userId);
        return Response.<List<AgentEntity>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .info(ResponseCode.SUCCESS.getInfo())
                .data(agentList)
                .build();
    }

    @PostMapping("/add")
    public Response<String> addAgent(@RequestBody AgentReq agentReq) {
        try {
            agentService.saveAgent(agentReq);
            return Response.<String>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data("添加成功")
                    .build();
        } catch (IllegalArgumentException e) {
            log.warn("添加智能体参数错误: {}", e.getMessage());
            return Response.<String>builder()
                    .code(ResponseCode.ILLEGAL_PARAMETER.getCode())
                    .info(e.getMessage())
                    .data("添加失败")
                    .build();
        }
    }

    @PostMapping("/delete")
    public Response<String> deleteAgent(@RequestParam Integer agentId) {
        try {
            agentService.deleteAgentById(agentId);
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
