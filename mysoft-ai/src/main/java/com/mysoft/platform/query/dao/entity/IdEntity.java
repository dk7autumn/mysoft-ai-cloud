package com.mysoft.platform.query.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 数据库id定义类
 */
@Getter
@Setter
public abstract class IdEntity implements Serializable {

    // 雪花算法ID作为主键
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;

    public static void setEntityProperty(IdEntity target, IdEntity source) {
        if (null == source) {
            return;
        }
        target.setId(source.getId());
    }

}
