package cn.agentScopeai.trigger.http;


import cn.agentScopeai.api.dto.LoginVO;
import cn.agentScopeai.api.dto.LoginReq;
import cn.agentScopeai.api.response.Response;
import cn.agentScopeai.domain.Login.model.entity.UserEntity;
import cn.agentScopeai.domain.Login.service.LoginService;
import cn.agentScopeai.types.common.JwtUtils;
import cn.agentScopeai.types.common.UserContext;
import cn.agentScopeai.types.enums.ResponseCode;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException; // Add this import
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api")
public class LoginController {

    @Resource
    private LoginService loginService;

    @Resource
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public Response<LoginVO> login(@RequestBody LoginReq loginReq) {
        String userPhone = loginReq.getUserPhone();
        String password = loginReq.getPassword();
        UserEntity userEntity = loginService.login(userPhone, password);
        if (userEntity != null) {
            String token = jwtUtils.generateToken(userEntity.getUserPhone());
            LoginVO loginVO = LoginVO.builder()
                    .token(token)
                    .userPhone(userEntity.getUserPhone())
                    .userName(userEntity.getUserName())
                    .userUrl(userEntity.getUserUrl())
                    .build();
            return Response.<LoginVO>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(loginVO)
                    .build();
        } else {
            return Response.<LoginVO>builder()
                    .code(ResponseCode.LOGIN_FAILED.getCode())
                    .info(ResponseCode.LOGIN_FAILED.getInfo())
                    .build();
        }
    }

    @PostMapping("/register")
    public Response<String> register(@RequestBody LoginReq loginReq) {
        String userPhone = loginReq.getUserPhone();
        String password = loginReq.getPassword();
        try {
            loginService.register(userPhone, password);
            return Response.<String>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data("注册成功")
                    .build();
        } catch (DataIntegrityViolationException e) {
            log.error("注册失败：用户 {} 已存在", userPhone, e);
            return Response.<String>builder()
                    .code(ResponseCode.USER_ALREADY_EXISTS.getCode())
                    .info(ResponseCode.USER_ALREADY_EXISTS.getInfo())
                    .data("用户已存在")
                    .build();
        }
    }

    @PostMapping("/logout")
    public Response<Void> logout(HttpServletRequest request) {
        String token = extractBearerToken(request);
        if (token != null && jwtUtils.isValid(token)) {
            String userPhone = jwtUtils.getUserPhone(token);
            jwtUtils.invalidateToken(token);
            log.info("用户 {} 退出登录", userPhone);
        }
        UserContext.clear();
        return Response.<Void>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .info(ResponseCode.SUCCESS.getInfo())
                .build();
    }

    private String extractBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        return token.isEmpty() ? null : token;
    }

}
