package org.example.ai_interview.speech.interfaces;

import org.example.ai_interview.speech.application.TtsVoiceApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class TtsVoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TtsVoiceApplicationService ttsVoiceApplicationService;

    @Test
    void listVoices_shouldReturnVoiceList() throws Exception {
        given(ttsVoiceApplicationService.listVoices())
                .willReturn(List.of(Map.of("voiceCode", "zh-CN-female-001", "voiceName", "中文女声")));

        mockMvc.perform(get("/api/v1/speech/tts-voices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
