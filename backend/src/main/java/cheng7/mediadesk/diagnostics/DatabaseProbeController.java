package cheng7.mediadesk.diagnostics;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仅在 local 环境探测 MyBatis 到数据库的最小查询链路；不验证业务表、迁移或事务约束。
 * 当前本地安全链允许匿名访问，结果只返回常量查询值，不暴露连接配置。
 */
@RestController
@Profile("local")
public class DatabaseProbeController {
    private final DatabaseProbeMapper mapper;

    public DatabaseProbeController(DatabaseProbeMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 执行 SELECT 1 确认查询链路可用；数据库异常直接传播，不伪装成成功的探测结果。
     *
     * @return 查询成功时包含 result=1 的响应体
     */
    @GetMapping("/api/dev/database")
    public Map<String, Integer> checkDatabase() {
        int selectOneResult = mapper.selectOne();
        return Map.of("result", selectOneResult);
    }
}
