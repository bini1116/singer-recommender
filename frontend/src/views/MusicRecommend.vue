<template>
  <div class="music-recommend-container">
    <div class="section-header">
      <h2>🎵 音乐推荐实验室</h2>
      <p class="subtitle">基于音频特征（能量、节奏、情绪）的智能推荐</p>
    </div>

    <!-- 场景选择 -->
    <div class="scenario-selector">
      <div 
        v-for="scene in scenarios" 
        :key="scene.value"
        :class="['scene-card', { active: currentScenario === scene.value }]"
        @click="changeScenario(scene.value)"
      >
        <div class="scene-icon">{{ scene.icon }}</div>
        <div class="scene-name">{{ scene.name }}</div>
        <div class="scene-desc">{{ scene.desc }}</div>
      </div>
    </div>

    <!-- 推荐列表 -->
    <div class="recommend-grid" v-loading="loading">
      <div v-for="track in tracks" :key="track.id" class="track-card">
        <div class="track-cover">
          <img 
            :src="getCoverUrl(track.coverUrl)" 
            :alt="track.trackName" 
            loading="lazy"
            @error="handleCoverError"
          >
          <div class="play-overlay" @click.stop="findSimilar(track)">
            <span class="play-icon">▶</span>
          </div>
          <div class="genre-tag">{{ track.genre }}</div>
        </div>
        
        <div class="track-info">
          <h3 class="track-name" :title="track.trackName">{{ track.trackName }}</h3>
          <p class="artist-name">{{ track.artistName }}</p>
          
          <div class="feature-tags">
            <span class="tag" :class="getEnergyClass(track.energy)">
              ⚡ 能量 {{ Math.round(track.energy * 100) }}%
            </span>
            <span class="tag" :class="getValenceClass(track.valence)">
              😊 情绪 {{ Math.round(track.valence * 100) }}%
            </span>
          </div>
          
          <div class="recommend-reason">
            💡 {{ track.recommendReason }}
          </div>
          
          <!-- 相似推荐按钮 -->
          <button class="similar-btn" @click.stop="findSimilar(track)">
            找相似歌曲
          </button>
        </div>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div v-if="!loading && tracks.length === 0" class="empty-state">
      暂无推荐数据
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tracks = ref([])
const currentScenario = ref('random')

const scenarios = [
  { name: '随机漫游', value: 'random', icon: '🎲', desc: '探索未知的音乐世界' },
  { name: '运动时刻', value: 'workout', icon: '💪', desc: '高能量、快节奏' },
  { name: '专注学习', value: 'study', icon: '📚', desc: '安静、专注、低干扰' },
  { name: '派对狂欢', value: 'party', icon: '🎉', desc: '动感、快乐、可舞动' },
  { name: '助眠放松', value: 'sleep', icon: '🌙', desc: '舒缓、平静、低能量' }
]

const getCoverUrl = (url) => {
  if (!url) return '/avatar/singer_default.svg'
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? url : `/${url}`
}

const handleCoverError = (event) => {
  const target = event?.target
  if (!target) return
  target.onerror = null
  target.src = '/avatar/singer_default.svg'
}

const getEnergyClass = (val) => {
  if (val > 0.8) return 'high'
  if (val > 0.5) return 'medium'
  return 'low'
}

const getValenceClass = (val) => {
  if (val > 0.7) return 'happy'
  if (val > 0.4) return 'neutral'
  return 'sad'
}

const fetchTracks = async (type) => {
  loading.value = true
  try {
    let url = '/music/random'
    if (type && type !== 'random') {
      url = `/music/scenario/${type}`
    }
    
    const res = await request.get(url)
    if (res.code === 200) {
      tracks.value = res.data
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取推荐失败')
  } finally {
    loading.value = false
  }
}

const changeScenario = (type) => {
  currentScenario.value = type
  fetchTracks(type)
}

const findSimilar = async (track) => {
  loading.value = true
  try {
    const res = await request.get(`/music/recommend/${track.id}`)
    if (res.code === 200) {
      tracks.value = res.data
      currentScenario.value = '' // 清除场景选中状态
      ElMessage.success(`正在播放基于 "${track.trackName}" 的推荐列表`)
    }
  } catch (error) {
    ElMessage.error('获取相似推荐失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchTracks('random')
})
</script>

<style scoped>
.music-recommend-container {
  max-width: 1400px;
  margin: 0 auto;
  min-height: 100vh;
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
  color: #fff;
}

.section-header {
  text-align: center;
  margin-bottom: 60px;
}

.section-header h2 {
  font-size: 48px;
  font-weight: 800;
  margin: 0 0 16px;
  background: linear-gradient(to right, #fff, #a5f3fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 30px rgba(165, 243, 252, 0.3);
}

.subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 300;
  letter-spacing: 1px;
}

/* 场景选择器 */
.scenario-selector {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 50px;
  flex-wrap: wrap;
}

.scene-card {
  position: relative;
  width: 160px;
  padding: 24px 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
  text-align: center;
  overflow: hidden;
}

.scene-card:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.4);
  box-shadow: 0 10px 40px -10px rgba(0, 0, 0, 0.2);
}

