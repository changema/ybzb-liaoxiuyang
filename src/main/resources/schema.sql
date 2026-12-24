-- ============================================================
-- 工会疗休养管理系统 · 第一季（团体活动主链路）最小表结构
-- 适用：H2（MySQL 模式）/ MySQL 8
-- 说明：状态字段一律存英文枚举，中文含义写在下面的注释里
-- 依据：《工会疗休养管理系统-需求规格说明书 V1.2》3.1 / 3.5.1 / 3.5.3 / 3.6
-- ============================================================

drop table if exists trip_order;
drop table if exists roster;
drop table if exists batch_approval;
drop table if exists batch;
drop table if exists plan;
drop table if exists staff;

-- 1. 疗休养计划（BR-03/04：草稿→生效→归档；同工会同年度名称唯一；生效不可删）
create table plan (
  id           bigint auto_increment primary key,
  org_id       bigint       not null,
  org_name     varchar(100) not null,
  name         varchar(100) not null,
  plan_year    int          not null,
  total_quota  int          not null,
  valid_from   date         not null,
  valid_to     date         not null,
  status       varchar(20)  not null default 'DRAFT',
  remark       varchar(500),
  created_by   varchar(50)  not null,
  created_at   datetime     not null,
  updated_at   datetime     not null,
  constraint uk_plan_name unique (org_id, plan_year, name)
);

-- 2. 批次（BR-05/06/35：挂生效计划、名额合计不超计划总额度、活动类型与疗养类型在批次上）
-- status: DRAFT 草稿 / PENDING 待审批 / REJECTED 已驳回 / ROSTER 名单确认中
--         / FINAL 已终审 / PENDING_TRAVEL 待出行 / CANCELLED 已取消 / COMPLETED 已完成
-- activity_type: GROUP 团体活动 / SELF 个人自主（本季只做 GROUP）
-- care_type: TRADITIONAL 传统批次疗养 / SHORT 短期疗养 / MICRO 微休养
create table batch (
  id                 bigint auto_increment primary key,
  plan_id            bigint       not null,
  org_id             bigint       not null,
  name               varchar(100) not null,
  activity_type      varchar(20)  not null,
  care_type          varchar(20)  not null,
  quota              int          not null,
  travel_start       date         not null,
  travel_end         date         not null,
  status             varchar(30)  not null default 'DRAFT',
  applicant          varchar(50)  not null,
  submit_round       int          not null default 0,
  last_reject_reason varchar(300),
  created_at         datetime     not null,
  updated_at         datetime     not null
);

-- 3. 批次审批记录（BR-01/08：发起人≠审批人；每轮一条，历史保留；驳回意见必填 ≤300）
-- action: APPROVE 通过 / REJECT 驳回
create table batch_approval (
  id         bigint auto_increment primary key,
  batch_id   bigint       not null,
  round      int          not null,
  submitter  varchar(50)  not null,
  submit_at  datetime     not null,
  approver   varchar(50),
  action     varchar(20),
  opinion    varchar(300),
  approve_at datetime
);

-- 4. 职工底数（只读，本季用本地表模拟"组织会员服务"的同步结果，BR-11）
-- emp_status: ACTIVE 在职 / RETIRED 退休
create table staff (
  id         bigint auto_increment primary key,
  staff_no   varchar(30)  not null,
  name       varchar(50)  not null,
  org_id     bigint       not null,
  org_name   varchar(100),
  id_no      varchar(30),
  phone      varchar(20),
  emp_status varchar(20)  not null default 'ACTIVE',
  created_at datetime     not null
);

-- 5. 参疗名单（BR-11/12/13：资格校验、同批次不重复、名额上限；工作人员与家属不占名额）
-- person_type: PARTICIPANT 参疗人员 / STAFF 工作人员 / FAMILY 随行家属
-- source: MANUAL 指定 / IMPORT 导入
create table roster (
  id          bigint auto_increment primary key,
  batch_id    bigint      not null,
  staff_id    bigint      not null,
  person_type varchar(20) not null default 'PARTICIPANT',
  source      varchar(20) not null default 'MANUAL',
  created_by  varchar(50) not null,
  created_at  datetime    not null,
  constraint uk_roster unique (batch_id, staff_id)
);

-- 6. 团体订单（BR-20/44：1 批次 1 单，人数=参疗人数，存名单快照；回执只记录收到）
-- status: PENDING_CONFIRM 待确认 / PENDING_TRAVEL 待出行 / REJECTED 已拒绝 / CANCELLED 已取消 / COMPLETED 已完成
-- receipt_status: NONE 不适用 / WAITING 待回执 / RECEIVED 已回执
create table trip_order (
  id              bigint auto_increment primary key,
  order_no        varchar(40)  not null,
  batch_id        bigint       not null,
  headcount       int          not null,
  roster_snapshot text         not null,
  status          varchar(20)  not null,
  receipt_status  varchar(20)  not null default 'NONE',
  created_at      datetime     not null
);
