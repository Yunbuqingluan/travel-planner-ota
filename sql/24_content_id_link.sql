-- 24 P0：素材与推荐内容显式 ID 映射，消除推广码归因/产品报表错配（幂等，23 之后执行）
USE platform_db;
SET NAMES utf8mb4;

-- 1. 映射表：material.id（计划/活动用的素材ID） <-> recommend_content.id（推荐展示用的内容ID）
CREATE TABLE IF NOT EXISTS content_link (
  recommend_id BIGINT NOT NULL COMMENT '推荐内容ID',
  material_id BIGINT NOT NULL COMMENT '素材ID',
  site VARCHAR(20),
  ref_id BIGINT COMMENT '站点产品/内容ID',
  PRIMARY KEY (recommend_id),
  KEY idx_material (material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材与推荐内容ID映射';

-- 2. 按 (站点, 站点内容ID) 回填：这是两条链路唯一可靠的共同键
INSERT INTO content_link(recommend_id,material_id,site,ref_id)
SELECT r.id, m.id, UPPER(r.site), r.ref_id
FROM recommend_content r
JOIN material m ON UPPER(m.site)=UPPER(r.site) AND m.ref_id=r.ref_id AND r.ref_id>0
ON DUPLICATE KEY UPDATE material_id=VALUES(material_id),site=VALUES(site),ref_id=VALUES(ref_id);

-- 3. 按标题精确匹配补充（同站同标题、上一步未覆盖的）
INSERT INTO content_link(recommend_id,material_id,site,ref_id)
SELECT r.id, m.id, UPPER(r.site), r.ref_id
FROM recommend_content r
JOIN material m ON m.title=r.title
WHERE NOT EXISTS (SELECT 1 FROM content_link l WHERE l.recommend_id=r.id)
ON DUPLICATE KEY UPDATE material_id=VALUES(material_id),site=VALUES(site),ref_id=VALUES(ref_id);

-- 4. 推荐内容 add material_id 冗余列，便于展示侧直接取素材
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='recommend_content' AND column_name='material_id');
SET @s=IF(@c=0,'ALTER TABLE recommend_content ADD COLUMN material_id BIGINT NULL COMMENT ''关联素材ID''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
UPDATE recommend_content r JOIN content_link l ON l.recommend_id=r.id SET r.material_id=l.material_id WHERE r.material_id IS NULL OR r.material_id<>l.material_id;

SELECT COUNT(*) links,COUNT(DISTINCT recommend_id) recs,COUNT(DISTINCT material_id) mats FROM content_link;
