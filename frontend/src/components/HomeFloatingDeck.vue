<template>
  <div class="floating-deck" v-loading="loading">
    <div class="deck-header">
      <div>
        <div class="title">个性推荐</div>
        <div class="subtitle">基于你的偏好画像生成</div>
      </div>
      <el-button text class="refresh-btn" @click="reload">
        <el-icon><RefreshRight /></el-icon>
      </el-button>
    </div>

    <div class="deck-stage">
      <div v-if="currentSinger" class="deck-stack">
        <div v-if="nextSinger" class="deck-card ghost">
          <div class="ghost-header">{{ nextSinger.name }}</div>
          <div class="ghost-sub">{{ nextSinger.genre || '流行' }}</div>
        </div>

        <div
          class="deck-card active"
          :class="swipeClass"
          :style="cardStyle"
          @pointerdown="onPointerDown"
          @pointermove="onPointerMove"
          @pointerup="onPointerUp"
          @pointerleave="onPointerUp"
        >
          <div class="card-media">
            <el-image :src="getAvatarUrl(currentSinger.avatar)" fit="cover" class="card-image">
              <template #error>
                <div class="image-slot">
                  <span class="avatar-text">{{ getInitial(currentSinger.name) }}</span>
                </div>
              </template>
            </el-image>
            <div class="media-overlay">
              <div class="evidence-tags">
                <el-tag
                  v-for="tag in evidenceTags"
                  :key="tag"
                  size="small"
                  effect="dark"
                  class="evidence-tag"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
            <div class="stamp like" v-if="deltaX > 70">喜欢</div>
            <div class="stamp dislike" v-if="deltaX < -70">跳过</div>
          </div>

          <div class="card-body">
            <div class="name-row">
              <h4>{{ currentSinger.name }}</h4>
              <span class="genre">{{ currentSinger.genre || '流行' }}</span>
            </div>
            <div class="rating-row">
              <el-rate
                v-model="currentSinger.avgRating"
                disabled
                show-score
                text-color="#facc15"
                score-template="{value}"
              />
            </div>

            <div class="data-bar">
              <div class="bar-label">数据驱动因子</div>
              <div class="bar-track">
                <span
                  v-for="segment in scoreSegments"
                  :key="segment.label"
                  class="bar-segment"
                  :style="{ width: segment.width, background: segment.color }"
                >
                  <span class="seg-label">{{ segment.label }}</span>
                </span>
              </div>
            </div>

            <div class="song-snippet">
              <div class="snippet-line">{{ primarySong }}</div>
              <div class="snippet-line muted">{{ secondaryLine }}</div>
            </div>

            <div class="stats">
              <span><el-icon><Star /></el-icon> {{ currentSinger.favoriteCount || 0 }}</span>
              <span><el-icon><View /></el-icon> {{ currentSinger.viewCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="deck-empty">
        <el-empty description="暂无推荐">
          <el-button type="primary" @click="reload">刷新推荐</el-button>
        </el-empty>
      </div>
    </div>

    <div class="deck-actions">
      <el-button class="skip-btn" @click="handleSkip">
        <el-icon><Close /></el-icon> 跳过
      </el-button>
      <el-button type="primary" class="like-btn" :loading="likeLoading" @click="handleLike">
        <el-icon><Check /></el-icon> 喜欢
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, Close, RefreshRight, Star, View } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const likeLoading = ref(false)
const candidates = ref([])
const currentIndex = ref(0)

const pointerStartX = ref(0)
const deltaX = ref(0)
const dragging = ref(false)

const currentSinger = computed(() => candidates.value[currentIndex.value])
const nextSinger = computed(() => candidates.value[currentIndex.value + 1])

const evidenceTags = computed(() => {
  const tags = currentSinger.value?.evidence
  if (Array.isArray(tags) && tags.length) return tags.slice(0, 3)
  return ['相似用户', '同风格', '热门上升']
})

const scoreSegments = computed(() => {
  const cf = Number(currentSinger.value?.cfScore) || 0
  const content = Number(currentSinger.value?.contentScore) || 0
  const quality = Number(currentSinger.value?.qualityScore) || 0
  const total = cf + content + quality
  const fallback = [
    { label: 'CF', value: 0.4, color: '#38bdf8' },
    { label: '内容', value: 0.35, color: '#60a5fa' },
    { label: '热度', value: 0.25, color: '#f59e0b' }
  ]
  const source = total > 0
    ? [
        { label: 'CF', value: cf / total, color: '#38bdf8' },
        { label: '内容', value: content / total, color: '#60a5fa' },
        { label: '热度', value: quality / total, color: '#f59e0b' }
      ]
    : fallback
  return source.map(seg => ({
    ...seg,
    width: `${Math.round(seg.value * 100)}%`
  }))
})

const parseSongs = (songsRaw) => {
  if (!songsRaw) return []
  try {
    const parsed = JSON.parse(songsRaw)
    if (Array.isArray(parsed)) {
      return parsed
        .map(item => (typeof item === 'string' ? item : item?.name))
        .filter(Boolean)
    }
  } catch {
    return []
  }
  return []
}

const songLines = computed(() => parseSongs(currentSinger.value?.songs))
const primarySong = computed(() => {
  const first = songLines.value[0]
  return first ? `代表作：${first}` : '代表作：待补充'
})
const secondaryLine = computed(() => {
  const second = songLines.value[1]
  return second ? `推荐曲目：${second}` : '歌词片段：后期补充'
})

const swipeClass = computed(() => {
  if (deltaX.value > 80) return 'swipe-like'
  if (deltaX.value < -80) return 'swipe-dislike'
  return ''
})

const cardStyle = computed(() => ({
  transform: `translateX(${deltaX.value}px) rotate(${deltaX.value / 20}deg)`
}))

const fetchCandidates = async () => {
  loading.value = true
  try {
    const res = await request.get('/singers/random', { params: { limit: 6 } })
    const data = res.data || []
    if (data.length) {
      candidates.value = data.map(item => ({
        ...item,
        avgRating: Number(item.avgRating) || 0
      }))
      return
    }
    const fallback = await request.get('/recommend/hot', { params: { limit: 6 } })
    candidates.value = (fallback.data || []).map(item => ({
      ...item,
      avgRating: Number(item.avgRating) || 0
    }))
  } catch (error) {
    ElMessage.error('获取推荐卡片失败')
  } finally {
    loading.value = false
  }
}

const reload = () => {
  candidates.value = []
  currentIndex.value = 0
  fetchCandidates()
}

const onPointerDown = (event) => {
  dragging.value = true
  pointerStartX.value = event.clientX
}

const onPointerMove = (event) => {
  if (!dragging.value) return
  deltaX.value = event.clientX - pointerStartX.value
}

const onPointerUp = () => {
  if (!dragging.value) return
  dragging.value = false

  if (deltaX.value > 80) {
    handleLike()
  } else if (deltaX.value < -80) {
    handleSkip()
  }
  deltaX.value = 0
}

const nextCard = () => {
  currentIndex.value += 1
  if (currentIndex.value >= candidates.value.length) {
    currentIndex.value = candidates.value.length
  }
}

const ensureLoggedIn = () => {
  if (userStore.isLoggedIn) {
    return true
  }
  ElMessage.warning('登录后才能收藏推荐歌手')
  router.push('/login')
  return false
}

const handleLike = async () => {
  if (!currentSinger.value) return
  if (!ensureLoggedIn()) return
  likeLoading.value = true
  try {
    await request.post(`/favorites/${currentSinger.value.id}`)
  } catch (error) {
    // ignore if already favorited
  } finally {
    likeLoading.value = false
    nextCard()
  }
}

const handleSkip = () => {
  nextCard()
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
.floating-deck {
  width: 340px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(15, 23, 42, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(20px);
  box-shadow: 0 24px 45px rgba(15, 23, 42, 0.35);
  color: #f8fafc;
}

.deck-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;

  .title {
    font-size: 18px;
    font-weight: 700;
  }

  .subtitle {
    font-size: 12px;
    color: rgba(226, 232, 240, 0.7);
    margin-top: 2px;
  }
}

.refresh-btn {
  color: rgba(226, 232, 240, 0.85);
}

.deck-stage {
  min-height: 360px;
}

.deck-stack {
  position: relative;
  height: 340px;
}

.deck-card {
  border-radius: 18px;
  overflow: hidden;
  position: absolute;
  inset: 0;
  background: rgba(30, 41, 59, 0.75);
  border: 1px solid rgba(148, 163, 184, 0.15);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  touch-action: pan-y;
}

.deck-card.ghost {
  transform: translate(6px, 10px) scale(0.98);
  background: rgba(30, 41, 59, 0.4);
  border: 1px dashed rgba(148, 163, 184, 0.2);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: rgba(226, 232, 240, 0.6);

  .ghost-header {
    font-size: 18px;
    font-weight: 600;
  }

  .ghost-sub {
    font-size: 12px;
    margin-top: 6px;
  }
}

.deck-card.active {
  z-index: 2;
}

.deck-card.swipe-like {
  box-shadow: 0 0 22px rgba(34, 197, 94, 0.4);
}

.deck-card.swipe-dislike {
  box-shadow: 0 0 22px rgba(239, 68, 68, 0.4);
}

.card-media {
  position: relative;
  height: 170px;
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
  font-size: 56px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.6);
}

.media-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, rgba(15, 23, 42, 0.1), rgba(15, 23, 42, 0.7));
  display: flex;
  align-items: flex-end;
  padding: 12px;
}

