USE electronic_mall;
SET NAMES utf8mb4;

UPDATE `good` SET `name`='男士纯棉牛津纺长袖衬衫',
`description`='100% 全棉牛津纺面料，双股纱密织，布面挺括、有细密平纹肌理；经典八字领配白色小纽扣，微修身剪裁，肩线顺滑、后背无褶；通勤单穿或秋冬内搭都合适，机洗不易变形。',
`discount`=1.00, `sales`=35, `sale_money`=5915.00, `category_id`=2, `imgs`='/file/7a362f54567b450e9a30c7e7bf0b8785.jpg', `recommend`=1
WHERE `id`=2;

UPDATE `good` SET `name`='实木升降办公桌椅套装',
`description`='1.2 米橡胶木实木桌面，木纹清晰、四边倒角；双电机升降柱 70-120cm 无级调节并带高度记忆；配套人体工学椅为深灰网布靠背、头枕与可调腰托，坐深可调、静音万向轮。',
`discount`=1.00, `sales`=12, `sale_money`=14388.00, `category_id`=13, `imgs`='/file/145dbf8d9b294796983839201fd807d7.jpg', `recommend`=1
WHERE `id`=3;

UPDATE `good` SET `name`='53° 酱香型白酒 500ml',
`description`='以红缨子糯高粱与小麦制曲，一年一个生产周期、九次蒸煮八次发酵；五年基酒勾调，酒体微黄透明，入口绵柔、回味带焦香，空杯留香持久；磨砂乳白玻璃瓶配金色旋盖。',
`discount`=1.00, `sales`=8, `sale_money`=3192.00, `category_id`=19, `imgs`='/file/b40b0ca940b343f88657b89f33004036.jpg', `recommend`=1
WHERE `id`=4;

UPDATE `good` SET `name`='女士羊毛混纺针织开衫',
`description`='30% 羊毛混纺纱线，手感柔软亲肤、带一定垂坠感；V 领单排扣，四枚同色贝母扣，罗纹收口袖口与下摆，两侧浅贴袋；版型微宽松，适合春秋外搭，轻柔档机洗后平铺晾干。',
`discount`=1.00, `sales`=26, `sale_money`=6734.00, `category_id`=1, `imgs`='/file/9521ae1f476c4ad4953711202f73157d.jpg', `recommend`=1
WHERE `id`=5;

UPDATE `good` SET `name`='世界经典文学名著精装典藏（4 册）',
`description`='四册全译本精装硬壳，亚麻布纹书脊配烫金细线；内页为 80g 米白胶版纸，附名家导读与年表，单册约 300-420 页；适合阅读收藏与送礼。',
`discount`=1.00, `sales`=15, `sale_money`=1920.00, `category_id`=14, `imgs`='/file/7ffcda319150441084e3f975e45a4b42.jpg', `recommend`=1
WHERE `id`=6;

UPDATE `good` SET `name`='男士飞织透气健步鞋',
`description`='一体飞织鞋面，鞋头密布透气网孔，久走不闷脚；中底为轻量发泡材料，回弹柔和不塌陷，外底为耐磨橡胶贴片；鞋口针织收口贴合脚踝，通勤与快走健步都适合。',
`discount`=1.00, `sales`=61, `sale_money`=10309.00, `category_id`=11, `imgs`='/file/6f2f4fff58174d908fa45c4332f420d3.jpg', `recommend`=1
WHERE `id`=7;

UPDATE `good` SET `name`='儿童简笔画描红练习册（全 6 册）',
`description`='六册分龄设计，从线条、几何图形到动物、植物、生活场景逐步进阶；每页左侧为描红轮廓、右侧留白供自由发挥，纸张偏厚、不易透墨；适合 3-8 岁儿童在家练习。',
`discount`=1.00, `sales`=9, `sale_money`=351.00, `category_id`=14, `imgs`='/file/9166e5aa7c7849b8871ff2bae5043a82.jpg', `recommend`=1
WHERE `id`=9;

