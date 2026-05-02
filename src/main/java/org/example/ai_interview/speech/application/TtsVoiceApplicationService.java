package org.example.ai_interview.speech.application;

import org.example.ai_interview.speech.infrastructure.TtsVoiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/*
 * TTS 音色应用服务。
 *
 * CTO 视角：
 * 语音能力是独立能力域，TTS 音色目录不应该和面试会话、题库或模型配置耦合。
 */
@Service
public class TtsVoiceApplicationService {

    /*
     * 音色仓储。
     *
     * 说明：
     * 当前从 MySQL 读取音色目录。
     */
    private final TtsVoiceRepository ttsVoiceRepository;

    /*
     * 构造音色应用服务。
     *
     * @param ttsVoiceRepository 音色仓储
     */
    public TtsVoiceApplicationService(TtsVoiceRepository ttsVoiceRepository) {
        /* 保存仓储依赖。 */
        this.ttsVoiceRepository = ttsVoiceRepository;
    }

    /*
     * 查询 TTS 音色列表。
     *
     * @return 音色列表
     */
    public List<Map<String, Object>> listVoices() {
        /* 直接从 MySQL 读取启用音色目录。 */
        return ttsVoiceRepository.findEnabledVoices();
    }
}
