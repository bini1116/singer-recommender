<template>
  <div class="recommend-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-glow"></div>
      <h1 class="main-title">
        <span class="title-icon">✨</span>
        <span class="title-text">智能推荐引擎</span>
      </h1>
      <p class="subtitle">基于先进算法，为您发现音乐宇宙中的璀璨星辰</p>
    </div>

    <!-- 算法选择器 - 重新设计 -->
    <div class="algorithm-selector">
      <div class="selector-label">选择推荐算法</div>
      <div class="algorithm-cards">
        <div
          v-for="algo in algorithms"
          :key="algo.value"
          :class="['algo-card', { active: activeAlgorithm === algo.value }]"
          @click="selectAlgorithm(algo.value)"
        >
          <div class="algo-icon">{{ algo.icon }}</div>
          <div class="algo-name">{{ algo.name }}</div>
          <div class="algo-desc">{{ algo.desc }}</div>
          <div class="algo-badge">{{ algo.badge }}</div>
          <div class="card-shine"></div>
        </div>
      </div>
    </div>

    <!-- 推荐结果 -->
    <div class="recommend-results" v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.3)">
      <el-empty v-if="!loading && recommendations.length === 0" description="暂无推荐结果">
        <el-button type="primary" @click="$router.push('/singers')">
          去收藏一些歌手吧
        </el-button>
      </el-empty>

      <transition-group name="staggered-fade" tag="div" class="singer-grid" v-else>
        <div 
          v-for="(singer, index) in recommendations" 
          :key="singer.id"
          class="singer-card-wrapper"
          :style="{ '--delay': `${index * 0.1}s` }"
        >
          <div class="singer-card glass-panel" @click="goToDetail(singer.id)">
            <!-- 推荐得分标签 -->
            <div class="score-badge" v-if="singer.recommendScore">
              <div class="score-ring" :style="{ '--score-color': getScoreColor(singer.recommendScore) }">
                <span>{{ singer.recommendScore.toFixed(0) }}</span>
                <span class="percent">%</span>
              </div>
            </div>

            <!-- 歌手头像 -->
            <div class="avatar-container">
              <el-image
                :src="getAvatarUrl(singer.avatar)"
                fit="cover"
                class="singer-avatar"
                loading="lazy"
              >
                <template #error>
                  <div class="image-slot">
                    <span class="avatar-text">{{ getInitial(singer.name) }}</span>
                  </div>
                </template>
              </el-image>
              <div class="avatar-overlay"></div>
            </div>

            <!-- 歌手信息 -->
            <div class="singer-info">
              <h4>{{ singer.name }}</h4>
              <p class="genre">
                <span class="genre-tag">{{ singer.genre || '流行' }}</span>
                <span class="country-tag" v-if="singer.country">{{ singer.country }}</span>
              </p>
              
              <!-- 评分 -->
              <div class="rating">
                <el-rate
                  v-model="singer.displayRating"
                  disabled
                  show-score
                  text-color="#FFD700"
                  score-template="{value}"
                />
              </div>

              <!-- 推荐理由 -->
              <div class="recommend-reason" v-if="singer.recommendReason">
                <el-icon><MagicStick /></el-icon>
                <span>{{ singer.recommendReason }}</span>
              </div>

              <div class="recommend-evidence" v-if="singer.evidence && singer.evidence.length">
                <div class="evidence-title">推荐依据</div>
                <div class="evidence-list">
                  <span v-for="(item, idx) in singer.evidence" :key="idx" class="evidence-item">
                    {{ item }}
                  </span>
                </div>
              </div>

              <div class="score-breakdown" v-if="hasBreakdown(singer)">
                <div class="score-bar">
                  <span class="bar cf" :style="{ width: `${getScoreParts(singer).cf}%` }"></span>
                  <span class="bar content" :style="{ width: `${getScoreParts(singer).content}%` }"></span>
                  <span class="bar quality" :style="{ width: `${getScoreParts(singer).quality}%` }"></span>
                </div>
                <div class="score-labels">
                  <span>CF {{ getScoreParts(singer).cf.toFixed(0) }}%</span>
                  <span>内容 {{ getScoreParts(singer).content.toFixed(0) }}%</span>
                  <span>质量 {{ getScoreParts(singer).quality.toFixed(0) }}%</span>
                </div>
              </div>

              <!-- 统计信息 -->
              <div class="stats">
                <div class="stat">
                  <el-icon><Star /></el-icon>
                  {{ singer.favoriteCount || 0 }}
                </div>
                <div class="stat">
                  <el-icon><View /></el-icon>
                  {{ singer.viewCount || 0 }}
                </div>
              </div>
            </div>
            
            <!-- 悬停光效 -->
            <div class="card-glow"></div>
          </div>
        </div>
      </transition-group>
    </div>

    <!-- 算法性能统计 -->
    <el-card class="performance-stats" shadow="hover" v-if="recommendations.length > 0">
      <template #header>
        <div class="card-header">
          <el-icon><DataAnalysis /></el-icon>
          <span>推荐结果分析</span>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="6">
          <div class="stat-item">
            <div class="stat-value">{{ recommendations.length }}</div>
            <div class="stat-label">推荐数量</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="6">
          <div class="stat-item">
            <div class="stat-value">{{ averageScore.toFixed(1) }}%</div>
            <div class="stat-label">平均匹配度</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="6">
          <div class="stat-item">
            <div class="stat-value">{{ genreCount }}</div>
            <div class="stat-label">流派多样性</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="6">
          <div class="stat-item">
            <div class="stat-value">{{ algorithmTypeLabel }}</div>
            <div class="stat-label">算法类型</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  MagicStick, InfoFilled, StarFilled, User, Grid,
  Promotion, Star, View, DataAnalysis
} from '@element-plus/icons-vue'
import {
  getHybridRecommend,
  getCollaborativeRecommend,
  getContentBasedRecommend
} from '@/api/recommend'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeAlgorithm = ref('hybrid')
const recommendations = ref([])

