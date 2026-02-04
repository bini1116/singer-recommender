#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
从Kaggle数据集 (Top 1000 Tracks) 导入更多中文歌手数据
数据集路径: dataset_east_asian/Top 1000 tracks/chinese_top1000_tracks.csv
"""

import csv
import json
import pymysql
import os
from datetime import datetime

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'singer_db',
    'charset': 'utf8mb4'
}

DATASET_PATH = os.path.join(os.path.dirname(__file__), 'dataset_east_asian/Top 1000 tracks/chinese_top1000_tracks.csv')

def connect_db():
    try:
        conn = pymysql.connect(**DB_CONFIG)
        print("✅ 数据库连接成功")
        return conn
    except Exception as e:
        print(f"❌ 数据库连接失败: {e}")
        return None

def import_data():
    if not os.path.exists(DATASET_PATH):
        print(f"❌ 数据集文件不存在: {DATASET_PATH}")
        return

    conn = connect_db()
    if not conn:
        return

    cursor = conn.cursor()
    
    # 1. 预处理数据：按歌手聚合歌曲
    artist_data = {}
    print(f"\n开始解析 {DATASET_PATH} ...")
    
    try:
        with open(DATASET_PATH, 'r', encoding='utf-8') as f:
            reader = csv.DictReader(f)
            for row in reader:
                artist_name = row.get('artist_name', '').strip()
                if not artist_name:
                    continue
                    
                song_name = row.get('song_name', '')
                album_name = row.get('album_name', '')
                # popularity = row.get('popularity', '0')
                
                if artist_name not in artist_data:
                    artist_data[artist_name] = {
                        'tracks': []
                    }
                
                # 添加歌曲信息
                artist_data[artist_name]['tracks'].append({
                    'name': song_name,
                    'album': album_name,
                    'lyric': ''
                })

        print(f"解析完成，共找到 {len(artist_data)} 位歌手")

        # 2. 导入数据库
        success_count = 0
        update_count = 0
        
        for name, data in artist_data.items():
            # 检查是否存在
            cursor.execute("SELECT id, top_tracks FROM singer WHERE name = %s", (name,))
            existing = cursor.fetchone()

            tracks_json = json.dumps(data['tracks'][:20], ensure_ascii=False) # 最多存20首

            if existing:
                # 如果已存在，我们可以选择是否合并歌曲列表
                # 这里简单起见，如果现有列表为空，则更新；否则跳过（假设已有数据更精准）
                singer_id, current_tracks_json = existing
                
                current_tracks = []
                if current_tracks_json:
                    try:
                        current_tracks = json.loads(current_tracks_json)
                    except:
                        pass
                
                if not current_tracks:
                    cursor.execute("UPDATE singer SET top_tracks = %s, update_time = %s WHERE id = %s", 
                                  (tracks_json, datetime.now(), singer_id))
                    update_count += 1
                    # print(f"   🔄 更新歌曲: {name}")
                
            else:
                # 插入新歌手
                insert_sql = """
                    INSERT INTO singer (
                        name, description, country, genre,
                        top_tracks, similar_artists, lyrics,
                        create_time, update_time
                    ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
                """
                cursor.execute(insert_sql, (
                    name,
                    "Imported from Top 1000 Tracks Dataset", # 默认描述
                    'China', 
                    'Pop', # 默认流派
                    tracks_json,
                    json.dumps([], ensure_ascii=False),
                    json.dumps([], ensure_ascii=False),
                    datetime.now(),
                    datetime.now()
                ))
                print(f"   ✅ 新增歌手: {name}")
                success_count += 1

        conn.commit()
        print(f"\n✅ 导入完成!")
        print(f"   - 新增歌手: {success_count}")
        print(f"   - 更新歌手: {update_count}")
        print(f"   - 总歌手数: {len(artist_data)}")

    except Exception as e:
        print(f"\n❌ 导入过程中出错: {e}")
        conn.rollback()
    finally:
        cursor.close()
        conn.close()

if __name__ == '__main__':
    import_data()
