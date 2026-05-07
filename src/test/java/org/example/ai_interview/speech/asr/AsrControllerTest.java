package org.example.ai_interview.speech.asr;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AsrControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AsrApplicationService asrApplicationService;

    @Test
    void recognize_shouldReturnTranscription() throws Exception {
        given(asrApplicationService.recognizeSync(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString()))
                .willReturn("候选人回答了关于慢查询排查的问题");

        MockMultipartFile file = new MockMultipartFile(
                "file", "audio.wav", "audio/wav", "test".getBytes());

        mockMvc.perform(multipart("/api/v1/speech/asr/recognize").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
