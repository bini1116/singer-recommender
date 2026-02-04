#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
从 track 表中提取热门艺人并扩充到 singer 表
"""

import pymysql
import random
import os
import hashlib

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'singer_db',
    'charset': 'utf8mb4'
}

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
    
    # 获取首字母（处理中文和英文）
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
    print("🚀 开始从歌曲库扩充歌手数据...")
    
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()
    
    # 1. 获取现有歌手名单
    cursor.execute("SELECT name FROM singer")
    existing_singers = set(row[0] for row in cursor.fetchall())
    print(f"📋 现有歌手: {len(existing_singers)} 位")
    
    # 2. 从 track 表聚合查询热门歌手 (Top 200)
    # 排除 'Chorus', 'Orchestra' 等通用名称
    sql = """
        SELECT artist_name, MAX(genre) as genre, COUNT(*) as track_count 
        FROM track 
        WHERE artist_name NOT IN ('Chorus', 'Orchestra', 'Various Artists', 'Unknown')
        GROUP BY artist_name 
        ORDER BY track_count DESC 
        LIMIT 1000
    """
    cursor.execute(sql)
    candidates = cursor.fetchall()
    print(f"🔍 扫描到热门歌手: {len(candidates)} 位")
    
    # 3. 准备图片目录
    avatar_dir = "backend/src/main/resources/static/avatar"
    os.makedirs(avatar_dir, exist_ok=True)
    
    added_count = 0
    
    for artist_name, genre, count in candidates:
        if artist_name in existing_singers:
            continue
            
        # 清理文件名
        safe_filename = hashlib.md5(artist_name.encode()).hexdigest() + ".svg"
        file_path = os.path.join(avatar_dir, safe_filename)
        web_path = f"http://localhost:8080/avatar/{safe_filename}"
        
        # 生成头像
        if not os.path.exists(file_path):
            create_avatar_svg(artist_name, file_path)
            
        # 插入数据库
        insert_sql = """
            INSERT INTO singer (name, avatar, genre, country, description, view_count, favorite_count, status)
            VALUES (%s, %s, %s, %s, %s, %s, %s, 1)
        """
        
        # 模拟数据
        view_count = random.randint(1000, 50000) + count * 10
        fav_count = int(view_count * 0.05)
        desc = f"{artist_name} 是一位优秀的 {genre} 风格歌手，在我们的资料库中收录了 {count} 首单曲。"
        
        cursor.execute(insert_sql, (artist_name, web_path, genre, "International", desc, view_count, fav_count))
        added_count += 1
        print(f"   ✅ 添加歌手: {artist_name} ({genre})")
        
    conn.commit()
    conn.close()
    
    print(f"\n🎉 扩充完成！新增了 {added_count} 位歌手。")
    print(f"📊 现在数据库中应该有 {len(existing_singers) + added_count} 位歌手。")

if __name__ == "__main__":
    main()
