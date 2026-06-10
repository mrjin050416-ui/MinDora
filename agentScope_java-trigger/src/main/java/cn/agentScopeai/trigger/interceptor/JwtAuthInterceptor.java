package cn.agentScopeai.trigger.interceptor;

import cn.agentScopeai.api.response.Response;
import cn.agentScopeai.types.common.JwtUtils;
import cn.agentScopeai.types.common.UserContext;
import cn.agentScopeai.types.enums.ResponseCode;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String GUEST_ID = "X-Guest-Id";

    @Resource
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader(AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            String guestUserId = request.getHeader(GUEST_ID);
            if (guestUserId != null && !guestUserId.trim().isEmpty()) {
                UserContext.setUserId(guestUserId.trim());
                return true;
            }
            writeUnauthorized(response);
            return false;
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty() || !jwtUtils.isValid(token)) {
            writeUnauthorized(response);
            return false;
        }

        UserContext.setUserId(jwtUtils.getUserPhone(token));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        Response<Void> result = Response.<Void>builder()
                .code(ResponseCode.AUTH_FAILED.getCode())
                .info(ResponseCode.AUTH_FAILED.getInfo())
                .build();
        response.getWriter().write(JSON.toJSONString(result));
    }
}
