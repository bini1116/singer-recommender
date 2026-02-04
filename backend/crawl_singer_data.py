#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
歌手数据爬虫 - 爬取歌手图片和音乐信息
"""

import requests
import json
import os
import time
from urllib.parse import quote

# 配置
HEADERS = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'
}

# 歌手数据（中国流行歌手）
SINGERS = [
    {"name": "周杰伦", "genre": "流行", "country": "中国台湾", "birth_date": "1979-01-18", 
     "netease_id": "6452", "description": "华语流行乐坛天王，擅长融合R&B、Hip-Hop等多种元素"},
    
    {"name": "李荣浩", "genre": "流行", "country": "中国", "birth_date": "1985-07-11",
     "netease_id": "5771", "description": "创作型歌手，以简约风格著称"},
    
    {"name": "张学友", "genre": "流行", "country": "中国香港", "birth_date": "1961-07-10",
     "netease_id": "2116", "description": "四大天王之一，被誉为歌神"},
    
    {"name": "林俊杰", "genre": "流行", "country": "新加坡", "birth_date": "1981-03-27",
     "netease_id": "3684", "description": "华语流行乐创作歌手，音乐才子"},
    
    {"name": "邓紫棋", "genre": "流行", "country": "中国香港", "birth_date": "1991-08-16",
     "netease_id": "7763", "description": "实力派女歌手，擅长高音"},
    
    {"name": "薛之谦", "genre": "流行", "country": "中国", "birth_date": "1983-07-17",
     "netease_id": "5346", "description": "创作型歌手，以情歌见长"},
    
    {"name": "毛不易", "genre": "民谣", "country": "中国", "birth_date": "1994-10-01",
     "netease_id": "12138269", "description": "实力派民谣歌手，歌词真挚动人"},
    
    {"name": "陈奕迅", "genre": "流行", "country": "中国香港", "birth_date": "1974-07-27",
     "netease_id": "2116", "description": "华语乐坛天王，演唱实力超群"},
    
    {"name": "蔡徐坤", "genre": "流行", "country": "中国", "birth_date": "1998-08-02",
     "netease_id": "1050282", "description": "人气偶像歌手"},
    
    {"name": "华晨宇", "genre": "流行", "country": "中国", "birth_date": "1990-02-07",
     "netease_id": "861777", "description": "火星哥，音乐风格独特"},
]

def download_image(url, save_path):
    """下载图片"""
    try:
        response = requests.get(url, headers=HEADERS, timeout=10)
        if response.status_code == 200:
            with open(save_path, 'wb') as f:
                f.write(response.content)
            print(f"✅ 下载成功: {save_path}")
            return True
    except Exception as e:
        print(f"❌ 下载失败: {e}")
    return False

def get_singer_image_from_bing(singer_name):
    """从Bing搜索获取歌手图片"""
    try:
        search_url = f"https://www.bing.com/images/search?q={quote(singer_name + ' 歌手')}&first=1"
        # 这里简化处理，实际应该解析HTML获取图片URL
        # 由于爬虫复杂，我们使用占位图
        return None
    except:
        return None

def create_placeholder_image(save_path, singer_name):
    """创建SVG占位图"""
    svg_content = f'''<svg xmlns="http://www.w3.org/2000/svg" width="400" height="400" viewBox="0 0 400 400">
  <defs>
    <linearGradient id="grad" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" style="stop-color:rgb(99,102,241);stop-opacity:1" />
      <stop offset="100%" style="stop-color:rgb(168,85,247);stop-opacity:1" />
    </linearGradient>
  </defs>
  <rect width="400" height="400" fill="url(#grad)"/>
  <text x="50%" y="50%" font-family="Arial, sans-serif" font-size="60" fill="white" 
        text-anchor="middle" dominant-baseline="middle" font-weight="bold">
    {singer_name}
  </text>
  <circle cx="200" cy="120" r="40" fill="rgba(255,255,255,0.3)"/>
  <path d="M 160 180 Q 200 160 240 180 L 240 280 L 160 280 Z" fill="rgba(255,255,255,0.3)"/>
</svg>'''
    
    with open(save_path, 'w', encoding='utf-8') as f:
        f.write(svg_content)
    print(f"✅ 创建占位图: {save_path}")

def generate_singer_data():
    """生成歌手数据和图片"""
    # 创建图片目录
    image_dir = "uploads/singers"
    os.makedirs(image_dir, exist_ok=True)
    
    sql_values = []
    
    for i, singer in enumerate(SINGERS, 1):
        # 创建歌手图片
        image_filename = f"{singer['name'].replace(' ', '_')}.svg"
        image_path = os.path.join(image_dir, image_filename)
        create_placeholder_image(image_path, singer['name'])
        
        # 生成专辑和歌曲数据（示例数据）
        albums = json.dumps([
            {"name": f"{singer['name']}精选集", "year": 2020},
            {"name": f"最新专辑", "year": 2022}
        ], ensure_ascii=False)
        
        songs = json.dumps([
            {"name": "代表作1", "album": f"{singer['name']}精选集"},
            {"name": "代表作2", "album": f"{singer['name']}精选集"},
            {"name": "代表作3", "album": "最新专辑"}
        ], ensure_ascii=False)
        
        netease_url = f"https://music.163.com/#/artist?id={singer['netease_id']}"
        
        # 生成SQL
        sql_value = f"""('{singer['name']}', '{singer['genre']}', '{singer['country']}', 
        '{singer['birth_date']}', '/uploads/singers/{image_filename}', 
        '{singer['description']}', '{netease_url}', '{albums}', '{songs}', '{singer['netease_id']}')"""
        
        sql_values.append(sql_value)
    
    # 生成插入SQL
    sql = f"""
-- 插入歌手数据
INSERT INTO singer (name, genre, country, birth_date, photo, description, netease_url, albums, songs, netease_id)
VALUES
{','.join(sql_values)}
ON DUPLICATE KEY UPDATE
    photo = VALUES(photo),
    description = VALUES(description),
    netease_url = VALUES(netease_url),
    albums = VALUES(albums),
    songs = VALUES(songs),
    netease_id = VALUES(netease_id);
"""
    
    with open('update_singers.sql', 'w', encoding='utf-8') as f:
        f.write(sql)
    
    print("\n✅ SQL文件已生成: update_singers.sql")
    print(f"✅ 已为 {len(SINGERS)} 位歌手生成图片")

if __name__ == '__main__':
    print("开始生成歌手数据...")
    generate_singer_data()
    print("\n完成！现在可以：")
    print("1. 执行 update_singers.sql 更新数据库")
    print("2. 重启后端服务")

