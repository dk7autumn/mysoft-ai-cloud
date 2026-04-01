package com.mysoft.ai.platform.module.app.service.impl;


import com.mysoft.ai.platform.module.app.dao.api.QuickQuestionDao;
import com.mysoft.ai.platform.module.app.dao.entity.QuickQuestionEntity;
import com.mysoft.ai.platform.module.app.domain.convert.QuickQuestionConvert;
import com.mysoft.ai.platform.module.app.domain.model.QuickQuestionModel;
import com.mysoft.ai.platform.module.app.domain.vo.QuickQuestionVO;
import com.mysoft.ai.platform.module.app.service.api.QuickQuestionService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.exception.WebApiException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * QuickQuestionSerivceImpl.
 *
 * @author wgq
 * @since 2026/1/28 14:05
 */
@Slf4j
@Service
@AllArgsConstructor
public class QuickQuestionSerivceImpl implements QuickQuestionService {

    private final QuickQuestionDao quickQuestionDao;

    @Override
    public Boolean save(QuickQuestionVO quickQuestionVO) {
        try {
            String question = quickQuestionVO.getQuestion();
            String appCode = quickQuestionVO.getAppCode();

            Assert.notBlank(question, "问题 不能为空");
            Assert.notBlank(appCode, "应用编码 不能为空");

            QuickQuestionEntity entity = QuickQuestionConvert.INSTANCE.toEntity(quickQuestionVO);

            Long id = entity.getId();
            if (null != id) {
                QuickQuestionEntity oldEntity = quickQuestionDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
            }
            quickQuestionDao.save(entity);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public Boolean deleteById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            QuickQuestionEntity app = quickQuestionDao.selectById(id);
            if (null != app) {
                quickQuestionDao.deleteById(app.getId());
            }
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public QuickQuestionModel getById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            QuickQuestionEntity app = quickQuestionDao.selectById(id);
            return QuickQuestionConvert.INSTANCE.toModel(app);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public List<QuickQuestionModel> getListByCode(String appCode) {
        try {
            Assert.notBlank(appCode, "appCode 不能为空");
            List<QuickQuestionEntity> list = quickQuestionDao.selectAllByCode(appCode);
            return list.stream().map(QuickQuestionConvert.INSTANCE::toModel).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public PageObject<QuickQuestionModel> getPage(QuickQuestionVO vo) {
        try {
            String appCode = ObjectUtils.getOrNull(vo.getAppCode());
            Page<QuickQuestionEntity> pageResult = quickQuestionDao.selectPage(
                    appCode,
                    vo.getPage());
            List<QuickQuestionEntity> content = pageResult.getContent();

            List<QuickQuestionModel> result = content.stream()
                    .map(QuickQuestionConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());

            return PageObject.<QuickQuestionModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }
}