.evidence-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.evidence-tag {
  background: rgba(56, 189, 248, 0.25);
  border: 1px solid rgba(56, 189, 248, 0.45);
}

.stamp {
  position: absolute;
  top: 12px;
  padding: 6px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.stamp.like {
  left: 12px;
  background: rgba(34, 197, 94, 0.2);
  border: 1px solid rgba(34, 197, 94, 0.6);
  color: #86efac;
}

.stamp.dislike {
  right: 12px;
  background: rgba(239, 68, 68, 0.2);
  border: 1px solid rgba(239, 68, 68, 0.6);
  color: #fecaca;
}

.card-body {
  padding: 16px 18px 14px;
}

.name-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;

  h4 {
    margin: 0;
    font-size: 18px;
  }

  .genre {
    font-size: 12px;
    color: rgba(226, 232, 240, 0.75);
  }
}

.rating-row {
  margin: 6px 0 10px;
}

.data-bar {
  margin-bottom: 10px;

  .bar-label {
    font-size: 12px;
    color: rgba(226, 232, 240, 0.7);
    margin-bottom: 6px;
  }
}

.bar-track {
  display: flex;
  height: 18px;
  border-radius: 12px;
  overflow: hidden;
  background: rgba(15, 23, 42, 0.5);
}

.bar-segment {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: rgba(15, 23, 42, 0.85);
  font-weight: 700;

  .seg-label {
    transform: scale(0.9);
  }
}

.song-snippet {
  font-size: 12px;
  color: rgba(226, 232, 240, 0.9);
  line-height: 1.5;
  margin-bottom: 10px;

  .muted {
    color: rgba(148, 163, 184, 0.85);
  }
}

.stats {
  display: flex;
  gap: 14px;
  font-size: 12px;
  color: rgba(148, 163, 184, 0.9);
}

.deck-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.skip-btn {
  border: 1px solid rgba(239, 68, 68, 0.5);
  color: #fecaca;
  background: transparent;
}

.like-btn {
  background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
  border: none;
}

.deck-empty {
  display: flex;
  justify-content: center;
  padding-top: 40px;
}

@media (max-width: 1024px) {
  .floating-deck {
    width: 100%;
    max-width: 420px;
  }
}
</style>
