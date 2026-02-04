#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
从Kaggle数据集导入中文歌手数据
数据集路径: dataset_east_asian/Top 100 artists/chinese_top100_artist.csv
"""

import csv
import json
import pymysql
import ast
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

DATASET_PATH = os.path.join(os.path.dirname(__file__), 'dataset_east_asian/Top 100 artists/chinese_top100_artist.csv')

def connect_db():
    try:
        conn = pymysql.connect(**DB_CONFIG)
        print("✅ 数据库连接成功")
        return conn
    except Exception as e:
        print(f"❌ 数据库连接失败: {e}")
        return None

def parse_genre(genres_str):
    """解析流派字符串，返回主要流派"""
    try:
        genres = ast.literal_eval(genres_str)
        if not genres:
            return 'Pop'
        
        # 简单的流派映射逻辑
        # 优先匹配更具体的流派
        all_genres = ' '.join(genres).lower()
        
        if 'rock' in all_genres: return 'Rock'
        if 'r&b' in all_genres or 'rnb' in all_genres: return 'R&B'
        if 'hip hop' in all_genres or 'rap' in all_genres: return 'Hip-Hop'
        if 'jazz' in all_genres: return 'Jazz'
        if 'folk' in all_genres: return 'Folk'
        if 'electronic' in all_genres or 'edm' in all_genres: return 'Electronic'
        if 'classical' in all_genres: return 'Classical'
        if 'metal' in all_genres: return 'Metal'
        if 'blues' in all_genres: return 'Blues'
        if 'country' in all_genres: return 'Country'
        
        # 默认归类为 Pop
        return 'Pop'
    except Exception as e:
        print(f"⚠️ 流派解析失败: {genres_str}, 错误: {e}")
        return 'Pop'

def import_data():
    if not os.path.exists(DATASET_PATH):
        print(f"❌ 数据集文件不存在: {DATASET_PATH}")
        return

    conn = connect_db()
    if not conn:
        return

    cursor = conn.cursor()
    success_count = 0
    skip_count = 0

    print(f"\n开始从 {DATASET_PATH} 导入数据...")

    try:
        with open(DATASET_PATH, 'r', encoding='utf-8') as f:
            reader = csv.DictReader(f)
            for row in reader:
                name = row.get('artist_name', '').strip()
                if not name:
                    continue

                popularity = row.get('popularity', '0')
                followers = row.get('followers', '0')
                genres_raw = row.get('genres', '[]')
                top_track = row.get('top_track', '')
                album = row.get('top_track_album', '')
                artist_link = row.get('artist_link', '')

                # 解析流派
                genre = parse_genre(genres_raw)
                
                # 构建描述
                description = f"Spotify Popularity: {popularity}\nFollowers: {followers}\nGenres: {genres_raw}\nSpotify Link: {artist_link}"

                # 构建热门歌曲 (单首)
                top_tracks = []
                if top_track:
                    top_tracks.append({
                        'name': top_track,
                        'album': album,
                        'lyric': '' # 数据集无歌词
                    })

                # 检查是否存在
                cursor.execute("SELECT id FROM singer WHERE name = %s", (name,))
                existing = cursor.fetchone()

                if existing:
                    # 更新
                    # 注意：这里我们只更新必要的字段，或者选择不更新如果已有数据更丰富
                    # 考虑到之前可能只是名字占位，这里我们补充信息
                    # 但如果已经有 description 且不为空，可能不应该覆盖？
                    # 简单起见，我们更新所有信息，除了 avatar (不在此脚本处理)
                    update_sql = """
                        UPDATE singer SET
                            description = %s,
                            genre = %s,
                            top_tracks = %s,
                            update_time = %s
                        WHERE name = %s
                    """
                    cursor.execute(update_sql, (
                        description,
                        genre,
                        json.dumps(top_tracks, ensure_ascii=False),
                        datetime.now(),
                        name
                    ))
                    # print(f"   🔄 更新: {name}")
                    success_count += 1
                else:
                    # 插入
                    insert_sql = """
                        INSERT INTO singer (
                            name, description, country, genre,
                            top_tracks, similar_artists, lyrics,
                            create_time, update_time
                        ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
                    """
                    cursor.execute(insert_sql, (
                        name,
                        description,
                        'China', # 默认为中国歌手
                        genre,
                        json.dumps(top_tracks, ensure_ascii=False),
                        json.dumps([], ensure_ascii=False), # 无相似歌手数据
                        json.dumps([], ensure_ascii=False), # 无歌词数据
                        datetime.now(),
                        datetime.now()
                    ))
                    print(f"   ✅ 插入: {name}")
                    success_count += 1

        conn.commit()
        print(f"\n✅ 导入完成! 共处理 {success_count} 条记录")

    except Exception as e:
        print(f"\n❌ 导入过程中出错: {e}")
        conn.rollback()
    finally:
        cursor.close()
        conn.close()

if __name__ == '__main__':
    import_data()
