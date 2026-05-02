package org.example.ai_interview.knowledge.infrastructure;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.elasticsearch.client.RestClient;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/*
 * Elasticsearch 向量存储配置。
 *
 * CTO 视角：
 * 业务主库继续使用 MySQL，向量检索交给 Elasticsearch，这是企业系统中非常常见的分层方式。
 */
@Configuration
@EnableConfigurationProperties(KnowledgeRagProperties.class)
public class KnowledgeVectorStoreConfiguration {

    /*
     * Elasticsearch 地址列表。
     *
     * 说明：
     * 支持从配置中读取单个或多个 URI。
     */
    @Value("${spring.elasticsearch.uris:http://127.0.0.1:9200}")
    private String elasticsearchUris;

    /*
     * Elasticsearch 用户名。
     *
     * 说明：
     * 可为空，空时按匿名方式连接。
     */
    @Value("${spring.elasticsearch.username:}")
    private String elasticsearchUsername;

    /*
     * Elasticsearch 密码。
     *
     * 说明：
     * 只有在用户名存在时才会生效。
     */
    @Value("${spring.elasticsearch.password:}")
    private String elasticsearchPassword;

    /*
     * 注册 Elasticsearch VectorStore。
     *
     * @param embeddingModel Embedding 模型
     * @param knowledgeRagProperties RAG 配置
     * @return VectorStore
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.rag", name = "enabled", havingValue = "true")
    public VectorStore knowledgeVectorStore(
            EmbeddingModel embeddingModel,
            KnowledgeRagProperties knowledgeRagProperties
    ) {
        /* 先构造 Elasticsearch RestClient。 */
        RestClient restClient = buildRestClient();

        /* 构造 Elasticsearch VectorStore 配置项。 */
        ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
        options.setIndexName(knowledgeRagProperties.getKnowledgeIndex());
        options.setDimensions(1536);

        /* 返回 Elasticsearch VectorStore。 */
        return ElasticsearchVectorStore.builder(restClient, embeddingModel)
                .options(options)
                .initializeSchema(knowledgeRagProperties.isInitializeSchema())
                .build();
    }

    /*
     * 构造 Elasticsearch 客户端。
     *
     * @return RestClient
     */
    private RestClient buildRestClient() {
        /* 将配置中的 URI 文本拆成 HttpHost 数组。 */
        HttpHost[] hosts = Arrays.stream(elasticsearchUris.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(HttpHost::create)
                .toArray(HttpHost[]::new);

        /* 构造客户端 builder。 */
        org.elasticsearch.client.RestClientBuilder builder = RestClient.builder(hosts);

        /* 如果配置了用户名，则附加 Basic Auth。 */
        if (StringUtils.hasText(elasticsearchUsername)) {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    AuthScope.ANY,
                    new UsernamePasswordCredentials(elasticsearchUsername, elasticsearchPassword)
            );
            builder.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider));
        }

        /* 返回构造好的客户端。 */
        return builder.build();
    }
}
