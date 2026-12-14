-- ----------------------------
-- 向量模型配置表（与对话配置分开：向量不面向用户）
-- ----------------------------
drop table if exists yx_ai_embedding_config;
create table yx_ai_embedding_config (
  config_id         int(5)          not null auto_increment    comment '配置主键',
  config_name       varchar(100)    default ''                 comment '配置名称',
  api_url           varchar(255)    default ''                 comment 'API 地址（兼容 OpenAI 接口的服务地址）',
  api_key           varchar(500)    default ''                 comment '请求口令（API Key）',
  model_name        varchar(100)    default ''                 comment '模型名称',
  dimension         int(5)          default null               comment '向量维度（空表示用模型默认）',
  is_default        char(1)         default 'N'                comment '是否默认（Y是 N否）',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (config_id)
) engine=innodb auto_increment=100 comment = '向量模型配置表';

-- ----------------------------
-- 菜单：系统工具 -> 向量配置
-- ----------------------------
insert into yx_menu values('1110', '向量配置', '3', '2', 'embeddingConfig', 'tool/embeddingConfig/index', '', 1, 0, 'C', '0', '0', 'tool:embeddingConfig:list', 'code', 'admin', sysdate(), '', null, '向量模型配置菜单');

insert into yx_menu values('1111', '向量配置查询', '1110', '1', '#', '', '', 1, 0, 'F', '0', '0', 'tool:embeddingConfig:query',  '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1112', '向量配置新增', '1110', '2', '#', '', '', 1, 0, 'F', '0', '0', 'tool:embeddingConfig:add',    '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1113', '向量配置修改', '1110', '3', '#', '', '', 1, 0, 'F', '0', '0', 'tool:embeddingConfig:edit',   '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1114', '向量配置删除', '1110', '4', '#', '', '', 1, 0, 'F', '0', '0', 'tool:embeddingConfig:remove', '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1115', '向量配置测试', '1110', '5', '#', '', '', 1, 0, 'F', '0', '0', 'tool:embeddingConfig:test',  '#', 'admin', sysdate(), '', null, '');
