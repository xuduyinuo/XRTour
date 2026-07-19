CREATE DATABASE IF NOT EXISTS xrtour DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE xrtour;

CREATE TABLE IF NOT EXISTS xrt_user (
  id BIGINT PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(255) NOT NULL,
  nickname VARCHAR(64) DEFAULT NULL,
  avatar VARCHAR(500) DEFAULT NULL,
  phone VARCHAR(32) DEFAULT NULL,
  email VARCHAR(128) DEFAULT NULL,
  role VARCHAR(32) NOT NULL DEFAULT 'USER',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '0 disabled, 1 enabled',
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_role (role),
  KEY idx_user_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS xrt_category (
  id BIGINT PRIMARY KEY,
  name VARCHAR(64) NOT NULL,
  code VARCHAR(64) DEFAULT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(255) DEFAULT NULL,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_category_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

CREATE TABLE IF NOT EXISTS xrt_resource_type (
  id BIGINT PRIMARY KEY,
  name VARCHAR(64) NOT NULL,
  code VARCHAR(64) NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(255) DEFAULT NULL,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_resource_type_code (code),
  KEY idx_resource_type_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文旅资源类型表';

CREATE TABLE IF NOT EXISTS xrt_tour_resource (
  id BIGINT PRIMARY KEY,
  name VARCHAR(128) NOT NULL,
  category_id BIGINT NOT NULL,
  resource_type VARCHAR(32) NOT NULL COMMENT 'SCENIC_SPOT or CULTURAL_STORY',
  summary VARCHAR(500) DEFAULT NULL,
  detail TEXT,
  cover_image VARCHAR(500) DEFAULT NULL,
  image_urls TEXT DEFAULT NULL,
  address VARCHAR(255) DEFAULT NULL,
  longitude VARCHAR(64) DEFAULT NULL,
  latitude VARCHAR(64) DEFAULT NULL,
  recommend_season VARCHAR(128) DEFAULT NULL,
  suitable_crowd VARCHAR(128) DEFAULT NULL,
  cultural_tags VARCHAR(255) DEFAULT NULL,
  view_count BIGINT NOT NULL DEFAULT 0,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_resource_category (category_id),
  KEY idx_resource_type (resource_type),
  KEY idx_resource_status_deleted (status, deleted),
  KEY idx_resource_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文旅资源表';

CREATE TABLE IF NOT EXISTS xrt_scenic_spot (
  id BIGINT PRIMARY KEY,
  resource_id BIGINT DEFAULT NULL,
  name VARCHAR(128) NOT NULL,
  category_id BIGINT NOT NULL,
  summary VARCHAR(500) DEFAULT NULL,
  detail TEXT,
  cover_image VARCHAR(500) DEFAULT NULL,
  address VARCHAR(255) DEFAULT NULL,
  longitude VARCHAR(64) DEFAULT NULL,
  latitude VARCHAR(64) DEFAULT NULL,
  recommend_season VARCHAR(128) DEFAULT NULL,
  suitable_crowd VARCHAR(128) DEFAULT NULL,
  cultural_tags VARCHAR(255) DEFAULT NULL,
  view_count BIGINT NOT NULL DEFAULT 0,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_spot_category (category_id),
  KEY idx_spot_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

CREATE TABLE IF NOT EXISTS xrt_cultural_story (
  id BIGINT PRIMARY KEY,
  resource_id BIGINT DEFAULT NULL,
  name VARCHAR(128) NOT NULL,
  category_id BIGINT NOT NULL,
  summary VARCHAR(500) DEFAULT NULL,
  detail TEXT,
  cover_image VARCHAR(500) DEFAULT NULL,
  address VARCHAR(255) DEFAULT NULL,
  longitude VARCHAR(64) DEFAULT NULL,
  latitude VARCHAR(64) DEFAULT NULL,
  recommend_season VARCHAR(128) DEFAULT NULL,
  suitable_crowd VARCHAR(128) DEFAULT NULL,
  cultural_tags VARCHAR(255) DEFAULT NULL,
  view_count BIGINT NOT NULL DEFAULT 0,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_story_category (category_id),
  KEY idx_story_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文化故事表';

CREATE TABLE IF NOT EXISTS xrt_tour_route (
  id BIGINT PRIMARY KEY,
  name VARCHAR(128) NOT NULL,
  theme VARCHAR(128) DEFAULT NULL,
  summary VARCHAR(500) DEFAULT NULL,
  detail TEXT,
  cover_image VARCHAR(500) DEFAULT NULL,
  duration VARCHAR(128) DEFAULT NULL,
  suitable_crowd VARCHAR(128) DEFAULT NULL,
  recommend_season VARCHAR(128) DEFAULT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_route_status_deleted (status, deleted),
  KEY idx_route_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅游路线表';

CREATE TABLE IF NOT EXISTS xrt_route_resource (
  id BIGINT PRIMARY KEY,
  route_id BIGINT NOT NULL,
  resource_id BIGINT NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_route_resource_route (route_id, deleted),
  KEY idx_route_resource_resource (resource_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路线资源关联表';

CREATE TABLE IF NOT EXISTS xrt_carousel (
  id BIGINT PRIMARY KEY,
  title VARCHAR(128) NOT NULL,
  subtitle VARCHAR(255) DEFAULT NULL,
  image_url VARCHAR(500) NOT NULL,
  link_type VARCHAR(32) NOT NULL DEFAULT 'RESOURCE' COMMENT 'RESOURCE, ROUTE, URL',
  link_id BIGINT DEFAULT NULL,
  link_url VARCHAR(500) DEFAULT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_carousel_status_deleted (status, deleted),
  KEY idx_carousel_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图表';

CREATE TABLE IF NOT EXISTS xrt_notice (
  id BIGINT PRIMARY KEY,
  title VARCHAR(128) NOT NULL,
  content VARCHAR(500) NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_notice_status_deleted (status, deleted),
  KEY idx_notice_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页通知表';

CREATE TABLE IF NOT EXISTS xrt_upload_file (
  id BIGINT PRIMARY KEY,
  url VARCHAR(700) NOT NULL,
  object_key VARCHAR(500) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'TEMP',
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_upload_file_url (url),
  KEY idx_upload_file_status_time (status, create_time),
  KEY idx_upload_file_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上传文件生命周期表';

CREATE TABLE IF NOT EXISTS xrt_knowledge_item (
  id BIGINT PRIMARY KEY,
  title VARCHAR(128) NOT NULL,
  resource_id BIGINT DEFAULT NULL,
  category_id BIGINT DEFAULT NULL,
  item_type VARCHAR(64) DEFAULT NULL,
  summary VARCHAR(500) DEFAULT NULL,
  content TEXT,
  cultural_meaning TEXT,
  tourism_value TEXT,
  tags VARCHAR(500) DEFAULT NULL,
  source_name VARCHAR(128) DEFAULT NULL,
  source_url VARCHAR(500) DEFAULT NULL,
  source_note VARCHAR(500) DEFAULT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_knowledge_resource (resource_id),
  KEY idx_knowledge_category (category_id),
  KEY idx_knowledge_status_deleted (status, deleted),
  KEY idx_knowledge_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文旅数字化知识条目表';

CREATE TABLE IF NOT EXISTS xrt_knowledge_relation (
  id BIGINT PRIMARY KEY,
  source_item_id BIGINT NOT NULL,
  target_item_id BIGINT NOT NULL,
  relation_type VARCHAR(64) NOT NULL DEFAULT 'RELATED',
  relation_label VARCHAR(64) DEFAULT NULL,
  description VARCHAR(500) DEFAULT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_knowledge_relation_source (source_item_id, deleted),
  KEY idx_knowledge_relation_target (target_item_id, deleted),
  KEY idx_knowledge_relation_status (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文旅知识图谱关系表';

CREATE TABLE IF NOT EXISTS xrt_knowledge_embedding (
  id BIGINT PRIMARY KEY,
  item_id BIGINT NOT NULL,
  chunk_text TEXT NOT NULL,
  embedding_json MEDIUMTEXT NOT NULL,
  embedding_model VARCHAR(128) DEFAULT NULL,
  content_hash VARCHAR(64) DEFAULT NULL,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_knowledge_embedding_item (item_id, deleted),
  KEY idx_knowledge_embedding_hash (content_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库向量分块表';

CREATE TABLE IF NOT EXISTS xrt_ai_chat_log (
  id BIGINT PRIMARY KEY,
  session_id VARCHAR(128) DEFAULT NULL,
  question VARCHAR(800) NOT NULL,
  answer TEXT,
  matched_item_ids VARCHAR(500) DEFAULT NULL,
  source_snapshot TEXT,
  ip VARCHAR(64) DEFAULT NULL,
  user_id BIGINT DEFAULT NULL,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_ai_chat_session (session_id),
  KEY idx_ai_chat_user (user_id, create_time),
  KEY idx_ai_chat_time (create_time),
  KEY idx_ai_chat_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI文旅问答日志表';

INSERT INTO xrt_user (id, username, password, nickname, role, status, create_time, update_time, deleted)
VALUES
  (1001, 'admin', '$2b$12$gRJVlGn5w0XSDs/zzvkrEuIuTE4uXP.SJUZ1J8VV04Y1ripWkUDD.', '系统管理员', 'ADMIN', 1, NOW(), NOW(), 0),
  (1002, 'user', '$2b$12$gRJVlGn5w0XSDs/zzvkrEuIuTE4uXP.SJUZ1J8VV04Y1ripWkUDD.', '普通用户', 'USER', 1, NOW(), NOW(), 0),
  (1003, 'guide01', '$2b$12$gRJVlGn5w0XSDs/zzvkrEuIuTE4uXP.SJUZ1J8VV04Y1ripWkUDD.', '研学讲解员', 'USER', 1, NOW(), NOW(), 0),
  (1004, 'planner01', '$2b$12$gRJVlGn5w0XSDs/zzvkrEuIuTE4uXP.SJUZ1J8VV04Y1ripWkUDD.', '线路策划员', 'USER', 1, NOW(), NOW(), 0),
  (1005, 'visitor01', '$2b$12$gRJVlGn5w0XSDs/zzvkrEuIuTE4uXP.SJUZ1J8VV04Y1ripWkUDD.', '体验游客', 'USER', 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), role = VALUES(role), status = VALUES(status), update_time = VALUES(update_time);

INSERT INTO xrt_category (id, name, code, sort, status, remark, create_time, update_time, deleted)
VALUES
  (2001, '自然景观', 'nature', 10, 1, '山水、海岛、地质公园等', NOW(), NOW(), 0),
  (2002, '民族文化', 'culture', 20, 1, '民族团结故事与非遗文化', NOW(), NOW(), 0),
  (2003, '红色文旅', 'red-tourism', 30, 1, '红色文化和研学资源', NOW(), NOW(), 0),
  (2004, '乡村休闲', 'rural-leisure', 40, 1, '乡村民宿、采摘体验和田园游', NOW(), NOW(), 0),
  (2005, '非遗体验', 'intangible-heritage', 50, 1, '手作工坊、民俗技艺和传统节庆', NOW(), NOW(), 0),
  (2006, '研学教育', 'study-tour', 60, 1, '面向学校和亲子家庭的研学资源', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), code = VALUES(code), sort = VALUES(sort), status = VALUES(status), remark = VALUES(remark), update_time = VALUES(update_time);

INSERT INTO xrt_resource_type (id, name, code, sort, status, remark, create_time, update_time, deleted)
VALUES
  (2101, '景点', 'SCENIC_SPOT', 10, 1, '景区、景点、自然与人文游览资源', NOW(), NOW(), 0),
  (2102, '民族团结故事', 'CULTURAL_STORY', 20, 1, '民族团结、文化传承、人物故事等内容资源', NOW(), NOW(), 0),
  (2103, '研学基地', 'STUDY_BASE', 30, 1, '自然教育、红色教育和劳动教育实践点', NOW(), NOW(), 0),
  (2104, '非遗体验', 'HERITAGE_EXPERIENCE', 40, 1, '可预约体验的非遗技艺和民俗活动', NOW(), NOW(), 0),
  (2105, '乡村服务', 'RURAL_SERVICE', 50, 1, '民宿、驿站、农家餐饮和游客服务点', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), sort = VALUES(sort), status = VALUES(status), remark = VALUES(remark), update_time = VALUES(update_time);

INSERT INTO xrt_tour_resource (id, name, category_id, resource_type, summary, detail, cover_image, image_urls, address, longitude, latitude, recommend_season, suitable_crowd, cultural_tags, view_count, sort, status, create_time, update_time, deleted)
VALUES
  (3001, '仙人洞镇山水秘境', 2001, 'SCENIC_SPOT', '山水相依的生态旅游资源，适合周末休闲与研学。', '这里保留自然山水风貌，林谷、溪流和村落连成完整的慢游空间，可作为仙人洞镇精品路线的核心景点。', 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee', 'https://images.unsplash.com/photo-1501785888041-af3ef285b470,https://images.unsplash.com/photo-1441974231531-c6227db76b6e', '辽宁省大连市庄河市仙人洞镇', '122.997000', '39.895000', '春季、夏季、秋季', '家庭游客、研学团队', '山水,生态,研学', 1280, 150, 1, NOW(), NOW(), 0),
  (3002, '民族团结共建故事', 2002, 'CULTURAL_STORY', '记录多民族交流交往交融的文化故事。', '以社区共建、节庆互访和志愿服务为线索，展示多民族居民在生产生活中相互帮助、共同发展的真实故事。', 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac', 'https://images.unsplash.com/photo-1511632765486-a01980e01a18,https://images.unsplash.com/photo-1529156069898-49953e39b3ac', '辽宁省大连市庄河市', '122.970000', '39.700000', '全年', '学生、文化游客', '民族团结,文化传承', 960, 145, 1, NOW(), NOW(), 0),
  (3003, '天门山森林步道', 2001, 'SCENIC_SPOT', '穿行林海和山脊的生态步道，适合轻徒步和自然观察。', '步道沿线设置观景台、植物解说牌和休息点，可组织森林课堂、亲子徒步和摄影采风活动。', 'https://images.unsplash.com/photo-1448375240586-882707db888b', 'https://images.unsplash.com/photo-1425913397330-cf8af2ff40a1,https://images.unsplash.com/photo-1448375240586-882707db888b', '辽宁省大连市庄河市仙人洞镇天门山片区', '123.012000', '39.902000', '5月-10月', '徒步爱好者、亲子家庭', '森林,徒步,自然教育', 875, 140, 1, NOW(), NOW(), 0),
  (3004, '冰峪沟溪谷观景点', 2001, 'SCENIC_SPOT', '溪谷、奇石与绿荫结合的清凉游览点。', '游客可沿亲水栈道观赏溪流地貌，在夏季避暑游和生态摄影路线中承担重要节点功能。', 'https://images.unsplash.com/photo-1433086966358-54859d0ed716', 'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429,https://images.unsplash.com/photo-1433086966358-54859d0ed716', '辽宁省大连市庄河市北部山区', '122.936000', '40.019000', '夏季、秋季', '避暑游客、摄影游客', '溪谷,亲水,避暑', 734, 135, 1, NOW(), NOW(), 0),
  (3005, '石城山红色记忆点', 2003, 'STUDY_BASE', '面向研学团队的红色文化讲述点。', '通过旧址参观、主题讲解和情景课堂，帮助学生理解地方革命历史和家国情怀。', 'https://images.unsplash.com/photo-1544531585-9847b68c8c86', 'https://images.unsplash.com/photo-1519681393784-d120267933ba,https://images.unsplash.com/photo-1544531585-9847b68c8c86', '辽宁省大连市庄河市石城山周边', '122.895000', '39.812000', '全年', '中小学生、党员学习团队', '红色文化,研学,历史', 688, 130, 1, NOW(), NOW(), 0),
  (3006, '仙人洞满族剪纸工坊', 2005, 'HERITAGE_EXPERIENCE', '展示满族剪纸纹样与手作体验的非遗工坊。', '工坊提供基础纹样讲解、亲手剪纸和作品带走服务，适合半日非遗体验和学校美育课程。', 'https://images.unsplash.com/photo-1452860606245-08befc0ff44b', 'https://images.unsplash.com/photo-1452860606245-08befc0ff44b,https://images.unsplash.com/photo-1513364776144-60967b0f800f', '辽宁省大连市庄河市仙人洞镇文化站', '122.982000', '39.884000', '全年', '亲子家庭、学生团队', '非遗,剪纸,满族文化', 552, 125, 1, NOW(), NOW(), 0),
  (3007, '山里人家民宿集群', 2004, 'RURAL_SERVICE', '依托山村院落改造的乡村民宿服务区。', '民宿集群提供住宿、农家餐和夜间观星活动，可承接周末休闲、团建和深度游住宿需求。', 'https://images.unsplash.com/photo-1505693416388-ac5ce068fe85', 'https://images.unsplash.com/photo-1505693416388-ac5ce068fe85,https://images.unsplash.com/photo-1510798831971-661eb04b3739', '辽宁省大连市庄河市仙人洞镇英那河畔', '122.965000', '39.873000', '春季、夏季、秋季、冬季', '家庭游客、自驾游客', '民宿,乡村休闲,观星', 641, 120, 1, NOW(), NOW(), 0),
  (3008, '英那河湿地观鸟点', 2001, 'SCENIC_SPOT', '适合晨间观鸟和湿地科普的自然观察点。', '沿岸设有观鸟平台和科普牌，可开展候鸟识别、水生态观察和轻量研学活动。', 'https://images.unsplash.com/photo-1506744038136-46273834b3fb', 'https://images.unsplash.com/photo-1506744038136-46273834b3fb,https://images.unsplash.com/photo-1500534314209-a25ddb2bd429', '辽宁省大连市庄河市英那河流域', '122.930000', '39.760000', '春季、秋季', '自然爱好者、研学团队', '湿地,观鸟,生态科普', 489, 115, 1, NOW(), NOW(), 0),
  (3009, '黑岛海岸日出点', 2001, 'SCENIC_SPOT', '面向摄影和滨海休闲游客的海岸观景点。', '清晨可观日出，白天可结合海岸漫步、海鲜餐饮和海洋文化讲解形成半日游产品。', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e,https://images.unsplash.com/photo-1493558103817-58b2924bce98', '辽宁省大连市庄河市黑岛镇海岸线', '123.394000', '39.548000', '夏季、秋季', '摄影游客、自驾游客', '海岸,日出,摄影', 812, 110, 1, NOW(), NOW(), 0),
  (3010, '庄河大骨鸡农事体验园', 2004, 'RURAL_SERVICE', '结合地方农产品认知、采摘和农事课堂的体验园。', '体验园设置养殖科普、农产品展示和简餐服务，适合劳动教育、亲子体验和乡村消费场景。', 'https://images.unsplash.com/photo-1500937386664-56d1dfef3854', 'https://images.unsplash.com/photo-1500937386664-56d1dfef3854,https://images.unsplash.com/photo-1464226184884-fa280b87c399', '辽宁省大连市庄河市乡村示范园区', '122.914000', '39.680000', '春季、秋季', '亲子家庭、研学团队', '农事,劳动教育,乡村', 366, 105, 1, NOW(), NOW(), 0),
  (3011, '满族婚俗展示馆', 2005, 'HERITAGE_EXPERIENCE', '以服饰、礼仪和音乐展示满族婚俗文化。', '展示馆通过实物陈列、互动换装和讲解活动，让游客了解地方民俗礼仪和文化传承。', 'https://images.unsplash.com/photo-1519741497674-611481863552', 'https://images.unsplash.com/photo-1519741497674-611481863552,https://images.unsplash.com/photo-1492684223066-81342ee5ff30', '辽宁省大连市庄河市仙人洞镇民俗馆', '122.978000', '39.889000', '全年', '文化游客、研学团队', '满族婚俗,民俗,展示馆', 433, 100, 1, NOW(), NOW(), 0),
  (3012, '山水课堂研学营地', 2006, 'STUDY_BASE', '面向中小学生的自然与人文综合研学营地。', '营地整合生态观察、非遗手作、团队任务和安全课程，可作为一日或两日研学活动的集合点。', 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee', 'https://images.unsplash.com/photo-1523580846011-d3a5bc25702b,https://images.unsplash.com/photo-1497633762265-9d179a990aa6', '辽宁省大连市庄河市仙人洞镇研学基地', '122.990000', '39.891000', '春季、夏季、秋季', '中小学生、亲子家庭', '研学营地,自然课堂,团队活动', 579, 95, 1, NOW(), NOW(), 0),
  (3013, '仙人洞民俗节庆广场', 2002, 'CULTURAL_STORY', '承载节庆表演、集市和社区活动的民俗空间。', '广场常用于民歌展演、特色集市和节庆仪式，是观察地方公共文化生活的重要窗口。', 'https://images.unsplash.com/photo-1492684223066-81342ee5ff30', 'https://images.unsplash.com/photo-1492684223066-81342ee5ff30,https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3', '辽宁省大连市庄河市仙人洞镇中心区', '122.985000', '39.886000', '节庆期间、全年周末', '文化游客、社区游客', '民俗节庆,集市,公共文化', 458, 90, 1, NOW(), NOW(), 0),
  (3014, '云盘谷露营地', 2004, 'RURAL_SERVICE', '山谷草地露营与星空观赏服务点。', '露营地提供帐篷营位、简餐补给和夜间安全巡护，可与森林步道、观星活动组合成周末路线。', 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4', 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4,https://images.unsplash.com/photo-1478131143081-80f7f84ca84d', '辽宁省大连市庄河市仙人洞镇山谷片区', '123.021000', '39.907000', '夏季、秋季', '露营游客、团建团队', '露营,星空,山谷', 512, 85, 1, NOW(), NOW(), 0),
  (3015, '乡土记忆口述史馆', 2002, 'CULTURAL_STORY', '收集村民口述史、老照片和生产生活物件的文化展示点。', '口述史馆以地方人物、村庄变迁和民族交往故事为主线，适合慢游参观和访谈式研学。', 'https://images.unsplash.com/photo-1518998053901-5348d3961a04', 'https://images.unsplash.com/photo-1518998053901-5348d3961a04,https://images.unsplash.com/photo-1524995997946-a1c2e315a42f', '辽宁省大连市庄河市仙人洞镇老街', '122.976000', '39.881000', '全年', '文化游客、研学团队', '口述史,乡土记忆,村庄变迁', 397, 80, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), category_id = VALUES(category_id), resource_type = VALUES(resource_type), summary = VALUES(summary), detail = VALUES(detail), cover_image = VALUES(cover_image), image_urls = VALUES(image_urls), address = VALUES(address), longitude = VALUES(longitude), latitude = VALUES(latitude), recommend_season = VALUES(recommend_season), suitable_crowd = VALUES(suitable_crowd), cultural_tags = VALUES(cultural_tags), sort = VALUES(sort), status = VALUES(status), update_time = VALUES(update_time);

INSERT INTO xrt_tour_route (id, name, theme, summary, detail, cover_image, duration, suitable_crowd, recommend_season, sort, status, create_time, update_time, deleted)
VALUES
  (4001, '山水文化一日游', '生态研学', '串联自然景观与民族文化内容的一日游线路。', '上午游览山水秘境，下午参观文化展示点并了解民族团结故事。', 'https://images.unsplash.com/photo-1469474968028-56623f02e42e', '1天', '家庭游客、研学团队', '春季、夏季、秋季', 160, 1, NOW(), NOW(), 0),
  (4002, '森林溪谷轻徒步', '自然康养', '连接森林步道、溪谷观景和山谷露营的周末轻户外路线。', '路线强度适中，适合自驾游客和亲子家庭，用一天时间完成徒步、亲水和晚间露营体验。', 'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429', '1-2天', '亲子家庭、徒步爱好者', '5月-10月', 150, 1, NOW(), NOW(), 0),
  (4003, '民族文化非遗体验线', '民俗体验', '围绕民族团结故事、剪纸工坊、婚俗展示和节庆广场的文化体验路线。', '适合文化游客和学校团队，通过听故事、看展陈、做手作和逛集市理解地方民俗。', 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac', '1天', '文化游客、学生团队', '全年', 140, 1, NOW(), NOW(), 0),
  (4004, '红色研学半日线', '红色教育', '以红色记忆点和山水课堂为核心的研学路线。', '路线包含主题讲解、分组任务和学习反馈环节，适合学校、机关和社会团体开展主题教育。', 'https://images.unsplash.com/photo-1544531585-9847b68c8c86', '半天', '中小学生、党员学习团队', '全年', 130, 1, NOW(), NOW(), 0),
  (4005, '乡村慢生活两日游', '乡村度假', '整合民宿、农事体验、湿地观鸟和口述史馆的慢游产品。', '第一天体验农事和乡村晚餐，第二天晨间观鸟并参观乡土记忆展示，适合周末小长假。', 'https://images.unsplash.com/photo-1510798831971-661eb04b3739', '2天1晚', '家庭游客、自驾游客', '春季、秋季', 120, 1, NOW(), NOW(), 0),
  (4006, '滨海山水摄影线', '摄影采风', '从黑岛海岸日出到仙人洞山水与民俗空间的摄影采风路线。', '路线覆盖海岸、山谷、村落和节庆场景，可为摄影协会、短视频创作者和自由行游客提供素材。', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e', '1天', '摄影游客、自驾游客', '夏季、秋季', 110, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), theme = VALUES(theme), summary = VALUES(summary), detail = VALUES(detail), cover_image = VALUES(cover_image), duration = VALUES(duration), suitable_crowd = VALUES(suitable_crowd), recommend_season = VALUES(recommend_season), sort = VALUES(sort), status = VALUES(status), update_time = VALUES(update_time);

INSERT INTO xrt_route_resource (id, route_id, resource_id, sort, create_time, update_time, deleted)
VALUES
  (5001, 4001, 3001, 1, NOW(), NOW(), 0),
  (5002, 4001, 3002, 2, NOW(), NOW(), 0),
  (5003, 4001, 3012, 3, NOW(), NOW(), 0),
  (5004, 4001, 3013, 4, NOW(), NOW(), 0),
  (5005, 4002, 3003, 1, NOW(), NOW(), 0),
  (5006, 4002, 3004, 2, NOW(), NOW(), 0),
  (5007, 4002, 3014, 3, NOW(), NOW(), 0),
  (5008, 4002, 3007, 4, NOW(), NOW(), 0),
  (5009, 4003, 3002, 1, NOW(), NOW(), 0),
  (5010, 4003, 3006, 2, NOW(), NOW(), 0),
  (5011, 4003, 3011, 3, NOW(), NOW(), 0),
  (5012, 4003, 3013, 4, NOW(), NOW(), 0),
  (5013, 4004, 3005, 1, NOW(), NOW(), 0),
  (5014, 4004, 3012, 2, NOW(), NOW(), 0),
  (5015, 4004, 3015, 3, NOW(), NOW(), 0),
  (5016, 4005, 3007, 1, NOW(), NOW(), 0),
  (5017, 4005, 3010, 2, NOW(), NOW(), 0),
  (5018, 4005, 3008, 3, NOW(), NOW(), 0),
  (5019, 4005, 3015, 4, NOW(), NOW(), 0),
  (5020, 4006, 3009, 1, NOW(), NOW(), 0),
  (5021, 4006, 3001, 2, NOW(), NOW(), 0),
  (5022, 4006, 3004, 3, NOW(), NOW(), 0),
  (5023, 4006, 3013, 4, NOW(), NOW(), 0),
  (5024, 4006, 3014, 5, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE route_id = VALUES(route_id), resource_id = VALUES(resource_id), sort = VALUES(sort), update_time = VALUES(update_time);

INSERT INTO xrt_carousel (id, title, subtitle, image_url, link_type, link_id, link_url, sort, status, create_time, update_time, deleted)
VALUES
  (6001, '仙人洞镇山水秘境', '山水相依的生态旅游资源，适合周末休闲与研学。', 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee', 'RESOURCE', 3001, NULL, 50, 1, NOW(), NOW(), 0),
  (6002, '森林溪谷轻徒步', '走进林海溪谷，把自然课堂搬到山水之间。', 'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429', 'ROUTE', 4002, NULL, 40, 1, NOW(), NOW(), 0),
  (6003, '民族文化非遗体验线', '听故事、做手作、看民俗，体验地方文化脉络。', 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac', 'ROUTE', 4003, NULL, 30, 1, NOW(), NOW(), 0),
  (6004, '乡村慢生活两日游', '住进山里人家，体验农事、湿地和乡土记忆。', 'https://images.unsplash.com/photo-1510798831971-661eb04b3739', 'ROUTE', 4005, NULL, 20, 1, NOW(), NOW(), 0),
  (6005, '黑岛海岸日出点', '从一场海上日出开启滨海山水摄影之旅。', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e', 'RESOURCE', 3009, NULL, 10, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE title = VALUES(title), subtitle = VALUES(subtitle), image_url = VALUES(image_url), link_type = VALUES(link_type), link_id = VALUES(link_id), link_url = VALUES(link_url), sort = VALUES(sort), status = VALUES(status), update_time = VALUES(update_time);

INSERT INTO xrt_notice (id, title, content, sort, status, create_time, update_time, deleted)
VALUES
  (7001, '平台通知', '文旅资源数据持续更新中，欢迎浏览最新景点、民族团结故事与精品旅游路线。', 50, 1, NOW(), NOW(), 0),
  (7002, '暑期研学预约开放', '山水课堂研学营地已开放团队预约，可结合自然观察、非遗手作和红色教育定制一日课程。', 40, 1, NOW(), NOW(), 0),
  (7003, '周末非遗体验提示', '仙人洞满族剪纸工坊周末增加亲子体验场次，建议提前规划到访时间。', 30, 1, NOW(), NOW(), 0),
  (7004, '森林溪谷路线安全提醒', '参加森林溪谷轻徒步请穿着防滑鞋，雨后注意栈道湿滑并听从现场引导。', 20, 1, NOW(), NOW(), 0),
  (7005, '乡村慢生活线路更新', '乡村慢生活两日游新增湿地观鸟和口述史馆参观点，适合春秋季周末出行。', 10, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE title = VALUES(title), content = VALUES(content), sort = VALUES(sort), status = VALUES(status), update_time = VALUES(update_time);

INSERT INTO xrt_knowledge_item (id, title, resource_id, category_id, item_type, summary, content, cultural_meaning, tourism_value, tags, source_name, source_url, source_note, sort, status, create_time, update_time, deleted)
VALUES
  (8001, '仙人洞镇山水秘境知识卡', 3001, 2001, 'SCENIC_KNOWLEDGE', '以山水生态和慢游体验为核心的自然景观知识条目。', '仙人洞镇山水秘境由山地、溪流、林谷和村落景观共同构成，适合开展生态游览、摄影采风和自然研学。', '该资源体现仙人洞镇山水相依、村景共生的地方生态记忆，是理解当地乡村文旅空间的重要入口。', '可作为一日游、研学游和摄影路线的核心节点，适合家庭游客、学生团队和自驾游客。', '山水,生态,研学,摄影', '平台整理资料', NULL, '依据现有文旅资源数据整理', 100, 1, NOW(), NOW(), 0),
  (8002, '满族剪纸工坊文化解释', 3006, 2005, 'CULTURE_KNOWLEDGE', '围绕满族剪纸纹样、手作体验和非遗传承展开的知识条目。', '仙人洞满族剪纸工坊通过纹样讲解、剪纸体验和作品展示，让游客了解满族民俗审美和地方手工艺。', '剪纸纹样承载祝福、生活记忆和民族审美，是满族文化在日常生活中的可视化表达。', '适合亲子家庭、学生研学和文化游客进行半日体验，可与婚俗展示馆、民俗节庆广场组合成非遗体验线。', '满族文化,非遗,剪纸,手作,研学', '平台整理资料', NULL, '依据现有文旅资源数据整理', 95, 1, NOW(), NOW(), 0),
  (8003, '民族团结共建故事知识卡', 3002, 2002, 'STORY_KNOWLEDGE', '记录多民族交流交往交融的地方叙事。', '民族团结共建故事以社区互助、节庆互访和志愿服务为线索，呈现多民族居民共同生活、共同发展的实践。', '该故事突出地方社会中的互助传统和共同体意识，有助于游客理解仙人洞镇文化融合的现实基础。', '适合学校研学、主题讲解和民族团结教育活动，可作为文化路线中的讲述节点。', '民族团结,地方叙事,文化传承,研学', '平台整理资料', NULL, '依据现有文旅资源数据整理', 90, 1, NOW(), NOW(), 0),
  (8004, '民族文化非遗体验线说明', NULL, 2005, 'ROUTE_KNOWLEDGE', '串联民族团结故事、剪纸工坊、婚俗展示和民俗广场的体验型知识条目。', '民族文化非遗体验线适合通过听故事、看展陈、做手作和逛集市的方式理解地方民族文化。', '路线把单点文化资源组织成连续体验，使游客从故事、技艺、礼俗和公共文化生活多个角度理解仙人洞镇。', '适合文化游客、学生团队和亲子家庭，建议安排一天完成，全年均可开展。', '非遗体验,满族文化,民族团结,路线建议', '平台整理资料', NULL, '依据旅游路线数据整理', 85, 1, NOW(), NOW(), 0),
  (8005, '乡土记忆口述史馆知识卡', 3015, 2002, 'STORY_KNOWLEDGE', '围绕村庄变迁、老照片和村民口述史展开的知识条目。', '乡土记忆口述史馆收集地方人物故事、生产生活物件和村庄变迁记忆，适合慢游参观和访谈式研学。', '口述史让地方文化从静态陈列转化为可讲述、可理解的生活经验，补充了景点介绍中容易缺失的人物记忆。', '适合文化游客、研学团队和地方史兴趣者，可与乡村慢生活两日游结合。', '口述史,乡土记忆,村庄变迁,研学', '平台整理资料', NULL, '依据现有文旅资源数据整理', 80, 1, NOW(), NOW(), 0),
  (8006, '铸牢中华民族共同体意识主题总览', NULL, 2002, 'COMMUNITY_THEME', '围绕仙人洞镇文旅资源提炼共同体意识主题脉络。', '该主题总览把地方民族团结故事、满族非遗体验、乡土记忆和研学路线组织为可浏览、可讲解、可问答的知识体系。', '通过文旅资源呈现多民族共同生活、共同建设、共同传承的地方实践，帮助游客理解中华民族共同体意识在基层生活中的具体表达。', '适合专题导览、研学课程开场、平台展示和 AI 问答主题引导。', '中华民族共同体意识,民族团结,交流交往交融,研学', '平台整理资料', NULL, '围绕系统主题能力整理', 130, 1, NOW(), NOW(), 0),
  (8007, '交流交往交融地方实践', NULL, 2002, 'COMMUNITY_THEME', '从节庆互访、社区共建和志愿服务理解交流交往交融。', '仙人洞镇的地方叙事中，节庆活动、村庄公共服务、文化展示和旅游接待共同构成多民族居民互动互助的场景。', '交流交往交融不是抽象概念，而是在共同劳动、共同生活和共同参与公共文化活动中持续发生的关系网络。', '适合在讲解民族团结共建故事、民俗广场和乡土记忆口述史馆时作为主题线索。', '交流交往交融,社区共建,节庆互访,共同体', '平台整理资料', NULL, '围绕系统主题能力整理', 125, 1, NOW(), NOW(), 0),
  (8008, '满族非遗传承与共同文化记忆', 3006, 2005, 'CULTURE_KNOWLEDGE', '以剪纸、婚俗和民俗展示说明非遗传承与共同文化记忆。', '满族剪纸、婚俗展示和民俗活动让游客通过看得见、可参与的方式理解地方文化传统。', '非遗体验既保存民族文化特色，也在开放展示和共同参与中形成共享的文化记忆。', '适合与剪纸工坊、婚俗展示馆和节庆广场组合成半日或一日研学体验。', '满族非遗,共同文化记忆,剪纸,婚俗,民俗', '平台整理资料', NULL, '围绕系统主题能力整理', 120, 1, NOW(), NOW(), 0),
  (8009, '共同体主题研学讲解词', NULL, 2002, 'ROUTE_KNOWLEDGE', '面向学生团队的共同体主题研学讲解知识条目。', '研学讲解可从主题总览出发，串联民族团结共建故事、口述史馆、剪纸工坊和非遗体验线，引导学生观察地方故事中的互助、传承与共享。', '讲解词把知识图谱中的节点转化为可现场表达的研学任务和问题链。', '适合导游、教师和研学组织者生成讲解提纲、活动问题和路线说明。', '研学讲解,问题链,共同体主题,导览', '平台整理资料', NULL, '围绕系统主题能力整理', 115, 1, NOW(), NOW(), 0),
  (8010, '文旅资源中的共同体叙事方法', NULL, 2002, 'COMMUNITY_THEME', '说明如何把文旅资源转化为共同体意识讲述。', '平台将资源、路线、知识条目和关系数据连接起来，使单点资源能够围绕主题形成叙事链。', '这种方法避免只罗列景点，而是突出地方生活、文化传承和共同建设之间的关系。', '适合平台展示、后台内容维护和 AI 问答生成主题化回答。', '文旅叙事,知识图谱,主题化表达,AI问答', '平台整理资料', NULL, '围绕系统主题能力整理', 110, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE title = VALUES(title), resource_id = VALUES(resource_id), category_id = VALUES(category_id), item_type = VALUES(item_type), summary = VALUES(summary), content = VALUES(content), cultural_meaning = VALUES(cultural_meaning), tourism_value = VALUES(tourism_value), tags = VALUES(tags), source_name = VALUES(source_name), source_url = VALUES(source_url), source_note = VALUES(source_note), sort = VALUES(sort), status = VALUES(status), update_time = VALUES(update_time);

INSERT INTO xrt_knowledge_relation (id, source_item_id, target_item_id, relation_type, relation_label, description, sort, status, create_time, update_time, deleted)
VALUES
  (8101, 8002, 8004, 'ROUTE_SUPPORT', '适合纳入路线', '满族剪纸工坊是民族文化非遗体验线的重要体验节点。', 30, 1, NOW(), NOW(), 0),
  (8102, 8003, 8004, 'THEME_SUPPORT', '支撑主题', '民族团结共建故事为非遗体验线提供地方叙事背景。', 20, 1, NOW(), NOW(), 0),
  (8103, 8005, 8003, 'RELATED_STORY', '相关故事', '口述史馆可补充民族团结故事中的人物和村庄记忆。', 10, 1, NOW(), NOW(), 0),
  (8104, 8006, 8003, 'THEME_SUPPORT', '支撑主题', '民族团结共建故事是共同体意识主题的重要地方案例。', 60, 1, NOW(), NOW(), 0),
  (8105, 8006, 8007, 'COMMUNICATION_BLEND', '交流交融', '交流交往交融地方实践解释共同体主题的现实发生方式。', 58, 1, NOW(), NOW(), 0),
  (8106, 8006, 8008, 'HERITAGE_LINK', '非遗传承', '满族非遗传承与共同文化记忆共同支撑主题表达。', 56, 1, NOW(), NOW(), 0),
  (8107, 8006, 8009, 'ROUTE_SUPPORT', '研学转化', '共同体主题研学讲解词把主题知识转化为可实施的导览内容。', 54, 1, NOW(), NOW(), 0),
  (8108, 8007, 8003, 'COMMUNICATION_BLEND', '实践案例', '民族团结共建故事呈现节庆互访、社区共建等交流交融场景。', 52, 1, NOW(), NOW(), 0),
  (8109, 8008, 8002, 'HERITAGE_LINK', '关联非遗', '满族剪纸工坊文化解释是非遗传承主题的具体体验节点。', 50, 1, NOW(), NOW(), 0),
  (8110, 8008, 8004, 'ROUTE_SUPPORT', '纳入路线', '非遗体验线适合承载满族非遗与共同文化记忆的现场展示。', 48, 1, NOW(), NOW(), 0),
  (8111, 8009, 8004, 'ROUTE_SUPPORT', '研学路线', '民族文化非遗体验线可作为共同体主题研学的主要路线。', 46, 1, NOW(), NOW(), 0),
  (8112, 8010, 8006, 'THEME_SUPPORT', '叙事方法', '文旅资源中的共同体叙事方法为主题总览提供平台化表达路径。', 44, 1, NOW(), NOW(), 0),
  (8113, 8010, 8001, 'RESOURCE_LINK', '资源叙事', '山水生态资源可与文化故事共同构成地方文旅叙事。', 42, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE source_item_id = VALUES(source_item_id), target_item_id = VALUES(target_item_id), relation_type = VALUES(relation_type), relation_label = VALUES(relation_label), description = VALUES(description), sort = VALUES(sort), status = VALUES(status), update_time = VALUES(update_time);
