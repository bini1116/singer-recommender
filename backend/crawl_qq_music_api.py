#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
QQ音乐API爬虫 - 获取歌手详细信息、歌曲、歌词
"""

import requests
import json
import time
import random
import hashlib

class QQMusicAPI:
    """QQ音乐API封装"""

    def __init__(self):
        """初始化API"""
        self.base_url = 'https://u.y.qq.com/cgi-bin/musicu.fcg'
        self.headers = {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
            'Referer': 'https://y.qq.com/'
        }

    def search_artist(self, keyword):
        """搜索歌手"""
        try:
            url = 'https://c.y.qq.com/soso/fcgi-bin/client_search_cp'
            params = {
                'ct': '24',
                'qqmusic_ver': '1298',
                'new_json': '1',
                'remoteplace': 'txt.yqq.singer',
                'searchid': '0',
                't': '2',  # 2表示搜索歌手
                'aggr': '1',
                'cr': '1',
                'catZhida': '1',
                'lossless': '0',
                'flag_qc': '0',
                'p': '1',
                'n': '10',
                'w': keyword,
                'format': 'json'
            }
            response = requests.get(url, params=params, headers=self.headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                singers = data.get('data', {}).get('singer', {}).get('list', [])
                return singers[0] if singers else None
        except Exception as e:
            print(f"❌ 搜索歌手失败: {e}")
        return None

    def get_artist_detail(self, singer_mid):
        """获取歌手详情"""
        try:
            data = {
                "comm": {"ct": 24, "cv": 0},
                "singerInfo": {
                    "module": "Music.SingerInfoServer",
                    "method": "get_singer_detail_info",
                    "param": {
                        "sort": 5,
                        "singermid": singer_mid,
                        "sin": 0,
                        "num": 10
                    }
                }
            }
            response = requests.post(
                self.base_url,
                data=json.dumps(data),
                headers=self.headers,
                timeout=10
            )
            if response.status_code == 200:
                result = response.json()
                return result.get('singerInfo', {}).get('data', {})
        except Exception as e:
            print(f"❌ 获取歌手详情失败: {e}")
        return None

    def get_artist_songs(self, singer_mid, limit=50):
        """获取歌手热门歌曲"""
        try:
            data = {
                "comm": {"ct": 24, "cv": 0},
                "singerSongList": {
                    "module": "Music.SingerSongServer",
                    "method": "GetSingerSongList",
                    "param": {
                        "singermid": singer_mid,
                        "order": 1,  # 1表示按热度排序
                        "begin": 0,
                        "num": limit
                    }
                }
            }
            response = requests.post(
                self.base_url,
                data=json.dumps(data),
                headers=self.headers,
                timeout=10
            )
            if response.status_code == 200:
                result = response.json()
                songs = result.get('singerSongList', {}).get('data', {}).get('songList', [])
                return songs
        except Exception as e:
            print(f"❌ 获取歌手歌曲失败: {e}")
        return []

    def get_lyric(self, song_mid):
        """获取歌词"""
        try:
            url = 'https://c.y.qq.com/lyric/fcgi-bin/fcg_query_lyric_new.fcg'
            params = {
                'songmid': song_mid,
                'format': 'json',
                'nobase64': '1'
            }
            headers = self.headers.copy()
            headers['Referer'] = 'https://y.qq.com/portal/player.html'

            response = requests.get(url, params=params, headers=headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                return data.get('lyric', '')
        except Exception as e:
            print(f"❌ 获取歌词失败: {e}")
        return ""

    def get_similar_artists(self, singer_mid):
        """获取相似歌手"""
        try:
            data = {
                "comm": {"ct": 24, "cv": 0},
                "simiSinger": {
                    "module": "Music.SingerInfoServer",
                    "method": "get_similar_singer_info",
                    "param": {
                        "singermid": singer_mid
                    }
                }
            }
            response = requests.post(
                self.base_url,
                data=json.dumps(data),
                headers=self.headers,
                timeout=10
            )
            if response.status_code == 200:
                result = response.json()
                singers = result.get('simiSinger', {}).get('data', {}).get('singers', [])
                return singers
        except Exception as e:
            print(f"❌ 获取相似歌手失败: {e}")
        return []

def crawl_singer_data(artist_name, qq_mid=None):
    """
    爬取单个歌手的完整数据
    """
    api = QQMusicAPI()

    print(f"\n{'='*50}")
    print(f"开始爬取歌手: {artist_name}")
    print(f"{'='*50}")

    # 如果没有MID，先搜索
    if not qq_mid:
        print(f"🔍 搜索歌手: {artist_name}")
        artist = api.search_artist(artist_name)
        if artist:
            qq_mid = artist.get('singer_mid')
            print(f"✅ 找到歌手MID: {qq_mid}")
        else:
            print(f"❌ 未找到歌手: {artist_name}")
            return None

    time.sleep(random.uniform(0.5, 1.5))  # 随机延迟，避免请求过快

    # 获取歌手详情
    print(f"📝 获取歌手详情...")
    artist_detail = api.get_artist_detail(qq_mid)

    time.sleep(random.uniform(0.5, 1.5))

    # 获取热门歌曲
    print(f"🎵 获取热门歌曲...")
    songs = api.get_artist_songs(qq_mid, limit=10)

    # 获取歌词
    print(f"📄 获取歌词...")
    top_tracks = []
    for i, song_info in enumerate(songs[:5]):  # 只获取前5首歌的歌词
        song = song_info.get('songInfo', {})
        song_mid = song.get('mid')
        song_name = song.get('name')
        print(f"  {i+1}. {song_name}")

        time.sleep(random.uniform(0.3, 0.8))
        lyric = api.get_lyric(song_mid)

        album = song.get('album', {})
        top_tracks.append({
            'mid': song_mid,
            'name': song_name,
            'album': album.get('name', ''),
            'lyric': lyric[:500] if lyric else ''  # 只保存前500字符
        })

    time.sleep(random.uniform(0.5, 1.5))

    # 获取相似歌手
    print(f"👥 获取相似歌手...")
    similar = api.get_similar_artists(qq_mid)
    similar_artists = [
        {'mid': a.get('singer_mid'), 'name': a.get('singer_name')}
        for a in similar[:10]
    ]

    # 提取歌手信息
    singer_info = artist_detail.get('singer_info', {}) if artist_detail else {}

    result = {
        'name': artist_name,
        'qq_mid': qq_mid,
        'description': singer_info.get('desc', ''),
        'country': singer_info.get('country', ''),
        'genre': singer_info.get('genre', ''),
        'top_tracks': top_tracks,
        'similar_artists': similar_artists,
        'songs_count': len(songs)
    }

    print(f"✅ 爬取完成: {artist_name}")
    print(f"   - 热门歌曲: {len(top_tracks)} 首")
    print(f"   - 相似歌手: {len(similar_artists)} 位")

    return result

# 热门华语歌手列表（50+）
POPULAR_SINGERS = [
    # 天王天后级
    {"name": "周杰伦", "qq_mid": "0025NhlN2yWrP4"},
    {"name": "林俊杰", "qq_mid": "001BLpXF2DyJe2"},
    {"name": "陈奕迅", "qq_mid": "003Nz2So3XXYek"},
    {"name": "邓紫棋", "qq_mid": "002fNbSz1OGvR4"},
    {"name": "薛之谦", "qq_mid": "003fA5G40k6hKc"},
    {"name": "李荣浩", "qq_mid": "001Qu4I30eVFYb"},
    {"name": "张学友", "qq_mid": "003fA5G40k6hKc"},
    {"name": "王菲", "qq_mid": "000cK0Cy3XX5rJ"},

    # 实力派
    {"name": "毛不易"},
    {"name": "华晨宇"},
    {"name": "李健"},
    {"name": "周深"},
    {"name": "许嵩"},
    {"name": "汪峰"},
    {"name": "张杰"},
    {"name": "田馥甄"},
    {"name": "孙燕姿"},
    {"name": "梁静茹"},

    # 乐队
    {"name": "五月天"},
    {"name": "Beyond"},
    {"name": "逃跑计划"},
    {"name": "苏打绿"},
    {"name": "海龟先生"},
    {"name": "新裤子"},

    # 新生代
    {"name": "蔡徐坤"},
    {"name": "张碧晨"},
    {"name": "吴青峰"},
    {"name": "毛不易"},
    {"name": "周深"},
    {"name": "刘宇宁"},
    {"name": "单依纯"},

    # 经典老歌手
    {"name": "邓丽君"},
    {"name": "刘德华"},
    {"name": "张国荣"},
    {"name": "梅艳芳"},
    {"name": "罗大佑"},
    {"name": "齐秦"},
    {"name": "李宗盛"},

    # 国际巨星
    {"name": "Taylor Swift"},
    {"name": "Ed Sheeran"},
    {"name": "Adele"},
    {"name": "Bruno Mars"},
    {"name": "Maroon 5"},
    {"name": "Coldplay"},
    {"name": "The Weeknd"},
    {"name": "Ariana Grande"},
    {"name": "Justin Bieber"},
    {"name": "Billie Eilish"},
]

def main():
    """主函数"""
    print("="*60)
    print("QQ音乐数据爬虫")
    print("="*60)
    print(f"\n准备爬取 {len(POPULAR_SINGERS)} 位歌手的数据...")
    print("\n⚠️  注意：QQ音乐API可能有访问限制，请适当控制爬取速度")
    print("\n按 Enter 继续...")
    input()

    results = []
    failed = []

    for i, singer in enumerate(POPULAR_SINGERS, 1):
        print(f"\n[{i}/{len(POPULAR_SINGERS)}]")
        try:
            data = crawl_singer_data(singer['name'], singer.get('qq_mid'))
            if data:
                results.append(data)
            else:
                failed.append(singer['name'])
        except Exception as e:
            print(f"❌ 爬取失败: {singer['name']} - {e}")
            failed.append(singer['name'])

        # 每爬取5个歌手休息一下
        if i % 5 == 0:
            print(f"\n💤 休息 3 秒...")
            time.sleep(3)

    # 保存结果
    output_file = 'qq_music_singers_data.json'
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(results, f, ensure_ascii=False, indent=2)

    print(f"\n{'='*60}")
    print(f"✅ 爬取完成！")
    print(f"   - 成功: {len(results)} 位")
    print(f"   - 失败: {len(failed)} 位")
    if failed:
        print(f"   - 失败列表: {', '.join(failed)}")
    print(f"   - 数据已保存到: {output_file}")
    print(f"{'='*60}")

if __name__ == '__main__':
    main()
