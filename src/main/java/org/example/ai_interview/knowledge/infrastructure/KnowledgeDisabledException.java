package org.example.ai_interview.knowledge.infrastructure;

/*
 * RAG 未启用异常。
 */
public class KnowledgeDisabledException extends RuntimeException {
    public KnowledgeDisabledException(String message) {
        super(message);
    }
}
