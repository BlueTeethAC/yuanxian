-- ----------------------------
-- AI 模型配置表
-- ----------------------------
drop table if exists yx_ai_config;
create table yx_ai_config (
  config_id         int(5)          not null auto_increment    comment '配置主键',
  config_name       varchar(100)    default ''                 comment '配置名称',
  api_url           varchar(255)    default ''                 comment 'API 地址（兼容 OpenAI 接口的服务地址）',
  api_key           varchar(500)    default ''                 comment '请求口令（API Key）',
  model_name        varchar(100)    default ''                 comment '模型名称',
  is_default        char(1)         default 'N'                comment '是否默认（Y是 N否）',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (config_id)
) engine=innodb auto_increment=100 comment = 'AI 模型配置表';

-- ----------------------------
-- 菜单：系统工具 -> AI 配置
-- ----------------------------
insert into yx_menu values('1100', 'AI 配置', '3', '1', 'aiConfig', 'tool/aiConfig/index', '', 1, 0, 'C', '0', '0', 'tool:aiConfig:list', 'code', 'admin', sysdate(), '', null, 'AI 模型配置菜单');

insert into yx_menu values('1101', 'AI 配置查询', '1100', '1', '#', '', '', 1, 0, 'F', '0', '0', 'tool:aiConfig:query',  '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1102', 'AI 配置新增', '1100', '2', '#', '', '', 1, 0, 'F', '0', '0', 'tool:aiConfig:add',    '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1103', 'AI 配置修改', '1100', '3', '#', '', '', 1, 0, 'F', '0', '0', 'tool:aiConfig:edit',   '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1104', 'AI 配置删除', '1100', '4', '#', '', '', 1, 0, 'F', '0', '0', 'tool:aiConfig:remove', '#', 'admin', sysdate(), '', null, '');
insert into yx_menu values('1105', 'AI 对话', '1100', '5', '#', '', '', 1, 0, 'F', '0', '0', 'tool:ai:chat',        '#', 'admin', sysdate(), '', null, '');
