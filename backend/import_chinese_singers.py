#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
导入华语歌手数据
"""

import pymysql
import os
import hashlib
import json

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'singer_db',
    'charset': 'utf8mb4'
}

# 华语歌手列表 (扩充版)
CHINESE_SINGERS = [
    # --- 00年代天王天后 ---
    {"name": "周杰伦", "genre": "R&B", "country": "中国台湾", "birth_date": "1979-01-18", "description": "华语流行乐坛天王，融合中西音乐风格", "netease_id": "6452"},
    {"name": "王力宏", "genre": "流行", "country": "美国", "birth_date": "1976-05-17", "description": "优质偶像，音乐制作人", "netease_id": "5347"},
    {"name": "林俊杰", "genre": "流行", "country": "新加坡", "birth_date": "1981-03-27", "description": "行走的CD，创作才子", "netease_id": "3684"},
    {"name": "陈奕迅", "genre": "流行", "country": "中国香港", "birth_date": "1974-07-27", "description": "K歌之王，深情演绎", "netease_id": "2116"},
    {"name": "陶喆", "genre": "R&B", "country": "美国", "birth_date": "1969-07-11", "description": "华语R&B教父", "netease_id": "3685"},
    {"name": "孙燕姿", "genre": "流行", "country": "新加坡", "birth_date": "1978-07-23", "description": "独特声线，乐坛天后", "netease_id": "9272"},
    {"name": "蔡依林", "genre": "舞曲", "country": "中国台湾", "birth_date": "1980-09-15", "description": "百变天后，拼命三娘", "netease_id": "7219"},
    {"name": "萧亚轩", "genre": "舞曲", "country": "中国台湾", "birth_date": "1979-08-24", "description": "时尚舞后，潇洒小姐", "netease_id": "7220"},
    {"name": "梁静茹", "genre": "流行", "country": "马来西亚", "birth_date": "1978-06-16", "description": "情歌天后，治愈系", "netease_id": "8325"},
    {"name": "张惠妹", "genre": "流行", "country": "中国台湾", "birth_date": "1972-08-09", "description": "舞台女王，原住民之光", "netease_id": "10559"},
    {"name": "五月天", "genre": "摇滚", "country": "中国台湾", "birth_date": "1997-03-29", "description": "青春摇滚，演唱会之王", "netease_id": "13193"},
    {"name": "S.H.E", "genre": "流行", "country": "中国台湾", "birth_date": "2001-09-11", "description": "亚洲女子天团", "netease_id": "12710"},
    {"name": "苏打绿", "genre": "Indie", "country": "中国台湾", "birth_date": "2001-01-01", "description": "清新乐团，无与伦比", "netease_id": "12707"},
    
    # --- 经典传奇 ---
    {"name": "邓丽君", "genre": "流行", "country": "中国台湾", "birth_date": "1953-01-29", "description": "永远的歌后，华语乐坛传奇", "netease_id": "8932"},
    {"name": "张国荣", "genre": "流行", "country": "中国香港", "birth_date": "1956-09-12", "description": "哥哥，风华绝代", "netease_id": "6454"},
    {"name": "王菲", "genre": "流行", "country": "中国", "birth_date": "1969-08-08", "description": "空灵天后，传奇人物", "netease_id": "9621"},
    {"name": "张学友", "genre": "流行", "country": "中国香港", "birth_date": "1961-07-10", "description": "歌神，四大天王", "netease_id": "6460"},
    {"name": "刘德华", "genre": "流行", "country": "中国香港", "birth_date": "1961-09-27", "description": "全能艺人，勤奋代表", "netease_id": "3691"},
    {"name": "黎明", "genre": "流行", "country": "中国香港", "birth_date": "1966-12-11", "description": "情歌王子，四大天王", "netease_id": "3699"},
    {"name": "郭富城", "genre": "舞曲", "country": "中国香港", "birth_date": "1965-10-26", "description": "亚洲舞王，四大天王", "netease_id": "2110"},
    {"name": "罗大佑", "genre": "民谣", "country": "中国台湾", "birth_date": "1954-07-20", "description": "音乐教父，人文关怀", "netease_id": "3686"},
    {"name": "李宗盛", "genre": "民谣", "country": "中国台湾", "birth_date": "1958-07-19", "description": "百万制作人，写尽凡人心", "netease_id": "3687"},
    {"name": "伍佰", "genre": "摇滚", "country": "中国台湾", "birth_date": "1968-01-14", "description": "摇滚诗人，台式浪漫", "netease_id": "5353"},
    {"name": "Beyond", "genre": "摇滚", "country": "中国香港", "birth_date": "1983-01-01", "description": "光辉岁月，海阔天空", "netease_id": "11127"},

    # --- 内地实力派 ---
    {"name": "那英", "genre": "流行", "country": "中国", "birth_date": "1967-11-27", "description": "内地天后，豪爽大气", "netease_id": "8931"},
    {"name": "韩红", "genre": "流行", "country": "中国", "birth_date": "1971-09-26", "description": "高音女王，公益使者", "netease_id": "2123"},
    {"name": "孙楠", "genre": "流行", "country": "中国", "birth_date": "1969-02-18", "description": "内地一哥，实力唱将", "netease_id": "5343"},
    {"name": "汪峰", "genre": "摇滚", "country": "中国", "birth_date": "1971-06-29", "description": "摇滚半壁江山", "netease_id": "5345"},
    {"name": "许巍", "genre": "摇滚", "country": "中国", "birth_date": "1968-07-21", "description": "行走的诗人，自由灵魂", "netease_id": "5770"},
    {"name": "朴树", "genre": "民谣", "country": "中国", "birth_date": "1973-11-08", "description": "生如夏花，平凡之路", "netease_id": "4605"},
    {"name": "李健", "genre": "民谣", "country": "中国", "birth_date": "1974-09-23", "description": "音乐诗人，儒雅绅士", "netease_id": "3695"},
    {"name": "薛之谦", "genre": "流行", "country": "中国", "birth_date": "1983-07-17", "description": "深情段子手", "netease_id": "5781"},
    {"name": "李荣浩", "genre": "流行", "country": "中国", "birth_date": "1985-07-11", "description": "全能制作人，模特", "netease_id": "4292"},
    
    # --- 新生代/流量 ---
    {"name": "邓紫棋", "genre": "流行", "country": "中国香港", "birth_date": "1991-08-16", "description": "铁肺小天后，创作才女", "netease_id": "7763"},
    {"name": "华晨宇", "genre": "摇滚", "country": "中国", "birth_date": "1990-02-07", "description": "火星鬼才，舞台张力", "netease_id": "861777"},
    {"name": "周深", "genre": "流行", "country": "中国", "birth_date": "1992-09-29", "description": "天籁之音，海妖歌姬", "netease_id": "1030001"},
    {"name": "毛不易", "genre": "民谣", "country": "中国", "birth_date": "1994-10-01", "description": "巨星，扎心歌词", "netease_id": "12138269"},
    {"name": "张杰", "genre": "流行", "country": "中国", "birth_date": "1982-12-20", "description": "Live王，华语Live王", "netease_id": "6472"},
    {"name": "张碧晨", "genre": "流行", "country": "中国", "birth_date": "1989-09-10", "description": "OST女王，独特嗓音", "netease_id": "905786"},
    {"name": "单依纯", "genre": "R&B", "country": "中国", "birth_date": "2001-12-23", "description": "好声音冠军，R&B小天后", "netease_id": "34413645"},
    {"name": "蔡徐坤", "genre": "流行", "country": "中国", "birth_date": "1998-08-02", "description": "C位出道，全能制作人", "netease_id": "12084497"},
    
    # --- 独立/乐队 ---
    {"name": "新裤子", "genre": "摇滚", "country": "中国", "birth_date": "1996-01-01", "description": "新浪潮，复古迪斯科", "netease_id": "11606"},
    {"name": "痛仰乐队", "genre": "摇滚", "country": "中国", "birth_date": "1999-01-01", "description": "公路摇滚，再见杰克", "netease_id": "11603"},
    {"name": "万能青年旅店", "genre": "摇滚", "country": "中国", "birth_date": "2002-01-01", "description": "石家庄人，杀死那个石家庄人", "netease_id": "11576"},
    {"name": "五条人", "genre": "民谣", "country": "中国", "birth_date": "2008-01-01", "description": "广东海丰，塑料感", "netease_id": "11370"},
    {"name": "赵雷", "genre": "民谣", "country": "中国", "birth_date": "1986-07-20", "description": "成都，南方姑娘", "netease_id": "6731"},
    {"name": "告五人", "genre": "Indie", "country": "中国台湾", "birth_date": "2017-01-01", "description": "爱人错过，披星戴月", "netease_id": "12578371"},
    {"name": "草东没有派对", "genre": "Indie", "country": "中国台湾", "birth_date": "2012-01-01", "description": "大风吹，山海", "netease_id": "1133069"},
    {"name": "茄子蛋", "genre": "摇滚", "country": "中国台湾", "birth_date": "2012-01-01", "description": "浪子回头，台客摇滚", "netease_id": "1182276"},
    
    # --- 说唱/Hip-Hop ---
    {"name": "MC HotDog", "genre": "Hip-Hop", "country": "中国台湾", "birth_date": "1978-04-10", "description": "热狗，说唱教父", "netease_id": "3696"},
    {"name": "GAI周延", "genre": "Hip-Hop", "country": "中国", "birth_date": "1987-03-22", "description": "江湖流，勒是雾都", "netease_id": "1211046"},
    {"name": "Jony J", "genre": "Hip-Hop", "country": "中国", "birth_date": "1989-12-28", "description": "说唱诗人，不用去猜", "netease_id": "784257"},
    {"name": "马思唯", "genre": "Hip-Hop", "country": "中国", "birth_date": "1993-01-26", "description": "Higher Brothers，黑马王子", "netease_id": "1045123"},
    {"name": "Vava", "genre": "Hip-Hop", "country": "中国", "birth_date": "1995-10-29", "description": "说唱女皇，Life's a Struggle", "netease_id": "1204010"},
    
    # --- 港台其他 ---
    {"name": "谢霆锋", "genre": "摇滚", "country": "中国香港", "birth_date": "1980-08-29", "description": "叛逆偶像，厨神", "netease_id": "5349"},
    {"name": "莫文蔚", "genre": "流行", "country": "中国香港", "birth_date": "1970-06-02", "description": "阴天，盛夏的果实", "netease_id": "8926"},
    {"name": "杨千嬅", "genre": "流行", "country": "中国香港", "birth_date": "1974-02-03", "description": "大笑姑婆，可惜我是水瓶座", "netease_id": "10204"},
    {"name": "容祖儿", "genre": "流行", "country": "中国香港", "birth_date": "1980-06-16", "description": "挥着翅膀的女孩", "netease_id": "9612"},
    {"name": "林宥嘉", "genre": "流行", "country": "中国台湾", "birth_date": "1987-07-01", "description": "迷幻王子，说谎", "netease_id": "3683"},
    {"name": "萧敬腾", "genre": "摇滚", "country": "中国台湾", "birth_date": "1987-03-30", "description": "雨神，王妃", "netease_id": "6462"},
    {"name": "田馥甄", "genre": "流行", "country": "中国台湾", "birth_date": "1983-03-30", "description": "Hebe，小幸运", "netease_id": "9548"},
    {"name": "A-Lin", "genre": "流行", "country": "中国台湾", "birth_date": "1983-09-20", "description": "天生歌姬，给我一个理由忘记", "netease_id": "169"},
    {"name": "徐佳莹", "genre": "流行", "country": "中国台湾", "birth_date": "1984-12-20", "description": "创作才女，身骑白马", "netease_id": "9940"},
    {"name": "张韶涵", "genre": "流行", "country": "中国台湾", "birth_date": "1982-01-19", "description": "励志天后，隐形的翅膀", "netease_id": "10562"},
    {"name": "王心凌", "genre": "流行", "country": "中国台湾", "birth_date": "1982-09-05", "description": "甜心教主，爱你", "netease_id": "9606"},
    {"name": "杨丞琳", "genre": "流行", "country": "中国台湾", "birth_date": "1984-06-04", "description": "全能天后，雨爱", "netease_id": "10199"},
    {"name": "方大同", "genre": "R&B", "country": "美国", "birth_date": "1983-07-14", "description": "唱作才子，Love Song", "netease_id": "170"},
    {"name": "蔡健雅", "genre": "流行", "country": "新加坡", "birth_date": "1975-01-28", "description": "金曲歌后，红色高跟鞋", "netease_id": "7214"},
    {"name": "戴佩妮", "genre": "流行", "country": "马来西亚", "birth_date": "1978-04-22", "description": "全能创作人，你要的爱", "netease_id": "2115"},
    {"name": "光良", "genre": "流行", "country": "马来西亚", "birth_date": "1970-08-30", "description": "童话王子", "netease_id": "2112"},
    {"name": "品冠", "genre": "流行", "country": "马来西亚", "birth_date": "1972-02-26", "description": "暖声情歌王", "netease_id": "4604"},
]

def create_avatar_svg(name, save_path):
    """根据名字生成首字母 SVG 头像"""
    # 随机颜色
    colors = [
        ['#FF6B6B', '#EE5D6C'], ['#4ECDC4', '#45B7AF'], ['#45B7D1', '#3CA0B5'], 
        ['#96CEB4', '#86BFA0'], ['#FFEEAD', '#E6DE9C'], ['#D4A5A5', '#C29494'],
        ['#9B59B6', '#8E44AD'], ['#3498DB', '#2980B9'], ['#E67E22', '#D35400'],
        ['#1ABC9C', '#16A085'], ['#F1C40F', '#F39C12'], ['#E74C3C', '#C0392B']
    ]
    
    # 根据名字哈希选择颜色，保持同一名字颜色固定
    hash_val = int(hashlib.md5(name.encode()).hexdigest(), 16)
    color = colors[hash_val % len(colors)]
    
    # 获取首字母（处理中文）
    initial = name[0].upper()
    if '\u4e00' <= initial <= '\u9fff':
        # 中文取第一个字
        pass
    else:
        # 英文取首字母
        initial = initial
        
    svg = f'''<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200">
  <defs>
    <linearGradient id="grad_{hash_val}" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" style="stop-color:{color[0]};stop-opacity:1" />
      <stop offset="100%" style="stop-color:{color[1]};stop-opacity:1" />
    </linearGradient>
  </defs>
  <rect width="200" height="200" fill="url(#grad_{hash_val})"/>
  <text x="50%" y="50%" font-family="Arial, sans-serif" font-size="80" fill="white" 
        text-anchor="middle" dominant-baseline="middle" font-weight="bold">
    {initial}
  </text>
</svg>'''

    with open(save_path, 'w', encoding='utf-8') as f:
        f.write(svg)

def main():
    print("🚀 开始导入华语歌手数据...")
    
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()
    
    # 准备图片目录
    avatar_dir = "src/main/resources/static/avatar"
    os.makedirs(avatar_dir, exist_ok=True)
    
    success_count = 0
    
    for singer in CHINESE_SINGERS:
        name = singer['name']
        
        # 生成头像
        safe_filename = hashlib.md5(name.encode()).hexdigest() + ".svg"
        file_path = os.path.join(avatar_dir, safe_filename)
        web_path = f"/avatar/{safe_filename}"
        
        create_avatar_svg(name, file_path)
        
        # 构造网易云链接
        netease_url = f"https://music.163.com/#/artist?id={singer['netease_id']}"
        
        # 模拟专辑和歌曲数据
        albums = json.dumps([
            {"name": "精选集", "year": "2020"},
            {"name": "最新专辑", "year": "2023"}
        ], ensure_ascii=False)
        
        songs = json.dumps([
            {"name": "热门单曲1", "album": "精选集"},
            {"name": "热门单曲2", "album": "精选集"},
            {"name": "最新单曲", "album": "最新专辑"}
        ], ensure_ascii=False)
        
        try:
            # 插入或更新
            sql = """
                INSERT INTO singer (
                    name, genre, country, birth_date, description, 
                    photo, avatar, netease_url, netease_id, 
                    albums, songs, status, view_count, favorite_count, avg_rating
                ) VALUES (
                    %s, %s, %s, %s, %s, 
                    %s, %s, %s, %s, 
                    %s, %s, 1, %s, %s, %s
                )
                ON DUPLICATE KEY UPDATE
                    genre = VALUES(genre),
                    country = VALUES(country),
                    birth_date = VALUES(birth_date),
                    description = VALUES(description),
                    photo = VALUES(photo),
                    avatar = VALUES(avatar),
                    netease_url = VALUES(netease_url),
                    netease_id = VALUES(netease_id)
            """
            
            # 随机生成一些统计数据，让推荐看起来更真实
            import random
            view_count = random.randint(1000, 100000)
            favorite_count = random.randint(100, 5000)
            avg_rating = round(random.uniform(4.0, 5.0), 1)
            
            cursor.execute(sql, (
                name, singer['genre'], singer['country'], singer['birth_date'], singer['description'],
                web_path, web_path, netease_url, singer['netease_id'],
                albums, songs, view_count, favorite_count, avg_rating
            ))
            
            success_count += 1
            print(f"✅ 导入: {name}")
            
        except Exception as e:
            print(f"❌ 导入失败 {name}: {e}")
            
    conn.commit()
    cursor.close()
    conn.close()
    
    print(f"\n🎉 导入完成！共处理 {success_count} 位华语歌手")

if __name__ == '__main__':
    main()