.scene-card.active {
  background: rgba(0, 210, 255, 0.1);
  border-color: #00d2ff;
  box-shadow: 0 0 30px rgba(0, 210, 255, 0.2);
  color: #fff;
}

.scene-icon {
  font-size: 32px;
  margin-bottom: 12px;
  filter: drop-shadow(0 0 10px rgba(255, 255, 255, 0.3));
}

.scene-name {
  font-weight: 700;
  font-size: 16px;
  margin-bottom: 8px;
  color: #fff;
}

.scene-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.4;
}

/* 推荐网格 */
.recommend-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 30px;
}

.track-card {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.4s ease;
  backdrop-filter: blur(12px);
  display: flex;
  flex-direction: column;
}

.track-card:hover {
  transform: translateY(-8px) scale(1.02);
  border-color: rgba(255, 255, 255, 0.4);
  box-shadow: 0 20px 40px -10px rgba(0, 0, 0, 0.2);
}

.track-cover {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  overflow: hidden;
}

.track-cover img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.track-card:hover .track-cover img {
  transform: scale(1.1);
}

.play-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  backdrop-filter: blur(2px);
}

.track-card:hover .play-overlay {
  opacity: 1;
}

.play-icon {
  font-size: 48px;
  color: #fff;
  cursor: pointer;
  filter: drop-shadow(0 0 10px rgba(0, 0, 0, 0.5));
  transition: transform 0.2s;
}

.play-icon:hover {
  transform: scale(1.1);
  color: #00d2ff;
}

.genre-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(0, 0, 0, 0.6);
  color: #a5f3fc;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(4px);
}

.track-info {
  padding: 20px;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.track-name {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 6px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #fff;
}

.artist-name {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 16px 0;
}

.feature-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.tag {
  font-size: 11px;
  padding: 4px 8px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.tag.high { color: #ff4d4d; background: rgba(255, 77, 77, 0.15); border-color: rgba(255, 77, 77, 0.3); }
.tag.medium { color: #ffaa00; background: rgba(255, 170, 0, 0.15); border-color: rgba(255, 170, 0, 0.3); }
.tag.low { color: #00d2ff; background: rgba(0, 210, 255, 0.15); border-color: rgba(0, 210, 255, 0.3); }

.tag.happy { color: #00ff88; background: rgba(0, 255, 136, 0.15); border-color: rgba(0, 255, 136, 0.3); }
.tag.sad { color: #bd93f9; background: rgba(189, 147, 249, 0.15); border-color: rgba(189, 147, 249, 0.3); }

.recommend-reason {
  font-size: 13px;
  color: #93c5fd;
  margin-top: auto;
  margin-bottom: 16px;
  background: rgba(59, 130, 246, 0.15);
  padding: 10px;
  border-radius: 8px;
  border-left: 3px solid #3b82f6;
  line-height: 1.4;
}

.similar-btn {
  width: 100%;
  padding: 10px;
  border: 1px solid rgba(0, 210, 255, 0.3);
  color: #00d2ff;
  background: rgba(0, 210, 255, 0.05);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 600;
}

.similar-btn:hover {
  background: rgba(0, 210, 255, 0.2);
  border-color: #00d2ff;
  box-shadow: 0 0 15px rgba(0, 210, 255, 0.2);
  transform: translateY(-2px);
}

.empty-state {
  text-align: center;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 50px;
  font-size: 16px;
}

@media (max-width: 768px) {
  .section-header h2 {
    font-size: 32px;
  }
  
  .recommend-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  }
}
</style>
