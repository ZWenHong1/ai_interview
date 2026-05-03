package org.example.ai_interview.speech.tts;

import reactor.core.publisher.Flux;

/*
 * TTS 语音合成网关接口。
 *
 * CTO 视角：
 * 语音合成是独立能力域，支持多种 TTS 供应商（Azure、阿里云、讯飞等）。
 * 接口设计为响应式，支持流式返回音频数据。
 */
public interface TtsGateway {

    /*
     * 合成语音。
     *
     * @param text 文本内容
     * @param voiceId 音色 ID
     * @return 音频数据流
     */
    Flux<byte[]> synthesize(String text, String voiceId);

    /*
     * 合成语音（带 SSML）。
     *
     * @param ssml SSML 标记
     * @param voiceId 音色 ID
     * @return 音频数据流
     */
    Flux<byte[]> synthesizeWithSsml(String ssml, String voiceId);
}
