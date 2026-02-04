#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
批量爬取并导入歌手数据到数据库
整合网易云音乐和QQ音乐的数据
"""

import json
import time
import random
import pymysql
from datetime import datetime
from crawl_netease_api import NeteaseMusicAPI, POPULAR_SINGERS as NETEASE_SINGERS
from crawl_qq_music_api import QQMusicAPI, POPULAR_SINGERS as QQ_SINGERS

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'singer_db',
    'charset': 'utf8mb4'
}

class SingerDataImporter:
    """歌手数据导入器"""

    def __init__(self):
        self.netease_api = NeteaseMusicAPI()
        self.qq_api = QQMusicAPI()
        self.connection = None

    def connect_db(self):
        """连接数据库"""
        try:
            self.connection = pymysql.connect(**DB_CONFIG)
            print("✅ 数据库连接成功")
            return True
        except Exception as e:
            print(f"❌ 数据库连接失败: {e}")
            return False

    def close_db(self):
        """关闭数据库连接"""
        if self.connection:
            self.connection.close()
            print("✅ 数据库连接已关闭")

    def crawl_netease_data(self, artist_name, netease_id=None):
        """爬取网易云音乐数据"""
        try:
            print(f"\n🎵 [网易云] 爬取: {artist_name}")

            # 搜索歌手
            if not netease_id:
                artist = self.netease_api.search_artist(artist_name)
                if not artist:
                    print(f"   ❌ 未找到歌手")
                    return None
                netease_id = artist.get('id')

            time.sleep(random.uniform(0.5, 1.0))

            # 获取详情
            artist_detail = self.netease_api.get_artist_detail(netease_id)
            time.sleep(random.uniform(0.5, 1.0))

            # 获取热门歌曲
            songs = self.netease_api.get_artist_songs(netease_id, limit=10)

            # 获取歌词
            top_tracks = []
            for song in songs[:5]:
                song_id = song.get('id')
                song_name = song.get('name')
                time.sleep(random.uniform(0.3, 0.8))
                lyric = self.netease_api.get_lyric(song_id)

                top_tracks.append({
                    'id': song_id,
                    'name': song_name,
                    'album': song.get('al', {}).get('name', ''),
                    'lyric': lyric[:500] if lyric else ''
                })

            time.sleep(random.uniform(0.5, 1.0))

            # 获取相似歌手
            similar = self.netease_api.get_similar_artists(netease_id)
            similar_artists = [
                {'id': a.get('id'), 'name': a.get('name')}
                for a in similar[:10]
            ]

            result = {
                'netease_id': str(netease_id),
                'netease_url': f'https://music.163.com/#/artist?id={netease_id}',
                'description': artist_detail.get('briefDesc', '') if artist_detail else '',
                'top_tracks': top_tracks,
                'similar_artists': similar_artists
            }

            print(f"   ✅ 成功 - 歌曲: {len(top_tracks)}, 相似: {len(similar_artists)}")
            return result

        except Exception as e:
            print(f"   ❌ 失败: {e}")
            return None

    def crawl_qq_data(self, artist_name, qq_mid=None):
        """爬取QQ音乐数据"""
        try:
            print(f"\n🎶 [QQ音乐] 爬取: {artist_name}")

            # 搜索歌手
            if not qq_mid:
                artist = self.qq_api.search_artist(artist_name)
                if not artist:
                    print(f"   ❌ 未找到歌手")
                    return None
                qq_mid = artist.get('singer_mid')

            time.sleep(random.uniform(0.5, 1.0))

            # 获取详情
            artist_detail = self.qq_api.get_artist_detail(qq_mid)
            time.sleep(random.uniform(0.5, 1.0))

            # 获取热门歌曲
            songs = self.qq_api.get_artist_songs(qq_mid, limit=10)

            # 获取歌词
            top_tracks = []
            for song_info in songs[:5]:
                song = song_info.get('songInfo', {})
                song_mid = song.get('mid')
                song_name = song.get('name')
                time.sleep(random.uniform(0.3, 0.8))
                lyric = self.qq_api.get_lyric(song_mid)

                album = song.get('album', {})
                top_tracks.append({
                    'mid': song_mid,
                    'name': song_name,
                    'album': album.get('name', ''),
                    'lyric': lyric[:500] if lyric else ''
                })

            time.sleep(random.uniform(0.5, 1.0))

            # 获取相似歌手
            similar = self.qq_api.get_similar_artists(qq_mid)
            similar_artists = [
                {'mid': a.get('singer_mid'), 'name': a.get('singer_name')}
                for a in similar[:10]
            ]

            # 提取歌手信息
            singer_info = artist_detail.get('singer_info', {}) if artist_detail else {}

            result = {
                'qq_music_id': qq_mid,
                'description': singer_info.get('desc', ''),
                'country': singer_info.get('country', ''),
                'genre': singer_info.get('genre', ''),
                'top_tracks': top_tracks,
                'similar_artists': similar_artists
            }

            print(f"   ✅ 成功 - 歌曲: {len(top_tracks)}, 相似: {len(similar_artists)}")
            return result

        except Exception as e:
            print(f"   ❌ 失败: {e}")
            return None

    def merge_singer_data(self, name, netease_data, qq_data):
        """合并两个平台的数据"""
        merged = {
            'name': name,
            'description': '',
            'country': '',
            'genre': '',
            'netease_id': '',
            'netease_url': '',
            'qq_music_id': '',
            'top_tracks': [],
            'similar_artists': [],
            'lyrics': []
        }

        # 合并网易云数据
        if netease_data:
            merged['netease_id'] = netease_data.get('netease_id', '')
            merged['netease_url'] = netease_data.get('netease_url', '')
            if netease_data.get('description'):
                merged['description'] = netease_data['description']
            merged['top_tracks'].extend(netease_data.get('top_tracks', []))
            merged['similar_artists'].extend(netease_data.get('similar_artists', []))

        # 合并QQ音乐数据
        if qq_data:
            merged['qq_music_id'] = qq_data.get('qq_music_id', '')
            if qq_data.get('description') and not merged['description']:
                merged['description'] = qq_data['description']
            if qq_data.get('country'):
                merged['country'] = qq_data['country']
            if qq_data.get('genre'):
                merged['genre'] = qq_data['genre']
            merged['top_tracks'].extend(qq_data.get('top_tracks', []))
            merged['similar_artists'].extend(qq_data.get('similar_artists', []))

        # 提取歌词
        for track in merged['top_tracks']:
            if track.get('lyric'):
                merged['lyrics'].append({
                    'song': track.get('name'),
                    'lyric': track.get('lyric')
                })

        return merged

    def insert_singer(self, singer_data):
        """插入歌手数据到数据库"""
        try:
            cursor = self.connection.cursor()

            # 检查歌手是否已存在
            check_sql = "SELECT id FROM singer WHERE name = %s"
            cursor.execute(check_sql, (singer_data['name'],))
            existing = cursor.fetchone()

            if existing:
                # 更新现有记录
                update_sql = """
                    UPDATE singer SET
                        description = %s,
                        country = %s,
                        genre = %s,
                        netease_id = %s,
                        netease_url = %s,
                        qq_music_id = %s,
                        top_tracks = %s,
                        similar_artists = %s,
                        lyrics = %s,
                        update_time = %s
                    WHERE name = %s
                """
                cursor.execute(update_sql, (
                    singer_data['description'][:500] if singer_data['description'] else None,
                    singer_data['country'] or None,
                    singer_data['genre'] or None,
                    singer_data['netease_id'] or None,
                    singer_data['netease_url'] or None,
                    singer_data['qq_music_id'] or None,
                    json.dumps(singer_data['top_tracks'], ensure_ascii=False),
                    json.dumps(singer_data['similar_artists'], ensure_ascii=False),
                    json.dumps(singer_data['lyrics'], ensure_ascii=False),
                    datetime.now(),
                    singer_data['name']
                ))
                print(f"   ✅ 更新成功: {singer_data['name']}")
            else:
                # 插入新记录
                insert_sql = """
                    INSERT INTO singer (
                        name, description, country, genre,
                        netease_id, netease_url, qq_music_id,
                        top_tracks, similar_artists, lyrics,
                        create_time, update_time
                    ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                """
                cursor.execute(insert_sql, (
                    singer_data['name'],
                    singer_data['description'][:500] if singer_data['description'] else None,
                    singer_data['country'] or None,
                    singer_data['genre'] or None,
                    singer_data['netease_id'] or None,
                    singer_data['netease_url'] or None,
                    singer_data['qq_music_id'] or None,
                    json.dumps(singer_data['top_tracks'], ensure_ascii=False),
                    json.dumps(singer_data['similar_artists'], ensure_ascii=False),
                    json.dumps(singer_data['lyrics'], ensure_ascii=False),
                    datetime.now(),
                    datetime.now()
                ))
                print(f"   ✅ 插入成功: {singer_data['name']}")

            self.connection.commit()
            cursor.close()
            return True

        except Exception as e:
            print(f"   ❌ 数据库操作失败: {e}")
            self.connection.rollback()
            return False

    def batch_import(self, singer_list, use_netease=True, use_qq=True):
        """批量导入歌手数据"""
        print(f"\n{'='*60}")
        print(f"开始批量导入歌手数据")
        print(f"{'='*60}")
        print(f"总数: {len(singer_list)} 位")
        print(f"网易云: {'✅' if use_netease else '❌'}")
        print(f"QQ音乐: {'✅' if use_qq else '❌'}")
        print(f"{'='*60}\n")

        success_count = 0
        failed_list = []

        for i, singer in enumerate(singer_list, 1):
            print(f"\n[{i}/{len(singer_list)}] {singer['name']}")
            print("-" * 50)

            netease_data = None
            qq_data = None

            # 爬取网易云数据
            if use_netease:
                netease_data = self.crawl_netease_data(
                    singer['name'],
                    singer.get('netease_id')
                )
                time.sleep(random.uniform(1.0, 2.0))

            # 爬取QQ音乐数据
            if use_qq:
                qq_data = self.crawl_qq_data(
                    singer['name'],
                    singer.get('qq_mid')
                )
                time.sleep(random.uniform(1.0, 2.0))

            # 如果两个平台都失败，跳过
            if not netease_data and not qq_data:
                print(f"   ⚠️  两个平台都未获取到数据，跳过")
                failed_list.append(singer['name'])
                continue

            # 合并数据
            merged_data = self.merge_singer_data(singer['name'], netease_data, qq_data)

            # 插入数据库
            if self.insert_singer(merged_data):
                success_count += 1
            else:
                failed_list.append(singer['name'])

            # 每5个歌手休息一下
            if i % 5 == 0:
                print(f"\n💤 休息 5 秒...")
                time.sleep(5)

        # 输出统计
        print(f"\n{'='*60}")
        print(f"✅ 批量导入完成！")
        print(f"{'='*60}")
        print(f"成功: {success_count}/{len(singer_list)}")
        print(f"失败: {len(failed_list)}/{len(singer_list)}")
        if failed_list:
            print(f"\n失败列表:")
            for name in failed_list:
                print(f"  - {name}")
        print(f"{'='*60}\n")

def main():
    """主函数"""
    import sys

    print("="*60)
    print("歌手数据批量导入工具")
    print("="*60)

    # 合并歌手列表（去重）
    all_singers = {}
    for singer in NETEASE_SINGERS:
        name = singer['name']
        if name not in all_singers:
            all_singers[name] = {'name': name}
        all_singers[name]['netease_id'] = singer.get('netease_id')

    for singer in QQ_SINGERS:
        name = singer['name']
        if name not in all_singers:
            all_singers[name] = {'name': name}
        all_singers[name]['qq_mid'] = singer.get('qq_mid')

    singer_list = list(all_singers.values())

    print(f"\n准备导入 {len(singer_list)} 位歌手的数据")
    print("\n⚠️  注意事项:")
    print("1. 网易云音乐需要先启动 NeteaseCloudMusicApi 服务")
    print("   GitHub: https://github.com/Binaryify/NeteaseCloudMusicApi")
    print("   启动命令: npm install && node app.js")
    print("2. 确保数据库已运行并执行了 add_music_features_v2.sql")
    print("3. 爬取过程较慢，请耐心等待")

    # 支持命令行参数
    if len(sys.argv) > 1:
        choice = sys.argv[1]
        print(f"\n使用命令行参数: {choice}")
    else:
        print("\n选择数据源:")
        print("1. 仅网易云音乐")
        print("2. 仅QQ音乐")
        print("3. 两者都用（推荐）")
        choice = input("\n请选择 (1/2/3，默认3): ").strip() or "3"

    use_netease = choice in ["1", "3"]
    use_qq = choice in ["2", "3"]

    if len(sys.argv) <= 1:
        print("\n按 Enter 开始导入...")
        input()

    # 创建导入器
    importer = SingerDataImporter()

    # 连接数据库
    if not importer.connect_db():
        print("❌ 无法连接数据库，程序退出")
        return

    try:
        # 批量导入
        importer.batch_import(singer_list, use_netease, use_qq)
    finally:
        # 关闭数据库连接
        importer.close_db()

if __name__ == '__main__':
    main()
