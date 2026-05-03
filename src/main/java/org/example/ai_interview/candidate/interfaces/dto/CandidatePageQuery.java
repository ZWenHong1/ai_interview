package org.example.ai_interview.candidate.interfaces.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.ai_interview.common.dto.AdminPageQuery;

/*
 * 候选人分页查询 DTO。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CandidatePageQuery extends AdminPageQuery {

    private String keyword;
    private String status;
}
