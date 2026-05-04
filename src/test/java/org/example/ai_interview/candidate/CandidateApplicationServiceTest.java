package org.example.ai_interview.candidate;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.candidate.application.CandidateApplicationService;
import org.example.ai_interview.candidate.domain.CandidateEntity;
import org.example.ai_interview.candidate.infrastructure.mapper.CandidateMapper;
import org.example.ai_interview.candidate.interfaces.dto.CandidatePageQuery;
import org.example.ai_interview.candidate.interfaces.dto.CandidateUpsertRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateApplicationServiceTest {

    @Mock
    private CandidateMapper candidateMapper;

    @InjectMocks
    private CandidateApplicationService candidateApplicationService;

    private CandidateEntity testCandidate;

    @BeforeEach
    void setUp() {
        testCandidate = new CandidateEntity();
        testCandidate.setId(1L);
        testCandidate.setExternalId("candidate-001");
        testCandidate.setDisplayName("张三");
        testCandidate.setEmail("zhangsan@example.com");
        testCandidate.setRole("CANDIDATE");
        testCandidate.setStatus("ACTIVE");
        testCandidate.setCreatedAt(LocalDateTime.now());
        testCandidate.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void listCandidates_Success() {
        CandidatePageQuery query = new CandidatePageQuery();
        query.setPage(1);
        query.setPageSize(10);

        Page<CandidateEntity> page = new Page<>(1, 10);
        page.setRecords(List.of(testCandidate));
        page.setTotal(1);

        when(candidateMapper.selectPage(any(Page.class), any())).thenReturn(page);

        PageResponse<CandidateEntity> result = candidateApplicationService.listCandidates(query);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }

    @Test
    void getCandidate_Success() {
        when(candidateMapper.selectById(eq(1L))).thenReturn(testCandidate);

        CandidateEntity result = candidateApplicationService.getCandidate(1L);

        assertNotNull(result);
        assertEquals("candidate-001", result.getExternalId());
        assertEquals("张三", result.getDisplayName());
    }

    @Test
    void getCandidate_NotFound() {
        when(candidateMapper.selectById(eq(999L))).thenReturn(null);

        assertThrows(BusinessException.class, () -> candidateApplicationService.getCandidate(999L));
    }

    @Test
    void createCandidate_Success() {
        when(candidateMapper.selectCount(any())).thenReturn(0L);
        when(candidateMapper.insert(any(CandidateEntity.class))).thenReturn(1);

        CandidateUpsertRequest request = new CandidateUpsertRequest();
        request.setExternalId("candidate-002");
        request.setDisplayName("李四");
        request.setEmail("lisi@example.com");

        CandidateEntity result = candidateApplicationService.createCandidate(request);

        assertNotNull(result);
        assertEquals("candidate-002", result.getExternalId());
        assertEquals("CANDIDATE", result.getRole());
        assertEquals("ACTIVE", result.getStatus());
    }

    @Test
    void createCandidate_Duplicate() {
        when(candidateMapper.selectCount(any())).thenReturn(1L);

        CandidateUpsertRequest request = new CandidateUpsertRequest();
        request.setExternalId("candidate-001");
        request.setDisplayName("张三");

        assertThrows(BusinessException.class, () -> candidateApplicationService.createCandidate(request));
    }

    @Test
    void updateCandidate_Success() {
        when(candidateMapper.selectById(eq(1L))).thenReturn(testCandidate);
        when(candidateMapper.updateById(any(CandidateEntity.class))).thenReturn(1);

        CandidateUpsertRequest request = new CandidateUpsertRequest();
        request.setDisplayName("张三丰");

        CandidateEntity result = candidateApplicationService.updateCandidate(1L, request);

        assertNotNull(result);
        assertEquals("张三丰", result.getDisplayName());
    }

    @Test
    void deleteCandidate_Success() {
        when(candidateMapper.selectById(eq(1L))).thenReturn(testCandidate);
        when(candidateMapper.updateById(any(CandidateEntity.class))).thenReturn(1);

        assertDoesNotThrow(() -> candidateApplicationService.deleteCandidate(1L));
        verify(candidateMapper).updateById(any(CandidateEntity.class));
    }

    @Test
    void updateCandidateStatus_Success() {
        when(candidateMapper.selectById(eq(1L))).thenReturn(testCandidate);
        when(candidateMapper.updateById(any(CandidateEntity.class))).thenReturn(1);

        assertDoesNotThrow(() -> candidateApplicationService.updateCandidateStatus(List.of(1L), "INACTIVE"));
        verify(candidateMapper).updateById(any(CandidateEntity.class));
    }
}
