package com.canxiusi.libretranslate.sdk.model;

/**
 * 健康检查响应对象
 *
 * <p>LibreTranslate 健康检查接口的返回结果</p>
 *
 * <p>示例：</p>
 * <pre>{@code
 * HealthResponse health = client.getHealth();
 * if ("ok".equalsIgnoreCase(health.getStatus())) {
 *     System.out.println("服务正常");
 * } else {
 *     System.out.println("服务异常");
 * }
 * }</pre>
 */
public class HealthResponse {

    /**
     * 健康状态
     *
     * <p>可能的值：</p>
     * <ul>
     *   <li>ok - 服务正常</li>
     *   <li>其他值 - 服务异常</li>
     * </ul>
     */
    private String status;

    public HealthResponse() {
    }

    /**
     * 获取健康状态
     *
     * @return 健康状态，正常时返回 "ok"
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置健康状态
     *
     * @param status 健康状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "HealthResponse{" +
            "status='" + status + '\'' +
            '}';
    }
}
