package org.example.ai_interview.question.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.question.domain.QuestionTagEntity;
import org.example.ai_interview.question.infrastructure.mapper.QuestionTagMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/*
 * 题目标签应用服务。
 *
 * CTO 视角：
 * 标签管理支持 CRUD 和按分组筛选，用于题库运营和技能画像分析。
 */
@Service
public class QuestionTagApplicationService {

    private final QuestionTagMapper questionTagMapper;

    public QuestionTagApplicationService(QuestionTagMapper questionTagMapper) {
        this.questionTagMapper = questionTagMapper;
    }

    /*
     * 分页查询标签。
     */
    public PageResponse<QuestionTagEntity> listTags(int page, int pageSize, String tagGroup) {
        Page<QuestionTagEntity> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<QuestionTagEntity> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(tagGroup)) {
            wrapper.eq(QuestionTagEntity::getTagGroup, tagGroup);
        }
        wrapper.orderByAsc(QuestionTagEntity::getTagGroup, QuestionTagEntity::getTagName);

        Page<QuestionTagEntity> result = questionTagMapper.selectPage(pageParam, wrapper);

        PageResponse<QuestionTagEntity> response = new PageResponse<>();
        response.setPage(result.getCurrent());
        response.setPageSize(result.getSize());
        response.setTotal(result.getTotal());
        response.setItems(result.getRecords());
        return response;
    }

    /*
     * 查询所有标签（不分页）。
     */
    public List<QuestionTagEntity> listAllTags() {
        return questionTagMapper.selectList(new LambdaQueryWrapper<QuestionTagEntity>()
                .orderByAsc(QuestionTagEntity::getTagGroup, QuestionTagEntity::getTagName));
    }

    /*
     * 查询单个标签。
     */
    public QuestionTagEntity getTag(Long id) {
        QuestionTagEntity tag = questionTagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("QUESTION_TAG_NOT_FOUND", "题目标签不存在", HttpStatus.NOT_FOUND);
        }
        return tag;
    }

    /*
     * 创建标签。
     */
    public QuestionTagEntity createTag(QuestionTagEntity tag) {
        LambdaQueryWrapper<QuestionTagEntity> wrapper = new LambdaQueryWrapper<QuestionTagEntity>()
                .eq(QuestionTagEntity::getTagCode, tag.getTagCode());
        if (questionTagMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("QUESTION_TAG_EXISTS", "标签编码已存在", HttpStatus.CONFLICT);
        }
        tag.setCreatedAt(LocalDateTime.now());
        questionTagMapper.insert(tag);
        return tag;
    }

    /*
     * 更新标签。
     */
    public QuestionTagEntity updateTag(Long id, QuestionTagEntity update) {
        QuestionTagEntity existing = getTag(id);
        if (StringUtils.hasText(update.getTagName())) {
            existing.setTagName(update.getTagName());
        }
        if (StringUtils.hasText(update.getTagGroup())) {
            existing.setTagGroup(update.getTagGroup());
        }
        questionTagMapper.updateById(existing);
        return existing;
    }

    /*
     * 删除标签。
     */
    public void deleteTag(Long id) {
        getTag(id);
        questionTagMapper.deleteById(id);
    }
}
