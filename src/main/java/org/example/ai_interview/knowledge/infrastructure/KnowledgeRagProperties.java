package org.example.ai_interview.knowledge.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * RAG 配置属性。
 */
@ConfigurationProperties(prefix = "app.rag")
public class KnowledgeRagProperties {
    private boolean enabled;
    private String knowledgeIndex;
    private boolean initializeSchema;
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getKnowledgeIndex() { return knowledgeIndex; }
    public void setKnowledgeIndex(String knowledgeIndex) { this.knowledgeIndex = knowledgeIndex; }
    public boolean isInitializeSchema() { return initializeSchema; }
    public void setInitializeSchema(boolean initializeSchema) { this.initializeSchema = initializeSchema; }
}
