-- 更新resource表中的封面图URL，使用图片生成API
UPDATE resource 
SET cover_url = CONCAT('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=book%20cover%20design%20for%20education%20textbook&image_size=portrait_4_3')
WHERE cover_url LIKE '%doubanio%';

-- 查看更新结果
SELECT id, title, cover_url FROM resource WHERE cover_url LIKE '%trae-api%' LIMIT 10;