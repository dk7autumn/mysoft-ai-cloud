package com.mysoft.ai.platform.module.dataset.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.platform.base.PlatformBaseService;
import com.mysoft.ai.platform.module.dataset.dao.api.DataSetDao;
import com.mysoft.ai.platform.module.dataset.dao.entity.DataSetEntity;
import com.mysoft.ai.platform.module.dataset.domain.convert.DataSetConvert;
import com.mysoft.ai.platform.module.dataset.domain.model.DataSetModel;
import com.mysoft.ai.platform.module.dataset.domain.vo.DataSetVO;
import com.mysoft.ai.platform.module.dataset.service.api.DataSetService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class DataSetServiceImpl extends PlatformBaseService implements DataSetService {

    private final DataSetDao dataSetDao;

    @Override
    public PageObject<DataSetModel> getPage(DataSetVO vo) {
        try {
            String name = ObjectUtils.getOrNull(vo.getName());
            Page<DataSetEntity> pageResult = dataSetDao.selectPage(
                    name,
                    vo.getPage());
            List<DataSetEntity> content = pageResult.getContent();

            List<DataSetModel> result = content.stream()
                    .map(DataSetConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());

            return PageObject.<DataSetModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public DataSetModel getInfoById(Long id) {
        try {
            Assert.notNull(id, "id is null");

            DataSetEntity entity = dataSetDao.selectById(id);
            return DataSetConvert.INSTANCE.toModel(entity);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean save(DataSetVO vo) {
        try {
            String name = vo.getName();
            String querySql = vo.getQuerySql();

            Assert.notBlank(name, "数据集名称不能为空");
            Assert.notBlank(querySql, "querySql不能为空");

            DataSetEntity entity = DataSetConvert.INSTANCE.toEntity(vo);
            Long id = entity.getId();
            if (null != id) {
                DataSetEntity oldEntity = dataSetDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
            }
            DataSetEntity saveEntity = dataSetDao.save(entity);
            Long dataSourceId = saveEntity.getId();

            // 测试数据源执行 ，执行成功才能保持。
            // 参数暂时传null，后面需修改
            this.getDymaicQueryService().dynamicQuery(dataSourceId, querySql, null);

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean delete(Long id) {
        try {
            Assert.notNull(id, "id is null");

            DataSetEntity entity = dataSetDao.selectById(id);
            if (null == entity) {
                throw new PlatformException("不存在记录");
            }
            dataSetDao.deleteById(id);

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public JSONObject executeQueryTest(Long dataSetId, Map<String, Object> params) {
        try {
            Assert.notNull(dataSetId, "dataSetId不能为空");

            DataSetEntity entity = dataSetDao.selectById(dataSetId);
            Long dataSourceId = entity.getDataSourceId();
            String querySql = entity.getQuerySql();
            List<Map<String, Object>> maps = this.getDymaicQueryService().dynamicQuery(dataSourceId, querySql, params);
            JSONObject page = new JSONObject();
            page.put("total", maps.size());
            List<Map<String, Object>> topData = new ArrayList<>();
            if (maps != null && !maps.isEmpty()) {
                int endIndex = Math.min(maps.size(), 100);
                topData = maps.subList(0, endIndex);
            }
            page.put("data", topData);
            return page;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> executeQuery(Long dataSetId, Map<String, Object> params) {
        try {
            Assert.notNull(dataSetId, "dataSetId不能为空");

            DataSetEntity entity = dataSetDao.selectById(dataSetId);
            Long dataSourceId = entity.getDataSourceId();
            String querySql = entity.getQuerySql();

            return this.getDymaicQueryService().dynamicQuery(dataSourceId, querySql, params);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public List<DataSetModel> getListAll() {
        List<DataSetEntity> dataSetEntities = dataSetDao.selectAll();
        if (!ObjectUtils.isEmpty(dataSetEntities)) {
            return dataSetEntities.stream().map(DataSetConvert.INSTANCE::toModel).collect(Collectors.toList());
        }
        return List.of();
    }

}
