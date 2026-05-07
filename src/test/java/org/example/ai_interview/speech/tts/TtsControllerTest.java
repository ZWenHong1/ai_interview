package org.example.ai_interview.speech.tts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Flux;

import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class TtsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TtsApplicationService ttsApplicationService;

    @Test
    void synthesize_shouldReturnAudio() throws Exception {
        given(ttsApplicationService.synthesize(anyString(), anyString()))
                .willReturn(Flux.just(new byte[]{1, 2, 3}));

        mockMvc.perform(post("/api/v1/speech/tts/synthesize")
                        .param("text", "你好")
                        .param("voiceId", "alloy"))
                .andExpect(status().isOk());
    }
}