// 计算平均得分
const averageScore = computed(() => {
  if (recommendations.value.length === 0) return 0
  const total = recommendations.value.reduce((sum, s) => sum + (s.recommendScore || 0), 0)
  return total / recommendations.value.length
})

// 计算流派数量
const genreCount = computed(() => {
  const genres = new Set(recommendations.value.map(s => s.genre))
  return genres.size
})

// 算法类型标签
const algorithmTypeLabel = computed(() => {
  const labels = {
    'hybrid': '混合推荐',
    'collaborative': '协同过滤',
    'content': '基于内容'
  }
  return labels[activeAlgorithm.value] || '未知'
})

// 获取推荐结果
const fetchRecommendations = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  loading.value = true
  try {
    let res
    switch (activeAlgorithm.value) {
      case 'hybrid':
        res = await getHybridRecommend({ limit: 12 })
        break
      case 'collaborative':
        res = await getCollaborativeRecommend({ limit: 12 })
        break
      case 'content':
        res = await getContentBasedRecommend({ limit: 12 })
        break
    }

    if (res && res.data) {
      recommendations.value = res.data.map(singer => ({
        ...singer,
        displayRating: Number(singer.avgRating) || 0
      }))
    }
  } catch (error) {
    console.error('获取推荐失败：', error)
    ElMessage.error(error.message || '获取推荐失败')
  } finally {
    loading.value = false
  }
}

// 切换算法
const handleAlgorithmChange = () => {
  fetchRecommendations()
}

// 获取得分颜色
const getScoreColor = (score) => {
  if (score >= 90) return '#00ff88' // 极好 - 绿色
  if (score >= 80) return '#00d2ff' // 优秀 - 蓝色
  if (score >= 60) return '#ffaa00' // 良好 - 橙色
  return '#ff4d4d' // 一般 - 红色
}

// 跳转到歌手详情
const goToDetail = (id) => {
  router.push(`/singer/${id}`)
}

const getAvatarUrl = (url) => {
  if (!url) return ''
  if (url.includes('singer_default') || url.includes('default.svg') || url.includes('default.jpg')) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? url : `/${url}`
}

const getInitial = (name) => {
  if (!name) return '?'
  return name.trim().charAt(0).toUpperCase()
}

const getScoreParts = (singer) => {
  const cf = Number(singer.cfScore || 0)
  const content = Number(singer.contentScore || 0)
  const quality = Number(singer.qualityScore || 0)
  const total = cf + content + quality
  if (total <= 0) {
    return { cf: 0, content: 0, quality: 0 }
  }
  return {
    cf: (cf / total) * 100,
    content: (content / total) * 100,
    quality: (quality / total) * 100
  }
}

const hasBreakdown = (singer) => {
  return (Number(singer.cfScore || 0) + Number(singer.contentScore || 0) + Number(singer.qualityScore || 0)) > 0
}

onMounted(() => {
  fetchRecommendations()
})
</script>

<style scoped>
/* 全局变量与动画定义 */
:root {
  --primary-glow: #00d2ff;
  --secondary-glow: #ff007a;
  --glass-bg: rgba(255, 255, 255, 0.05);
  --glass-border: rgba(255, 255, 255, 0.1);
  --text-primary: #ffffff;
  --text-secondary: rgba(255, 255, 255, 0.7);
}

.recommend-page {
  max-width: 1400px;
  margin: 0 auto;
  min-height: 100vh;
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
  color: #fff;
}

/* 页面头部 */
.page-header {
  text-align: center;
  margin-bottom: 60px;
  position: relative;
}

.main-title {
  font-size: 48px;
  font-weight: 800;
  margin: 0 0 16px;
  background: linear-gradient(to right, #fff, #a5f3fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 30px rgba(165, 243, 252, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.title-icon {
  font-size: 48px;
  animation: pulse 2s infinite;
}

.subtitle {
  font-size: 18px;
  color: var(--text-secondary);
  font-weight: 300;
  letter-spacing: 1px;
}

/* 算法选择器 */
.algorithm-selector {
  margin-bottom: 50px;
}

.selector-label {
  text-align: center;
  margin-bottom: 24px;
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.5);
}

