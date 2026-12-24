-- 种子数据：让页面一打开就有东西看（全部虚构，不涉及任何真实人员与单位）
-- 每次启动都会重建（spring.sql.init.mode=always），改完重启即可

-- 职工底数：6 人，其中 1 人已退休（用来测"资格校验"，BR-11）
insert into staff (staff_no, name, org_id, org_name, id_no, phone, emp_status, created_at) values
('Y001', '张建国', 3, '第一基层工会', '530102198001010011', '13800000001', 'ACTIVE',  now()),
('Y002', '李秀兰', 3, '第一基层工会', '530102198205020022', '13800000002', 'ACTIVE',  now()),
('Y003', '王国庆', 3, '第一基层工会', '530102197903030033', '13800000003', 'ACTIVE',  now()),
('Y004', '陈小梅', 3, '第一基层工会', '530102199004040044', '13800000004', 'ACTIVE',  now()),
('Y005', '赵永强', 3, '第一基层工会', '530102198812120055', '13800000005', 'ACTIVE',  now()),
('Y006', '周文华', 3, '第一基层工会', '530102196810100066', '13800000006', 'RETIRED', now());

-- 计划：市总工会 2026 年度，已生效（ACTIVE），总名额 20
insert into plan (org_id, org_name, name, plan_year, total_quota, valid_from, valid_to, status, remark, created_by, created_at, updated_at) values
(1, '市总工会', '2026年度职工疗休养计划', 2026, 20, '2026-01-01', '2026-12-31', 'ACTIVE', '种子数据，可直接用来练批次', 'zhangsan', now(), now());

-- 批次先不预置：批次列表为空，正好用来测"空态"（T3-5）
