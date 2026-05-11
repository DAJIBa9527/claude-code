-- SBPK_shop 初始测试数据
USE sbpk_shop;

-- 管理员用户 (密码: admin123, BCrypt加密)
INSERT INTO t_user (username, password, nickname, email, phone, level, points, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赛博管理员', 'admin@sbpk.shop', '13800000000', 10, 9999, 1),
('neon_rider', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '霓虹骑手', 'neon@sbpk.shop', '13800000001', 5, 2000, 1),
('cyber_ghost', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赛博幽灵', 'ghost@sbpk.shop', '13800000002', 3, 800, 1);

-- 商品分类
INSERT INTO t_category (name, parent_id, sort_order, icon, status) VALUES
('义体增强', 0, 1, 'cyber-implant', 1),
('神经接口', 0, 2, 'neural-link', 1),
('全息设备', 0, 3, 'hologram', 1),
('智能武器', 0, 4, 'smart-weapon', 1),
('黑客工具', 0, 5, 'hacker-tool', 1),
('载具配件', 0, 6, 'vehicle-part', 1),
('手臂改造', 1, 1, '', 1),
('眼部增强', 1, 2, '', 1),
('脑机接口', 2, 1, '', 1),
('数据链路', 2, 2, '', 1);

-- 商品数据
INSERT INTO t_product (name, description, price, original_price, stock, sales, category_id, main_image, detail, status, is_hot, is_new) VALUES
('Kiroshi MK.III 光学义眼', '军用级光学增强植入体，支持热成像、夜视、目标追踪。夜之城最受欢迎的视觉增强方案。', 28999.00, 35000.00, 50, 328, 8, '/images/product/eye1.jpg', '<p>Kiroshi光学公司第三代军用级义眼，夜之城赏金猎人的标配。</p><ul><li>8K超清分辨率</li><li>热成像+夜视双模式</li><li>目标自动追踪</li><li>实时数据叠加显示</li></ul>', 1, 1, 1),

('沙郎丹"螳螂刀"手臂义体', '传奇级手臂改造义体，内置伸缩式单分子刀刃。近战之王，暗杀利器。', 58999.00, 72000.00, 20, 156, 7, '/images/product/mantis1.jpg', '<p>沙郎丹公司出品，传奇级近战义体。</p><ul><li>单分子刀刃，切割一切</li><li>3秒快速弹出</li><li>内置减震系统</li><li>电磁涂装可选</li></ul>', 1, 1, 0),

('NetRunner 神经接口 V5', '第五代脑机接口，专为企业级网络潜入设计。突破黑冰，驾驭数据洪流。', 45000.00, 55000.00, 30, 89, 9, '/images/product/neural1.jpg', '<p>顶级NetRunner专用神经接口，突破黑冰防护。</p><ul><li>双核处理单元</li><li>ICE穿透协议预装</li><li>0.3ms响应速度</li><li>支持深潜模式</li></ul>', 1, 1, 1),

('全息投影手环 HoloBand Pro', '便携式全息投影设备，随时随地投射3D影像。支持多人协作和远程会议。', 12999.00, 15999.00, 100, 567, 3, '/images/product/holo1.jpg', '<p>新一代便携全息投影手环。</p><ul><li>最大投影尺寸2m×2m</li><li>4K全息分辨率</li><li>触控交互支持</li><li>8小时续航</li></ul>', 1, 0, 1),

('智能手枪 Fenrir-X', '智能追踪手枪，子弹会拐弯。内置弹道计算芯片，新手也能百发百中。', 35000.00, 42000.00, 15, 203, 4, '/images/product/gun1.jpg', '<p>智能追踪手枪Fenrir系列最新款。</p><ul><li>弹道AI自动修正</li><li>智能锁定目标</li><li>12发微型追踪弹</li><li>指纹识别解锁</li></ul>', 1, 1, 0),

('黑客入侵套件 BreachKit Elite', '专业级网络入侵工具包。包含破解狗、病毒库、ICE分析器。仅限授权安全测试使用。', 18999.00, 23000.00, 40, 445, 5, '/images/product/hack1.jpg', '<p>专业网络渗透测试套件。</p><ul><li>多协议破解引擎</li><li>ICE分析器 v3.0</li><li>500+漏洞利用模块</li><li>加密通讯模块</li></ul>', 1, 1, 1),

('涡轮加速引擎 TurboCore V8', '载具专用涡轮加速引擎，让你的座驾突破极限。兼容大多数浮空车和地面载具。', 78000.00, 95000.00, 8, 34, 6, '/images/product/engine1.jpg', '<p>顶级载具涡轮引擎。</p><ul><li>最大推力 12000N</li><li>等离子喷射模式</li><li>智能节能巡航</li><li>兼容90%市售载具</li></ul>', 1, 0, 1),

('隐蔽护甲皮肤 SubDermis-Lite', '皮下植入式轻型护甲，肉眼不可见。日常防护的低调之选。', 15800.00, 19999.00, 60, 678, 1, '/images/product/armor1.jpg', '<p>皮下植入式轻型护甲。</p><ul><li>肉眼完全不可见</li><li>抵挡9mm口径攻击</li><li>自修复纳米涂层</li><li>无运动限制</li></ul>', 1, 0, 0);

-- 收货地址
INSERT INTO t_address (user_id, receiver_name, receiver_phone, province, city, district, detail, is_default) VALUES
(1, '赛博管理员', '13800000000', '夜之城', '沃森区', '霓虹街', '赛博大厦42层A座', 1),
(2, '霓虹骑手', '13800000001', '夜之城', '市政中心', '数据大道', '像素公寓1203室', 1),
(3, '赛博幽灵', '13800000002', '夜之城', '日本街', '武士路', '暗影楼B2层', 1);
