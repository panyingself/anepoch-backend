package com.keeay.anepoch.backend.commons.context;

/**
 * 登录用户上下文（线程级）
 * <p>后续接入统一鉴权拦截器后，在请求进入时 setUser、结束时 clear。</p>
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> CONTEXT = new ThreadLocal<>();

    private UserContext() {
    }

    public static LoginUser getUser() {
        LoginUser loginUser = CONTEXT.get();
        if (loginUser == null) {
            // RBAC 管理面尚未接入鉴权前的兜底用户，避免审计字段为空
            loginUser = new LoginUser();
            loginUser.setUserCode("admin");
            loginUser.setUserName("admin");
            return loginUser;
        }
        return loginUser;
    }

    public static void setUser(LoginUser loginUser) {
        CONTEXT.set(loginUser);
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
