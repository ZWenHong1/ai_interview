package org.example.ai_interview.knowledge.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.elasticsearch.ElasticsearchRestClientHealthIndicator;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;

/*
 * Elasticsearch 健康检查条件测试。
 *
 * CTO 视角：
 * 当 RAG 明确关闭时，系统不应该因为健康探针去连接 Elasticsearch 而制造噪音或误报。
 */
@SpringBootTest(properties = {
        "app.rag.enabled=false"
})
class ElasticsearchHealthConditionalTest {

    /*
     * Spring 应用上下文。
     *
     * 说明：
     * 用于检查 Elasticsearch 健康检查 Bean 是否被注册。
     */
    @Autowired
    private ApplicationContext applicationContext;

    /*
     * RAG 关闭时不应该注册 Elasticsearch 健康检查器。
     */
    @Test
    void shouldNotRegisterElasticsearchHealthIndicatorWhenRagDisabled() {
        /* 断言 Elasticsearch 健康检查 Bean 未被装配。 */
        assertFalse(applicationContext.getBeansOfType(ElasticsearchRestClientHealthIndicator.class).size() > 0);
    }
}
