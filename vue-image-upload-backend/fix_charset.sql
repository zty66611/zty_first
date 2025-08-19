-- 修改images表的字符集为utf8mb4
ALTER TABLE image_upload_db.images
CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 单独修改analysis_result字段的字符集（可选，因为上面的命令已经会修改所有字段）
ALTER TABLE image_upload_db.images
MODIFY COLUMN analysis_result VARCHAR(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 验证修改结果
SHOW CREATE TABLE image_upload_db.images;