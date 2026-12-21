package cn.hengshu.hrm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 上下文加载测试：能启动就说明 MyBatis-Plus、H2、拦截器等装配没有问题。
 */
@SpringBootTest
@ActiveProfiles("demo")
class HrmApplicationTests {

    @Test
    void contextLoads() {
    }
}