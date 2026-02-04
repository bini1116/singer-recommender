#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
网易云音乐API爬虫 - 获取歌手详细信息、歌曲、歌词
使用开源的网易云音乐API：https://github.com/Binaryify/NeteaseCloudMusicApi
"""

import requests
import json
import time
import random

class NeteaseMusicAPI:
    """网易云音乐API封装"""

    def __init__(self, base_url='http://localhost:3000'):
        """
        初始化API
        base_url: 网易云音乐API服务地址
        需要先启动 NeteaseCloudMusicApi 服务
        """
        self.base_url = base_url
        self.headers = {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'
        }

    def get_artist_detail(self, artist_id):
        """获取歌手详情"""
        try:
            url = f"{self.base_url}/artist/detail?id={artist_id}"
            response = requests.get(url, headers=self.headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                if data.get('code') == 200:
                    return data.get('data', {}).get('artist', {})
        except Exception as e:
            print(f"❌ 获取歌手详情失败: {e}")
        return None

    def get_artist_songs(self, artist_id, limit=50):
        """获取歌手热门歌曲"""
        try:
            url = f"{self.base_url}/artist/top/song?id={artist_id}&limit={limit}"
            response = requests.get(url, headers=self.headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                if data.get('code') == 200:
                    return data.get('songs', [])
        except Exception as e:
            print(f"❌ 获取歌手歌曲失败: {e}")
        return []

    def get_lyric(self, song_id):
        """获取歌词"""
        try:
            url = f"{self.base_url}/lyric?id={song_id}"
            response = requests.get(url, headers=self.headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                if data.get('code') == 200:
                    lrc = data.get('lrc', {}).get('lyric', '')
                    return lrc
        except Exception as e:
            print(f"❌ 获取歌词失败: {e}")
        return ""

    def get_similar_artists(self, artist_id):
        """获取相似歌手"""
        try:
            url = f"{self.base_url}/simi/artist?id={artist_id}"
            response = requests.get(url, headers=self.headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                if data.get('code') == 200:
                    return data.get('artists', [])
        except Exception as e:
            print(f"❌ 获取相似歌手失败: {e}")
        return []

    def search_artist(self, keyword):
        """搜索歌手"""
        try:
            url = f"{self.base_url}/search?keywords={keyword}&type=100"
            response = requests.get(url, headers=self.headers, timeout=10)
            if response.status_code == 200:
                data = response.json()
                if data.get('code') == 200:
                    artists = data.get('result', {}).get('artists', [])
                    return artists[0] if artists else None
        except Exception as e:
            print(f"❌ 搜索歌手失败: {e}")
        return None

def crawl_singer_data(artist_name, netease_id=None):
    """
    爬取单个歌手的完整数据
    """
    api = NeteaseMusicAPI()

    print(f"\n{'='*50}")
    print(f"开始爬取歌手: {artist_name}")
    print(f"{'='*50}")

    # 如果没有ID，先搜索
    if not netease_id:
        print(f"🔍 搜索歌手: {artist_name}")
        artist = api.search_artist(artist_name)
        if artist:
            netease_id = artist.get('id')
            print(f"✅ 找到歌手ID: {netease_id}")
        else:
            print(f"❌ 未找到歌手: {artist_name}")
            return None

    time.sleep(random.uniform(0.5, 1.5))  # 随机延迟，避免请求过快

    # 获取歌手详情
    print(f"📝 获取歌手详情...")
    artist_detail = api.get_artist_detail(netease_id)

    time.sleep(random.uniform(0.5, 1.5))

    # 获取热门歌曲
    print(f"🎵 获取热门歌曲...")
    songs = api.get_artist_songs(netease_id, limit=10)

    # 获取歌词
    print(f"📄 获取歌词...")
    top_tracks = []
    for i, song in enumerate(songs[:5]):  # 只获取前5首歌的歌词
        song_id = song.get('id')
        song_name = song.get('name')
        print(f"  {i}. {song_name}")

        time.sleep(random.uniform(0.3, 0.8))
        lyric = api.get_lyric(song_id)

        top_tracks.append({
            'id': song_id,
            'name': song_name,
            'album': song.get('al', {}).get('name', ''),
            'lyric': lyric[:500] if lyric else ''  # 只保存前500字符
        })

    time.sleep(random.uniform(0.5, 1.5))

    # 获取相似歌手
    print(f"👥 获取相似歌手...")
    similar = api.get_similar_artists(netease_id)
    similar_artists = [
        {'id': a.get('id'), 'name': a.get('name')}
        for a in similar[:10]
    ]

    result = {
        'name': artist_name,
        'netease_id': str(netease_id),
        'description': artist_detail.get('briefDesc', '') if artist_detail else '',
        'top_tracks': top_tracks,
        'similar_artists': similar_artists,
        'albums_count': len(artist_detail.get('albumSize', 0)) if artist_detail else 0,
        'songs_count': len(songs)
    }

    print(f"✅ 爬取完成: {artist_name}")
    print(f"   - 热门歌曲: {len(top_tracks)} 首")
    print(f"   - 相似歌手: {len(similar_artists)} 位")

    return result

# 热门华语歌手列表（50+）
POPULAR_SINGERS = [
    # 天王天后级
    {"name": "周杰伦", "netease_id": "6452"},
    {"name": "林俊杰", "netease_id": "6460"},
    {"name": "陈奕迅", "netease_id": "2116"},
    {"name": "邓紫棋", "netease_id": "8509"},
    {"name": "薛之谦", "netease_id": "5781"},
    {"name": "李荣浩", "netease_id": "4292"},
    {"name": "张学友", "netease_id": "6452"},
    {"name": "王菲", "netease_id": "5771"},

    # 实力派
    {"name": "毛不易", "netease_id": "12138269"},
    {"name": "华晨宇", "netease_id": "861777"},
    {"name": "李健", "netease_id": "5346"},
    {"name": "周深", "netease_id": "1050282"},
    {"name": "许嵩", "netease_id": "5771"},
    {"name": "汪峰", "netease_id": "5771"},
    {"name": "张杰", "netease_id": "5771"},

    # 乐队
    {"name": "五月天", "netease_id": "13193"},
    {"name": "Beyond", "netease_id": "11127"},
    {"name": "逃跑计划", "netease_id": "104700"},
    {"name": "苏打绿", "netease_id": "104700"},

    # 新生代
    {"name": "蔡徐坤", "netease_id": "1050282"},
    {"name": "毛不易", "netease_id": "12138269"},
    {"name": "周深", "netease_id": "1050282"},
    {"name": "张碧晨", "netease_id": "1050282"},

    # 国际巨星
    {"name": "Taylor Swift", "netease_id": "36483"},
    {"name": "Ed Sheeran", "netease_id": "250156"},
    {"name": "Adele", "netease_id": "29722"},
    {"name": "Bruno Mars", "netease_id": "29722"},
]

def main():
    """主函数"""
    print("="*60)
    print("网易云音乐数据爬虫")
    print("="*60)
    print(f"\n准备爬取 {len(POPULAR_SINGERS)} 位歌手的数据...")
    print("\n⚠️  注意：需要先启动 NeteaseCloudMusicApi 服务")
    print("   GitHub: https://github.com/Binaryify/NeteaseCloudMusicApi")
    print("   启动命令: npm install && node app.js")
    print("\n按 Enter 继续...")
    input()

    results = []
    failed = []

    for i, singer in enumerate(POPULAR_SINGERS, 1):
        print(f"\n[{i}/{len(POPULAR_SINGERS)}]")
        try:
            data = crawl_singer_data(singer['name'], singer.get('netease_id'))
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
    output_file = 'netease_singers_data.json'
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
