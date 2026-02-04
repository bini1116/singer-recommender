#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Spotify API 集成 - 获取音乐特征数据
使用 Spotify Web API 获取歌曲的音频特征（tempo, energy, danceability等）
"""

import requests
import json
import base64
import time
from datetime import datetime

class SpotifyAPI:
    """Spotify API 封装"""

    def __init__(self, client_id=None, client_secret=None):
        """
        初始化 Spotify API
        需要在 https://developer.spotify.com/dashboard 注册应用获取凭证
        """
        self.client_id = client_id or "YOUR_CLIENT_ID"  # 需要替换
        self.client_secret = client_secret or "YOUR_CLIENT_SECRET"  # 需要替换
        self.base_url = 'https://api.spotify.com/v1'
        self.token = None
        self.token_expires = 0

    def get_access_token(self):
        """获取访问令牌"""
        if self.token and time.time() < self.token_expires:
            return self.token

        auth_url = 'https://accounts.spotify.com/api/token'
        auth_header = base64.b64encode(
            f"{self.client_id}:{self.client_secret}".encode()
        ).decode()

        headers = {
            'Authorization': f'Basic {auth_header}',
            'Content-Type': 'application/x-www-form-urlencoded'
        }

        data = {'grant_type': 'client_credentials'}

        try:
            response = requests.post(auth_url, headers=headers, data=data, timeout=10)
            if response.status_code == 200:
                result = response.json()
                self.token = result['access_token']
                self.token_expires = time.time() + result['expires_in'] - 60
                return self.token
        except Exception as e:
            print(f"❌ 获取访问令牌失败: {e}")
        return None

    def search_track(self, query, limit=10):
        """搜索歌曲"""
        token = self.get_access_token()
        if not token:
            return []

        url = f"{self.base_url}/search"
        headers = {'Authorization': f'Bearer {token}'}
        params = {
            'q': query,
            'type': 'track',
            'limit': limit
        }

        try:
            response = requests.get(url, headers=headers, params=params, timeout=10)
            if response.status_code == 200:
                data = response.json()
                return data.get('tracks', {}).get('items', [])
        except Exception as e:
            print(f"❌ 搜索歌曲失败: {e}")
        return []

    def get_audio_features(self, track_id):
        """获取歌曲的音频特征"""
        token = self.get_access_token()
        if not token:
            return None

        url = f"{self.base_url}/audio-features/{track_id}"
        headers = {'Authorization': f'Bearer {token}'}

        try:
            response = requests.get(url, headers=headers, timeout=10)
            if response.status_code == 200:
                return response.json()
        except Exception as e:
            print(f"❌ 获取音频特征失败: {e}")
        return None

    def get_artist_top_tracks(self, artist_id, country='US'):
        """获取艺人热门歌曲"""
        token = self.get_access_token()
        if not token:
            return []

        url = f"{self.base_url}/artists/{artist_id}/top-tracks"
        headers = {'Authorization': f'Bearer {token}'}
        params = {'country': country}

        try:
            response = requests.get(url, headers=headers, params=params, timeout=10)
            if response.status_code == 200:
                data = response.json()
                return data.get('tracks', [])
        except Exception as e:
            print(f"❌ 获取艺人热门歌曲失败: {e}")
        return []

    def get_recommendations(self, seed_tracks=None, seed_artists=None, seed_genres=None,
                          target_features=None, limit=20):
        """
        获取推荐歌曲

        参数:
        - seed_tracks: 种子歌曲ID列表（最多5个）
        - seed_artists: 种子艺人ID列表（最多5个）
        - seed_genres: 种子流派列表（最多5个）
        - target_features: 目标音频特征字典，如 {'target_energy': 0.8, 'target_danceability': 0.7}
        - limit: 返回结果数量
        """
        token = self.get_access_token()
        if not token:
            return []

        url = f"{self.base_url}/recommendations"
        headers = {'Authorization': f'Bearer {token}'}

        params = {'limit': limit}

        if seed_tracks:
            params['seed_tracks'] = ','.join(seed_tracks[:5])
        if seed_artists:
            params['seed_artists'] = ','.join(seed_artists[:5])
        if seed_genres:
            params['seed_genres'] = ','.join(seed_genres[:5])

        if target_features:
            params.update(target_features)

        try:
            response = requests.get(url, headers=headers, params=params, timeout=10)
            if response.status_code == 200:
                data = response.json()
                return data.get('tracks', [])
        except Exception as e:
            print(f"❌ 获取推荐失败: {e}")
        return []

def extract_track_info(track):
    """提取歌曲信息"""
    return {
        'id': track['id'],
        'name': track['name'],
        'artist': ', '.join([artist['name'] for artist in track['artists']]),
        'artist_id': track['artists'][0]['id'] if track['artists'] else None,
        'album': track['album']['name'],
        'duration_ms': track['duration_ms'],
        'popularity': track['popularity'],
        'preview_url': track.get('preview_url'),
        'spotify_url': track['external_urls']['spotify']
    }

def demo_spotify_features():
    """演示 Spotify API 功能"""
    print("="*60)
    print("Spotify API 功能演示")
    print("="*60)
    print("\n⚠️  注意：需要先在 https://developer.spotify.com/dashboard 注册应用")
    print("   获取 Client ID 和 Client Secret，然后替换代码中的占位符\n")

    # 创建 API 实例
    api = SpotifyAPI()

    # 示例1：搜索歌曲
    print("\n1️⃣  搜索歌曲: 'Shape of You'")
    tracks = api.search_track('Shape of You', limit=3)
    if tracks:
        for i, track in enumerate(tracks, 1):
            info = extract_track_info(track)
            print(f"   {i}. {info['name']} - {info['artist']}")
            print(f"      流行度: {info['popularity']}, ID: {info['id']}")

    # 示例2：获取音频特征
    if tracks:
        track_id = tracks[0]['id']
        print(f"\n2️⃣  获取音频特征: {tracks[0]['name']}")
        features = api.get_audio_features(track_id)
        if features:
            print(f"   🎵 音频特征:")
            print(f"      - Tempo (节奏): {features['tempo']:.2f} BPM")
            print(f"      - Energy (能量): {features['energy']:.2f}")
            print(f"      - Danceability (可舞性): {features['danceability']:.2f}")
            print(f"      - Valence (情绪): {features['valence']:.2f}")
            print(f"      - Acousticness (原声): {features['acousticness']:.2f}")
            print(f"      - Instrumentalness (器乐): {features['instrumentalness']:.2f}")
            print(f"      - Liveness (现场感): {features['liveness']:.2f}")
            print(f"      - Speechiness (语音): {features['speechiness']:.2f}")
            print(f"      - Loudness (响度): {features['loudness']:.2f} dB")
            print(f"      - Key (调性): {features['key']}")
            print(f"      - Mode (模式): {'Major' if features['mode'] == 1 else 'Minor'}")

    # 示例3：获取推荐
    if tracks:
        print(f"\n3️⃣  基于 '{tracks[0]['name']}' 获取推荐")
        recommendations = api.get_recommendations(
            seed_tracks=[tracks[0]['id']],
            target_features={
                'target_energy': 0.8,
                'target_danceability': 0.7
            },
            limit=5
        )
        if recommendations:
            print(f"   推荐歌曲:")
            for i, track in enumerate(recommendations, 1):
                info = extract_track_info(track)
                print(f"   {i}. {info['name']} - {info['artist']}")

    print(f"\n{'='*60}")
    print("✅ 演示完成！")
    print("💡 提示：将这些音频特征用于推荐算法，可以实现基于音乐特征的智能推荐")
    print(f"{'='*60}\n")

if __name__ == '__main__':
    demo_spotify_features()