.algorithm-cards {
  display: flex;
  justify-content: center;
  gap: 24px;
  flex-wrap: wrap;
}

.algo-card {
  position: relative;
  width: 200px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
  overflow: hidden;
  text-align: center;
}

.algo-card:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.2);
  box-shadow: 0 10px 40px -10px rgba(0, 0, 0, 0.5);
}

.algo-card.active {
  background: rgba(0, 210, 255, 0.1);
  border-color: #00d2ff;
  box-shadow: 0 0 30px rgba(0, 210, 255, 0.2);
}

.algo-icon {
  font-size: 32px;
  margin-bottom: 16px;
  filter: drop-shadow(0 0 10px rgba(255, 255, 255, 0.3));
}

.algo-name {
  font-weight: 700;
  margin-bottom: 8px;
  color: #fff;
}

.algo-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.4;
}

/* 歌手网格 */
.singer-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 30px;
  perspective: 1000px;
}

.singer-card-wrapper {
  animation: slideUp 0.6s cubic-bezier(0.2, 0.8, 0.2, 1) backwards;
  animation-delay: var(--delay);
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(40px); }
  to { opacity: 1; transform: translateY(0); }
}

.singer-card {
  position: relative;
  background: rgba(30, 41, 59, 0.7);
  border-radius: 20px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.08);
  transition: all 0.4s ease;
  height: 100%;
  backdrop-filter: blur(12px);
}

.singer-card:hover {
  transform: translateY(-8px) scale(1.02);
  border-color: rgba(255, 255, 255, 0.3);
  box-shadow: 0 20px 40px -10px rgba(0, 0, 0, 0.6);
}

.avatar-container {
  position: relative;
  height: 260px;
  overflow: hidden;
}

.image-slot {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.06);
}

.avatar-text {
  font-size: 64px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.55);
  letter-spacing: 2px;
}

.singer-avatar {
  width: 100%;
  height: 100%;
  transition: transform 0.6s ease;
}

.singer-card:hover .singer-avatar {
  transform: scale(1.1);
}

.avatar-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50%;
  background: linear-gradient(to top, rgba(15, 23, 42, 0.9), transparent);
}

.score-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  z-index: 10;
}

.score-ring {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
  border: 2px solid var(--score-color);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
  box-shadow: 0 0 15px var(--score-color);
  flex-direction: column;
  line-height: 1;
}

.score-ring span:first-child {
  font-size: 16px;
}

.score-ring .percent {
  font-size: 10px;
  opacity: 0.8;
}

.singer-info {
  padding: 20px;
  position: relative;
}

.singer-info h4 {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 10px;
  color: #fff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.genre {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.genre-tag {
  background: rgba(255, 255, 255, 0.1);
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  color: #a5f3fc;
}

.country-tag {
  background: rgba(255, 255, 255, 0.05);
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.recommend-reason {
  background: rgba(59, 130, 246, 0.15);
  border-left: 3px solid #3b82f6;
  padding: 10px;
  border-radius: 0 8px 8px 0;
  font-size: 13px;
  color: #93c5fd;
  margin-bottom: 16px;
  display: flex;
  gap: 8px;
  align-items: flex-start;
  line-height: 1.5;
}

.recommend-evidence {
  margin-top: 10px;
  margin-bottom: 12px;
}

.evidence-title {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 6px;
}

.evidence-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.evidence-item {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.8);
}

.score-breakdown {
  margin-top: 8px;
  margin-bottom: 12px;
}

.score-bar {
  display: flex;
  height: 6px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 999px;
  overflow: hidden;
}

.score-bar .bar {
  height: 100%;
}

.score-bar .cf {
  background: #38bdf8;
}

.score-bar .content {
  background: #22c55e;
}

.score-bar .quality {
  background: #f59e0b;
}

.score-labels {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.65);
  margin-top: 6px;
}

.stats {
  display: flex;
  justify-content: space-between;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 12px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 6px;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 20px;
  pointer-events: none;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.1);
  transition: all 0.4s;
}

.singer-card:hover .card-glow {
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.3);
}

/* 性能统计卡片 */
.performance-stats {
  margin-top: 60px;
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  backdrop-filter: blur(20px);
  border-radius: 24px !important;
  color: #fff !important;
}

.card-header {
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.stat-value {
  color: #38bdf8;
  text-shadow: 0 0 20px rgba(56, 189, 248, 0.4);
}

.stat-label {
  color: rgba(255, 255, 255, 0.5);
}

@media (max-width: 768px) {
  .main-title {
    font-size: 32px;
  }
  
  .singer-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  }
  
  .avatar-container {
    height: 180px;
  }
}
</style>