UPDATE `good` SET `name`='87 键机械键盘（青轴·白光）',
`description`='87 键紧凑布局，省下小键盘位置、给鼠标留出桌面空间；青轴段落感清脆、触发干脆，适合长时间打字与游戏；深空灰细砂铝合金上盖，全键无冲，支持白光背光。',
`discount`=1.00, `sales`=33, `sale_money`=6567.00, `category_id`=13, `imgs`='/file/a3ae8b8e4f5443d5ac62dff24aa2a343.jpg', `recommend`=1
WHERE `id`=10;

DELETE FROM `good_standard` WHERE `good_id` IN (2,3,4,5,6,7,9,10);

INSERT INTO `good_standard` (`good_id`,`value`,`price`,`store`) VALUES
(2,'白色 L',169.00,300),(2,'浅蓝 XL',169.00,200),
(3,'1.2 米 桌子+椅子',1199.00,200),(3,'1.4 米 桌子+椅子',1399.00,150),
(4,'单瓶 500ml',399.00,500),(4,'双瓶礼盒装',768.00,300),
(5,'米白 M',259.00,120),(5,'燕麦色 L',259.00,90),
(6,'精装 4 册',128.00,500),
(7,'42 码',169.00,180),(7,'43 码',179.00,150),
(9,'全 6 册',39.00,600),
(10,'87 键 青轴',199.00,300),(10,'87 键 茶轴',199.00,260);

DELETE FROM `sys_file` WHERE `url` IN (
'/file/7a362f54567b450e9a30c7e7bf0b8785.jpg','/file/145dbf8d9b294796983839201fd807d7.jpg',
'/file/b40b0ca940b343f88657b89f33004036.jpg','/file/9521ae1f476c4ad4953711202f73157d.jpg',
'/file/7ffcda319150441084e3f975e45a4b42.jpg','/file/6f2f4fff58174d908fa45c4332f420d3.jpg',
'/file/9166e5aa7c7849b8871ff2bae5043a82.jpg','/file/a3ae8b8e4f5443d5ac62dff24aa2a343.jpg');

INSERT INTO `sys_file` (`name`,`type`,`size`,`url`,`is_delete`,`enable`,`md5`) VALUES
('男士纯棉牛津纺长袖衬衫.jpg','jpg',291,'/file/7a362f54567b450e9a30c7e7bf0b8785.jpg',0,1,'e804198e233dc584ad9692d77269aedc'),
('实木升降办公桌椅套装.jpg','jpg',229,'/file/145dbf8d9b294796983839201fd807d7.jpg',0,1,'a545e33e56df38f55582a5597112962f'),
('53°酱香型白酒500ml.jpg','jpg',171,'/file/b40b0ca940b343f88657b89f33004036.jpg',0,1,'eaa2157fb327f049554aaed101025d93'),
('女士羊毛混纺针织开衫.jpg','jpg',358,'/file/9521ae1f476c4ad4953711202f73157d.jpg',0,1,'32c4a7a392ddc929cee0009a0e5913aa'),
('世界经典文学名著精装典藏4册.jpg','jpg',378,'/file/7ffcda319150441084e3f975e45a4b42.jpg',0,1,'bbecc1927da788fc3e419c31c881e01c'),
('男士飞织透气健步鞋.jpg','jpg',352,'/file/6f2f4fff58174d908fa45c4332f420d3.jpg',0,1,'adf3dbd36943cec827b4c4cd1e8915a7'),
('儿童简笔画描红练习册全6册.jpg','jpg',226,'/file/9166e5aa7c7849b8871ff2bae5043a82.jpg',0,1,'b4169419c3a6037c59ad6d7533d5311f'),
('87键机械键盘青轴.jpg','jpg',229,'/file/a3ae8b8e4f5443d5ac62dff24aa2a343.jpg',0,1,'2a3c96ccdfcc4f75ad3e70fb9b744586');
