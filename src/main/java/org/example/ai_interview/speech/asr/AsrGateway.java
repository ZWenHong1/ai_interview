package org.example.ai_interview.speech.asr;

import reactor.core.publisher.Flux;

/*
 * ASR 语音识别网关接口。
 *
 * CTO 视角：
 * 语音识别是独立能力域，支持多种 ASR 供应商（Azure、阿里云、讯飞等）。
 * 接口设计为响应式，支持流式识别。
 */
public interface AsrGateway {

    /*
     * 识别音频流。
     *
     * @param audioStream 音频数据流
     * @param language 语言代码
     * @return 识别结果流
     */
    Flux<String> recognize(Flux<byte[]> audioStream, String language);

    /*
     * 识别音频字节数组。
     *
     * @param audioData 音频数据
     * @param language 语言代码
     * @return 识别结果
     */
    String recognizeSync(byte[] audioData, String language);
}
