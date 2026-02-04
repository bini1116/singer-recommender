#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
生成流派封面图并更新数据库
"""

import os
import random
import pymysql

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'singer_db',
    'charset': 'utf8mb4'
}

# 流派颜色映射 (背景色, 文字色)
GENRE_COLORS = {
    'Pop': (['#FF69B4', '#FF1493'], '#FFFFFF'),
    'Rock': (['#2C3E50', '#000000'], '#E74C3C'),
    'Hip-Hop': (['#F1C40F', '#F39C12'], '#000000'),
    'Jazz': (['#8E44AD', '#2980B9'], '#FFFFFF'),
    'Classical': (['#95A5A6', '#7F8C8D'], '#FFFFFF'),
    'Electronic': (['#00FF00', '#000000'], '#FFFFFF'),
    'R&B': (['#E91E63', '#9C27B0'], '#FFFFFF'),
    'Indie': (['#1ABC9C', '#16A085'], '#FFFFFF'),
    'Folk': (['#D35400', '#E67E22'], '#FFFFFF'),
    'Country': (['#8B4513', '#D2691E'], '#FFFFFF'),
    'Reggae': (['#009900', '#FFCC00'], '#FF0000'),
    'Blues': (['#000080', '#0000FF'], '#FFFFFF'),
    'Soul': (['#4B0082', '#800080'], '#FFFFFF'),
    'Movie': (['#34495E', '#2C3E50'], '#F1C40F'),
    'Children’s Music': (['#FFD700', '#FF69B4'], '#FFFFFF'),
    'Alternative': (['#7F8C8D', '#BDC3C7'], '#2C3E50'),
    'Dance': (['#FF00FF', '#800080'], '#FFFFFF'),
    'Rap': (['#000000', '#333333'], '#FFFFFF'),
    'Ska': (['#000000', '#FFFFFF'], '#000000'),
    'Opera': (['#800000', '#FF0000'], '#FFFFFF'),
    'World': (['#2ECC71', '#27AE60'], '#FFFFFF'),
    'Comedy': (['#F39C12', '#D35400'], '#FFFFFF'),
    'Anime': (['#FF69B4', '#87CEEB'], '#FFFFFF'),
    'Soundtrack': (['#34495E', '#95A5A6'], '#FFFFFF'),
}

def create_svg_cover(genre, save_path):
    """创建 SVG 封面"""
    colors, text_color = GENRE_COLORS.get(genre, (['#3498DB', '#2980B9'], '#FFFFFF'))
    color1, color2 = colors[0], colors[1] if len(colors) > 1 else colors[0]
    
    svg_content = f'''<svg xmlns="http://www.w3.org/2000/svg" width="300" height="300" viewBox="0 0 300 300">
  <defs>
    <linearGradient id="grad_{genre.replace(' ', '_')}" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" style="stop-color:{color1};stop-opacity:1" />
      <stop offset="100%" style="stop-color:{color2};stop-opacity:1" />
    </linearGradient>
    <pattern id="pattern_{genre.replace(' ', '_')}" x="0" y="0" width="20" height="20" patternUnits="userSpaceOnUse">
      <circle cx="2" cy="2" r="1" fill="rgba(255,255,255,0.1)" />
    </pattern>
  </defs>
  <rect width="300" height="300" fill="url(#grad_{genre.replace(' ', '_')})"/>
  <rect width="300" height="300" fill="url(#pattern_{genre.replace(' ', '_')})"/>
  
  <!-- 音乐图标 -->
  <circle cx="150" cy="120" r="50" fill="rgba(255,255,255,0.2)"/>
  <path d="M 130 100 L 130 150 Q 130 165 115 165 Q 100 165 100 150 Q 100 135 115 135 L 125 135 L 125 90 L 170 80 L 170 140 Q 170 155 155 155 Q 140 155 140 140 Q 140 125 155 125 L 165 125 L 165 80 Z" fill="{text_color}" opacity="0.8"/>
  
  <text x="50%" y="220" font-family="Arial, sans-serif" font-size="24" fill="{text_color}" 
        text-anchor="middle" font-weight="bold" letter-spacing="2">
    {genre.upper()}
  </text>
  <text x="50%" y="250" font-family="Arial, sans-serif" font-size="14" fill="{text_color}" 
        text-anchor="middle" opacity="0.8">
    Music Collection
  </text>
</svg>'''
    
    with open(save_path, 'w', encoding='utf-8') as f:
        f.write(svg_content)

def main():
    # 1. 创建封面目录
    cover_dir = "backend/src/main/resources/static/covers"
    os.makedirs(cover_dir, exist_ok=True)
    
    # 2. 连接数据库获取所有流派
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()
    
    cursor.execute("SELECT DISTINCT genre FROM track")
    genres = [row[0] for row in cursor.fetchall() if row[0]]
    
    print(f"🎵 发现 {len(genres)} 个流派")
    
    # 3. 生成封面并更新数据库
    for genre in genres:
        # 清理文件名
        safe_name = genre.replace("’", "").replace(" ", "_").replace("&", "and").lower()
        filename = f"{safe_name}.svg"
        file_path = os.path.join(cover_dir, filename)
        
        # 生成图片
        create_svg_cover(genre, file_path)
        print(f"✅ 生成封面: {filename}")
        
        # 更新数据库
        web_path = f"/covers/{filename}"
        sql = "UPDATE track SET cover_url = %s WHERE genre = %s"
        cursor.execute(sql, (web_path, genre))
        
    conn.commit()
    print(f"🎉 数据库更新完成！")
    conn.close()

if __name__ == "__main__":
    main()
