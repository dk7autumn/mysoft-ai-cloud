CREATE TABLE `ai_data_source`
(
    `id`             bigint                                                        NOT NULL COMMENT '主键',
    `create_user_id` bigint                                                        NULL DEFAULT NULL COMMENT '创建人id',
    `create_date`    datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `modify_user_id` bigint                                                        NULL DEFAULT NULL COMMENT '修改人id',
    `modify_date`    datetime                                                      NULL DEFAULT NULL COMMENT '修改时间',
    `delete_mark`    int                                                           NULL DEFAULT NULL COMMENT '删除标记',
    `enabled_mark`   int                                                           NULL DEFAULT NULL COMMENT '启用标记',
    `rule_user_id`   bigint                                                        NULL DEFAULT NULL COMMENT '权限所属人员id',
    `name`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '名称',
    `type`           varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NULL DEFAULT NULL COMMENT '类型',
    `username`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NULL DEFAULT NULL COMMENT '用户名',
    `password`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NULL DEFAULT NULL COMMENT '密码',
    `url`            varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '连接地址',
    `driver_class`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '驱动类',
    `remarks`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '数据源配置表'
  ROW_FORMAT = DYNAMIC;

CREATE TABLE `ai_data_set`
(
    `id`             bigint                                                        NOT NULL COMMENT '主键',
    `create_user_id` bigint                                                        NULL DEFAULT NULL COMMENT '创建人id',
    `create_date`    datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `modify_user_id` bigint                                                        NULL DEFAULT NULL COMMENT '修改人id',
    `modify_date`    datetime                                                      NULL DEFAULT NULL COMMENT '修改时间',
    `delete_mark`    int                                                           NULL DEFAULT NULL COMMENT '删除标记',
    `enabled_mark`   int                                                           NULL DEFAULT NULL COMMENT '启用标记',
    `rule_user_id`   bigint                                                        NULL DEFAULT NULL COMMENT '权限所属人员id',
    `data_source_id` bigint                                                        NULL DEFAULT NULL COMMENT '数据源id',
    `name`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '名称',
    `query_sql`      text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci         NULL COMMENT '查询sql',
    `remarks`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '数据集配置表'
  ROW_FORMAT = DYNAMIC;
