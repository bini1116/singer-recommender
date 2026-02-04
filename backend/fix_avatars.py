#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
检查所有歌手的 .svg 头像是否存在，若不存在则生成首字母头像
"""

import pymysql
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
    colors = [
        ['#FF6B6B', '#EE5D6C'], ['#4ECDC4', '#45B7AF'], ['#45B7D1', '#3CA0B5'], 
        ['#96CEB4', '#86BFA0'], ['#FFEEAD', '#E6DE9C'], ['#D4A5A5', '#C29494'],
        ['#9B59B6', '#8E44AD'], ['#3498DB', '#2980B9'], ['#E67E22', '#D35400'],
        ['#1ABC9C', '#16A085'], ['#F1C40F', '#F39C12'], ['#E74C3C', '#C0392B']
    ]
    
    hash_val = int(hashlib.md5(name.encode()).hexdigest(), 16)
    color = colors[hash_val % len(colors)]
    
    initial = name[0].upper()
    if '\u4e00' <= initial <= '\u9fff':
        pass
    else:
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
    print(f"✅ 生成头像: {save_path}")

def main():
    print("🚀 开始检查头像文件完整性...")
    
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()
    
    cursor.execute("SELECT id, name, avatar FROM singer")
    singers = cursor.fetchall()
    
    avatar_base_dir = "backend/src/main/resources/static"
    
    count = 0
    for singer_id, name, avatar_url in singers:
        # 如果 avatar 字段为空 或 为默认值，生成唯一路径并更新数据库
        if not avatar_url or 'singer_default' in avatar_url:
            hash_val = hashlib.md5(name.encode()).hexdigest()
            filename = f"{hash_val}.svg"
            avatar_url = f"/avatar/{filename}"
            
            update_sql = "UPDATE singer SET avatar = %s WHERE id = %s"
            cursor.execute(update_sql, (avatar_url, singer_id))
            conn.commit()
            print(f"🔄 更新头像字段: {name} -> {avatar_url}")
            
        # 解析文件路径
        # avatar_url 例如: /avatar/beyond.svg 或 http://localhost:8080/avatar/xxxx.svg
        if avatar_url.startswith("http"):
            filename = avatar_url.split("/")[-1]
            relative_path = f"/avatar/{filename}"
        else:
            relative_path = avatar_url
            
        file_path = os.path.join(avatar_base_dir, relative_path.lstrip("/"))
        
        # 检查文件是否存在
        if not os.path.exists(file_path):
            print(f"❌ 缺失头像: {name} -> {file_path}")
            # 确保目录存在
            os.makedirs(os.path.dirname(file_path), exist_ok=True)
            # 生成头像
            create_avatar_svg(name, file_path)
            count += 1
            
    conn.close()
    print(f"\n🎉 检查完成！修复了 {count} 个缺失的头像。")

if __name__ == "__main__":
    main()
