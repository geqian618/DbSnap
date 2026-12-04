package com.geqian.dbsnap.entity;

import com.geqian.dbsnap.annotation.NameKey;
import com.geqian.dbsnap.constants.DatabaseTypes;
import com.geqian.document4j.common.annotation.TableField;

/**
 * 列字段信息
 *
 * @author geqian
 * @date 10:45 2023/1/5
 */
@NameKey(DatabaseTypes.SQLSERVER)
public class SqlServerTableStructure extends TableStructure {

    @TableField(value = "长度", order = 7, exclude = true, enums = "null-> ")
    private Long length;

    public void setLength(Long length) {
        this.length = length;
    }

    public Long getLength() {
        return length;
    }
}
