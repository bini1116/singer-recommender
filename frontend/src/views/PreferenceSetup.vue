<template>
  <div class="preference-setup">
    <el-card class="glass-card setup-card">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><MagicStick /></el-icon>
          <span>{{ isFirstTime ? '欢迎！快速建立你的偏好画像' : '更新偏好画像' }}</span>
        </div>
      </template>

      <div class="welcome-text">
        <p>左滑不喜欢，右滑喜欢。完成 10 张卡片后，我们将基于你的选择生成推荐。</p>
        <div class="progress">
          已选择 <span class="count">{{ likedCount }}</span> / {{ targetCount }}
        </div>
      </div>

      <div class="swipe-stage" v-loading="loading">
        <div v-if="currentSinger" class="card-stack">
          <div
            class="swipe-card"
            :class="swipeClass"
            :style="cardStyle"
            @pointerdown="onPointerDown"
            @pointermove="onPointerMove"
            @pointerup="onPointerUp"
            @pointerleave="onPointerUp"
          >
            <div class="card-media">
              <el-image
                :src="getAvatarUrl(currentSinger.avatar)"
                fit="cover"
                class="card-image"
              >
                <template #error>
                  <div class="image-slot">
                    <span class="avatar-text">{{ getInitial(currentSinger.name) }}</span>
                  </div>
                </template>
              </el-image>
              <div class="media-overlay"></div>
            </div>

            <div class="card-info">
              <h3 class="name">{{ currentSinger.name }}</h3>
              <div class="meta">
                <el-tag size="small" effect="dark">{{ currentSinger.genre || '流行' }}</el-tag>
                <span v-if="currentSinger.country" class="country">{{ currentSinger.country }}</span>
              </div>
              <div class="rating">
                <el-rate
                  v-model="currentSinger.avgRating"
                  disabled
                  show-score
                  text-color="#FFD700"
                  score-template="{value}"
                />
              </div>
              <div class="stats">
                <span><el-icon><Star /></el-icon> {{ currentSinger.favoriteCount || 0 }}</span>
                <span><el-icon><View /></el-icon> {{ currentSinger.viewCount || 0 }}</span>
              </div>
            </div>

            <div class="swipe-hint">
              <div class="hint like">喜欢 →</div>
              <div class="hint dislike">← 不喜欢</div>
            </div>
          </div>

          <div class="card-actions">
            <el-button class="dislike-btn" @click="handleDislike">
              <el-icon><Close /></el-icon> 不喜欢
            </el-button>
            <el-button type="primary" class="like-btn" @click="handleLike" :loading="likeLoading">
              <el-icon><Check /></el-icon> 喜欢
            </el-button>
          </div>
        </div>

        <div v-else class="complete-state">
          <el-empty description="偏好建立完成">
            <el-button type="primary" @click="goToRecommend">查看推荐结果</el-button>
          </el-empty>
        </div>
      </div>

      <div class="preference-summary" v-if="likedCount > 0">
        <el-divider>
          <span class="divider-text">你的偏好画像（基于选择）</span>
        </el-divider>
        <div class="summary-tags">
          <el-tag
            v-for="item in topGenres"
            :key="item.genre"
            type="primary"
            effect="dark"
          >
            {{ item.genre }} × {{ item.count }}
          </el-tag>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MagicStick, Check, Close, Star, View } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const targetCount = 10
const isFirstTime = computed(() => route.query.firstTime === 'true')

const loading = ref(false)
const likeLoading = ref(false)
const candidates = ref([])
const currentIndex = ref(0)
const likedSingers = ref([])

const pointerStartX = ref(0)
const deltaX = ref(0)
const dragging = ref(false)

const likedCount = computed(() => likedSingers.value.length)
const currentSinger = computed(() => candidates.value[currentIndex.value])

const swipeClass = computed(() => {
  if (deltaX.value > 80) return 'swipe-like'
  if (deltaX.value < -80) return 'swipe-dislike'
  return ''
})

const cardStyle = computed(() => ({
  transform: `translateX(${deltaX.value}px) rotate(${deltaX.value / 20}deg)`
}))

