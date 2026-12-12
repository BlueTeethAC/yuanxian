-- ----------------------------
-- AI 会话表（按用户隔离）
-- ----------------------------
drop table if exists yx_ai_conversation;
create table yx_ai_conversation (
  conversation_id   bigint          not null auto_increment    comment '会话主键',
  conversation_name varchar(100)    default ''                 comment '会话名称',
  user_id           bigint          not null                   comment '所属用户',
  config_id         bigint          default null               comment '使用的 AI 配置',
  model_name        varchar(100)    default ''                 comment '使用的模型名称',
  create_time       datetime                                   comment '创建时间',
  update_time       datetime                                   comment '更新时间（最近一次对话时间）',
  remark            varchar(500)    default null               comment '备注',
  primary key (conversation_id),
  key idx_ai_conversation_user (user_id, update_time)
) engine=innodb auto_increment=100 comment = 'AI 会话表';

-- ----------------------------
-- AI 会话消息表
-- ----------------------------
drop table if exists yx_ai_message;
create table yx_ai_message (
  message_id        bigint          not null auto_increment    comment '消息主键',
  conversation_id   bigint          not null                   comment '所属会话',
  role              varchar(20)     not null                   comment '角色（user提问 assistant回答）',
  content           longtext                                   comment '消息内容',
  create_time       datetime                                   comment '创建时间',
  primary key (message_id),
  key idx_ai_message_conversation (conversation_id, message_id)
) engine=innodb auto_increment=100 comment = 'AI 会话消息表';
