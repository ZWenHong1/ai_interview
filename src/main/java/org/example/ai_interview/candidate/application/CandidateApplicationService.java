package org.example.ai_interview.candidate.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.candidate.domain.CandidateEntity;
import org.example.ai_interview.candidate.infrastructure.mapper.CandidateMapper;
import org.example.ai_interview.candidate.interfaces.dto.CandidatePageQuery;
import org.example.ai_interview.candidate.interfaces.dto.CandidateUpsertRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/*
 * 候选人应用服务。
 *
 * CTO 视角：
 * 候选人管理是面试系统的入口，负责候选人信息的完整生命周期管理。
 */
@Service
public class CandidateApplicationService {

    private final CandidateMapper candidateMapper;

    public CandidateApplicationService(CandidateMapper candidateMapper) {
        this.candidateMapper = candidateMapper;
    }

    /*
     * 分页查询候选人。
     *
     * @param query 分页查询参数
     * @return 分页结果
     */
    public PageResponse<CandidateEntity> listCandidates(CandidatePageQuery query) {
        Page<CandidateEntity> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<CandidateEntity> wrapper = new LambdaQueryWrapper<CandidateEntity>()
                .eq(CandidateEntity::getRole, "CANDIDATE");

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(CandidateEntity::getDisplayName, query.getKeyword())
                    .or().like(CandidateEntity::getEmail, query.getKeyword())
                    .or().like(CandidateEntity::getExternalId, query.getKeyword())
            );
        }

        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(CandidateEntity::getStatus, query.getStatus());
        }

        wrapper.orderByDesc(CandidateEntity::getCreatedAt);

        Page<CandidateEntity> result = candidateMapper.selectPage(page, wrapper);

        PageResponse<CandidateEntity> response = new PageResponse<>();
        response.setPage(result.getCurrent());
        response.setPageSize(result.getSize());
        response.setTotal(result.getTotal());
        response.setItems(result.getRecords());
        return response;
    }

    /*
     * 查询单个候选人。
     *
     * @param id 候选人 ID
     * @return 候选人信息
     */
    public CandidateEntity getCandidate(Long id) {
        CandidateEntity candidate = candidateMapper.selectById(id);
        if (candidate == null || !"CANDIDATE".equals(candidate.getRole())) {
            throw new BusinessException("CANDIDATE_NOT_FOUND", "候选人不存在", HttpStatus.NOT_FOUND);
        }
        return candidate;
    }

    /*
     * 创建候选人。
     *
     * @param request 创建请求
     * @return 创建后的候选人
     */
    public CandidateEntity createCandidate(CandidateUpsertRequest request) {
        LambdaQueryWrapper<CandidateEntity> wrapper = new LambdaQueryWrapper<CandidateEntity>()
                .eq(CandidateEntity::getExternalId, request.getExternalId())
                .eq(CandidateEntity::getRole, "CANDIDATE");
        if (candidateMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("CANDIDATE_EXISTS", "候选人已存在", HttpStatus.CONFLICT);
        }

        CandidateEntity candidate = new CandidateEntity();
        candidate.setExternalId(request.getExternalId());
        candidate.setDisplayName(request.getDisplayName());
        candidate.setEmail(request.getEmail());
        candidate.setPhone(request.getPhone());
        candidate.setResumeUrl(request.getResumeUrl());
        candidate.setRole("CANDIDATE");
        candidate.setStatus("ACTIVE");
        candidate.setOrganizationId(request.getOrganizationId());
        candidate.setCreatedAt(LocalDateTime.now());
        candidate.setUpdatedAt(LocalDateTime.now());

        candidateMapper.insert(candidate);
        return candidate;
    }

    /*
     * 更新候选人。
     *
     * @param id 候选人 ID
     * @param request 更新请求
     * @return 更新后的候选人
     */
    public CandidateEntity updateCandidate(Long id, CandidateUpsertRequest request) {
        CandidateEntity candidate = getCandidate(id);

        if (StringUtils.hasText(request.getDisplayName())) {
            candidate.setDisplayName(request.getDisplayName());
        }
        if (request.getEmail() != null) {
            candidate.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            candidate.setPhone(request.getPhone());
        }
        if (request.getResumeUrl() != null) {
            candidate.setResumeUrl(request.getResumeUrl());
        }
        if (request.getOrganizationId() != null) {
            candidate.setOrganizationId(request.getOrganizationId());
        }
        candidate.setUpdatedAt(LocalDateTime.now());

        candidateMapper.updateById(candidate);
        return candidate;
    }

    /*
     * 删除候选人。
     *
     * @param id 候选人 ID
     */
    public void deleteCandidate(Long id) {
        CandidateEntity candidate = getCandidate(id);
        candidate.setStatus("DELETED");
        candidate.setUpdatedAt(LocalDateTime.now());
        candidateMapper.updateById(candidate);
    }

    /*
     * 批量删除候选人。
     *
     * @param ids 候选人 ID 列表
     */
    public void deleteCandidates(java.util.List<Long> ids) {
        for (Long id : ids) {
            deleteCandidate(id);
        }
    }

    /*
     * 更新候选人状态。
     *
     * @param ids 候选人 ID 列表
     * @param status 目标状态
     */
    public void updateCandidateStatus(java.util.List<Long> ids, String status) {
        for (Long id : ids) {
            CandidateEntity candidate = getCandidate(id);
            candidate.setStatus(status);
            candidate.setUpdatedAt(LocalDateTime.now());
            candidateMapper.updateById(candidate);
        }
    }
}
