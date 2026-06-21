-- 优惠券
INSERT INTO eb_store_coupon (title, coupon_type, coupon_price, use_min_price, total_count, remain_count, type, status, sort) VALUES
('新人专享10元券', 'general', 10.00, 50.00, 500, 500, 'manual', 1, 1),
('满100减20优惠券', 'general', 20.00, 100.00, 300, 300, 'manual', 1, 2),
('数码专场50元券', 'product', 50.00, 500.00, 200, 200, 'manual', 1, 3),
('美妆满200减30', 'product', 30.00, 200.00, 200, 200, 'manual', 1, 4),
('食品满50减5', 'product', 5.00, 50.00, 1000, 1000, 'manual', 1, 5),
('母婴满100减15', 'brand', 15.00, 100.00, 300, 300, 'manual', 1, 6),
('家居满300减40', 'brand', 40.00, 300.00, 150, 150, 'manual', 1, 7);

-- 秒杀
INSERT INTO eb_store_coupon (title, coupon_type, coupon_price, total_count, remain_count, type, status, sort) VALUES
('iPhone 16 限时秒杀', 'seckill', 7999.00, 50, 50, 'manual', 1, 1),
('SK-II神仙水秒杀', 'seckill', 999.00, 100, 100, 'manual', 1, 2),
('三只松鼠礼包秒杀', 'seckill', 69.00, 200, 200, 'manual', 1, 3);

-- 拼团
INSERT INTO eb_store_coupon (title, coupon_type, coupon_price, total_count, remain_count, status, sort) VALUES
('连衣裙2人拼团', 'combination', 159.00, 100, 100, 1, 1),
('安慕希酸奶3人拼团', 'combination', 49.00, 300, 300, 1, 2),
('乳胶枕2人拼团', 'combination', 99.00, 150, 150, 1, 3);

-- 砍价
INSERT INTO eb_store_coupon (title, coupon_type, coupon_price, total_count, remain_count, status, sort) VALUES
('华为平板砍价', 'bargain', 4199.00, 50, 50, 1, 1),
('戴森吸尘器砍价', 'bargain', 4990.00, 30, 30, 1, 2);

-- 文章
INSERT INTO eb_article (title, author, synopsis, content, cover_image, status) VALUES
('淘宝宝商城全新上线', '管理员', '淘宝宝一体化电商平台正式上线运营', '<p>淘宝宝商城为广大用户提供优质购物体验</p>', '', 1),
('2026夏季新品发布', '管理员', '夏季时尚新品全面上架', '<p>多款夏季新品等你来选</p>', '', 1),
('会员积分规则说明', '管理员', '了解如何获取和使用积分', '<p>签到、购物均可获取积分</p>', '', 1);