const topGenres = computed(() => {
  const map = new Map()
  likedSingers.value.forEach(s => {
    const genre = s.genre || '流行'
    map.set(genre, (map.get(genre) || 0) + 1)
  })
  return Array.from(map.entries())
    .map(([genre, count]) => ({ genre, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 3)
})

const fetchCandidates = async () => {
  loading.value = true
  try {
    const res = await request.get('/singers/random', {
      params: { limit: targetCount }
    })
    candidates.value = res.data || []
    if (!candidates.value.length) {
      const fallback = await request.get('/singers', {
        params: { page: 1, size: targetCount, sortBy: 'view' }
      })
      candidates.value = fallback.data?.records || []
    }
  } catch (error) {
    ElMessage.error('获取歌手卡片失败')
  } finally {
    loading.value = false
  }
}

const onPointerDown = (e) => {
  dragging.value = true
  pointerStartX.value = e.clientX
}

const onPointerMove = (e) => {
  if (!dragging.value) return
  deltaX.value = e.clientX - pointerStartX.value
}

const onPointerUp = () => {
  if (!dragging.value) return
  dragging.value = false

  if (deltaX.value > 80) {
    handleLike()
  } else if (deltaX.value < -80) {
    handleDislike()
  }
  deltaX.value = 0
}

const nextCard = () => {
  currentIndex.value += 1
  if (currentIndex.value >= candidates.value.length) {
    currentIndex.value = candidates.value.length
  }
}

const handleLike = async () => {
  if (!currentSinger.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再建立偏好画像')
    router.push('/login')
    return
  }
  likeLoading.value = true
  try {
    await request.post(`/favorites/${currentSinger.value.id}`)
  } catch (error) {
    // 已收藏等错误忽略
  } finally {
    likeLoading.value = false
    if (!likedSingers.value.find(s => s.id === currentSinger.value.id)) {
      likedSingers.value.push(currentSinger.value)
    }
    nextCard()
  }
}

const handleDislike = () => {
  nextCard()
}

const goToRecommend = () => {
  ElMessage.success('已根据你的选择生成推荐')
  router.push('/recommend')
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

onMounted(() => {
  fetchCandidates()
})
</script>

<style scoped lang="scss">
.preference-setup {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 20px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  color: #fff;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 700;
}

.header-icon {
  font-size: 24px;
  color: #38bdf8;
}

.welcome-text {
  text-align: center;
  margin-bottom: 24px;

  p {
    color: #cbd5e1;
    margin-bottom: 12px;
  }
}

.progress {
  font-size: 14px;
  color: #a0cfff;

  .count {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
  }
}

.swipe-stage {
  min-height: 480px;
}

.card-stack {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

.swipe-card {
  width: 100%;
  max-width: 420px;
  background: rgba(15, 23, 42, 0.4);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  position: relative;
}

.swipe-card.swipe-like {
  box-shadow: 0 0 20px rgba(34, 197, 94, 0.5);
}

.swipe-card.swipe-dislike {
  box-shadow: 0 0 20px rgba(239, 68, 68, 0.5);
}

.card-media {
  position: relative;
  height: 280px;
}

.card-image {
  width: 100%;
  height: 100%;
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

.media-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.1), rgba(0, 0, 0, 0.45));
}

.card-info {
  padding: 20px;
}

.name {
  font-size: 22px;
  margin: 0 0 12px;
}

.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.country {
  color: #cbd5e1;
  font-size: 14px;
}

.stats {
  display: flex;
  gap: 16px;
  color: #94a3b8;
  font-size: 13px;
  margin-top: 10px;
}

.swipe-hint {
  position: absolute;
  top: 14px;
  left: 16px;
  right: 16px;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.6);

  .like {
    color: rgba(34, 197, 94, 0.9);
  }

  .dislike {
    color: rgba(239, 68, 68, 0.9);
  }
}

.card-actions {
  display: flex;
  gap: 16px;
}

.dislike-btn {
  border: 1px solid rgba(239, 68, 68, 0.5);
  color: #fecaca;
  background: transparent;
}

.like-btn {
  background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
  border: none;
}

.complete-state {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.preference-summary {
  margin-top: 30px;
}

.summary-tags {
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}

.divider-text {
  color: #a0cfff;
}

@media (max-width: 768px) {
  .card-media {
    height: 220px;
  }
}
</style>
