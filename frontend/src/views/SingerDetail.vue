<template>
  <div class="singer-detail" v-loading="loading">
    <el-card v-if="singer" class="singer-card" shadow="never">
      <div class="singer-header">
        <el-image :src="displayImage" fit="cover" class="singer-avatar">
          <template #error>
            <div class="image-slot">
              <span class="avatar-text">{{ getInitial(singer.name) }}</span>
            </div>
          </template>
        </el-image>

        <div class="singer-info">
          <div class="title-row">
            <h1>{{ singer.name }}</h1>
            <el-tag effect="dark" round class="genre-tag">{{ singer.genre || '未分类' }}</el-tag>
          </div>

          <div class="meta">
            <span v-if="singer.country"><el-icon><Location /></el-icon> {{ singer.country }}</span>
            <span v-if="singer.birthDate">出生日期：{{ singer.birthDate }}</span>
            <span v-if="singer.favoriteCount !== undefined">收藏 {{ singer.favoriteCount || 0 }}</span>
            <span v-if="singer.viewCount !== undefined">浏览 {{ singer.viewCount || 0 }}</span>
          </div>

          <div class="stats">
            <div class="stat-item">
              <el-rate :model-value="Number(singer.avgRating) || 0" disabled show-score text-color="#ff9900" />
              <div class="stat-label">综合评分</div>
            </div>
            <div class="stat-item accent">
              <div class="stat-value">{{ worksCount }}</div>
              <div class="stat-label">代表作品</div>
            </div>
            <div class="stat-item accent">
              <div class="stat-value">{{ similarSingers.length }}</div>
              <div class="stat-label">相似推荐</div>
            </div>
          </div>

          <div class="description" v-if="singer.description">
            <p>{{ singer.description }}</p>
          </div>

          <div class="reason-strip">
            <span class="reason-pill">同流派近邻</span>
            <span class="reason-pill">用户行为相似</span>
            <span class="reason-pill">收藏热度加权</span>
          </div>

          <div class="actions">
            <template v-if="userStore.isLoggedIn">
              <el-button
                type="primary"
                :icon="isFavorited ? StarFilled : Star"
                :loading="favoriteLoading"
                class="action-btn"
                :class="{ 'is-active': isFavorited }"
                @click="toggleFavorite"
              >
                {{ isFavorited ? '已收藏' : '收藏歌手' }}
              </el-button>
              <el-button class="action-btn glass-btn" :icon="Edit" @click="openReviewDialog">
                {{ hasReviewed ? '修改评价' : '写评价' }}
              </el-button>
            </template>
            <el-button v-if="singer.neteaseUrl" type="warning" class="action-btn" @click="openNeteaseMusic">
              <el-icon><Connection /></el-icon>
              <span>网易云音乐</span>
            </el-button>
          </div>
        </div>
      </div>

      <div class="section-divider">
        <span>音乐作品</span>
      </div>

      <div class="music-section">
        <el-empty v-if="singerSongs.length === 0 && singerAlbums.length === 0" description="暂未录入作品信息" :image-size="84" />
        <el-tabs v-else class="custom-tabs">
          <el-tab-pane label="热门歌曲" v-if="singerSongs.length > 0">
            <el-table :data="singerSongs" class="custom-table">
              <el-table-column prop="name" label="歌曲名" min-width="160" />
              <el-table-column prop="album" label="所属专辑" min-width="140" />
              <el-table-column label="试听" width="120">
                <template #default>
                  <el-button size="small" type="primary" plain round @click="openNeteaseMusic">
                    前往试听
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="专辑" v-if="singerAlbums.length > 0">
            <el-table :data="singerAlbums" class="custom-table">
              <el-table-column prop="name" label="专辑名" min-width="180" />
              <el-table-column prop="year" label="发行年份" width="140" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="section-divider">
        <span>相似歌手推荐</span>
      </div>

      <div class="similar-grid">
        <div v-if="similarSingers.length === 0" class="empty-reviews">
          <el-empty description="暂无相似推荐" :image-size="84" />
        </div>
        <div v-for="item in similarSingers" :key="item.id" class="similar-card" @click="goToSinger(item.id)">
          <el-avatar :size="60" :src="getImageUrl(item.photo || item.avatar)" class="similar-avatar">
            {{ getInitial(item.name) }}
          </el-avatar>
          <div class="similar-info">
            <div class="similar-name">{{ item.name }}</div>
            <div class="similar-meta">{{ item.genre || '未分类' }}</div>
            <div class="similar-stats">
              <span>评分 {{ Number(item.avgRating) || 0 }}</span>
              <span>收藏 {{ item.favoriteCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="section-divider">
        <span>评价列表</span>
      </div>

      <div class="reviews-section">
        <div v-if="reviews.length === 0" class="empty-reviews">
          <el-empty description="暂无评价" :image-size="100" />
        </div>

        <div v-else class="reviews-list">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-header">
              <el-avatar :src="getImageUrl(review.userAvatar)" :size="42" class="user-avatar">
                {{ getInitial(review.username) }}
              </el-avatar>
              <div class="review-user-info">
                <div class="username">{{ review.username }}</div>
                <div class="review-meta">
                  <el-rate :model-value="review.rating" disabled size="small" />
                  <span class="review-time">{{ review.createTime }}</span>
                </div>
              </div>
            </div>
            <div class="review-content">{{ review.content }}</div>
          </div>
        </div>

        <el-pagination
          v-if="reviewTotal > reviewPageSize"
          v-model:current-page="reviewPage"
          :page-size="reviewPageSize"
          :total="reviewTotal"
          layout="prev, pager, next"
          background
          class="review-pagination"
          @current-change="loadReviews"
        />
      </div>
    </el-card>

    <el-dialog v-model="showReviewDialog" :title="hasReviewed ? '修改评价' : '写评价'" width="520px" class="custom-dialog">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评论">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="5"
            maxlength="500"
            show-word-limit
            placeholder="分享你对这位歌手的看法..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="submitReviewAction">
          {{ hasReviewed ? '更新评价' : '提交评价' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Connection, Edit, Location, Star, StarFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { addFavorite, checkFavoriteStatus, removeFavorite } from '@/api/favorite'
import { getSimilarSingers } from '@/api/recommend'
import {
  checkReviewStatus,
  getMySingerReview,
  getSingerReviews,
  submitReview,
  updateReview
} from '@/api/review'
import { getSingerDetail } from '@/api/singer'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const singer = ref(null)
const similarSingers = ref([])

const isFavorited = ref(false)
const hasReviewed = ref(false)
const favoriteLoading = ref(false)

const reviews = ref([])
const reviewPage = ref(1)
const reviewPageSize = ref(10)
const reviewTotal = ref(0)

const showReviewDialog = ref(false)
const reviewSubmitting = ref(false)
const currentReviewId = ref(null)

const reviewForm = reactive({
  rating: 5,
  content: ''
})

const displayImage = computed(() => getImageUrl(singer.value?.photo || singer.value?.avatar))

const singerSongs = computed(() => {
  if (!singer.value?.songs) return []
  try {
    return JSON.parse(singer.value.songs)
  } catch {
    return []
  }
})

const singerAlbums = computed(() => {
  if (!singer.value?.albums) return []
  try {
    return JSON.parse(singer.value.albums)
  } catch {
    return []
  }
})

const worksCount = computed(() => singerSongs.value.length || singerAlbums.value.length)

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? url : `/${url}`
}

const getInitial = (value) => {
  if (!value) return '?'
  return value.trim().charAt(0).toUpperCase()
}

const loadSinger = async () => {
  loading.value = true
  try {
    const res = await getSingerDetail(route.params.id)
    singer.value = {
      ...res.data,
      avgRating: Number(res.data?.avgRating) || 0
    }
  } catch (error) {
    ElMessage.error('加载歌手信息失败')
  } finally {
    loading.value = false
  }
}

const loadSimilarSingers = async () => {
  try {
    const res = await getSimilarSingers(route.params.id, { limit: 6 })
    similarSingers.value = (res.data || []).filter((item) => String(item.id) !== String(route.params.id))
  } catch (error) {
    console.error('加载相似歌手失败', error)
  }
}

const loadFavoriteStatus = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await checkFavoriteStatus(route.params.id)
    isFavorited.value = res.data
  } catch (error) {
    console.error('检查收藏状态失败', error)
  }
}

const loadReviewStatus = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await checkReviewStatus(route.params.id)
    hasReviewed.value = res.data
  } catch (error) {
    console.error('检查评价状态失败', error)
  }
}

const loadReviews = async () => {
  try {
    const res = await getSingerReviews(route.params.id, {
      page: reviewPage.value,
      size: reviewPageSize.value
    })
    reviews.value = res.data.records || []
    reviewTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载评价失败', error)
  }
}

const loadPageData = async () => {
  reviewPage.value = 1
  await Promise.all([loadSinger(), loadSimilarSingers(), loadReviews()])
  if (userStore.isLoggedIn) {
    await Promise.all([loadFavoriteStatus(), loadReviewStatus()])
  }
}

const toggleFavorite = async () => {
  favoriteLoading.value = true
  try {
    if (isFavorited.value) {
      await removeFavorite(route.params.id)
      isFavorited.value = false
      singer.value.favoriteCount = Math.max(0, (singer.value.favoriteCount || 0) - 1)
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(route.params.id)
      isFavorited.value = true
      singer.value.favoriteCount = (singer.value.favoriteCount || 0) + 1
      ElMessage.success('收藏成功')
    }
  } finally {
    favoriteLoading.value = false
  }
}

const openReviewDialog = async () => {
  reviewForm.rating = 5
  reviewForm.content = ''
  currentReviewId.value = null

  if (hasReviewed.value) {
    const res = await getMySingerReview(route.params.id)
    if (res.data) {
      currentReviewId.value = res.data.id
      reviewForm.rating = res.data.rating
      reviewForm.content = res.data.content
    }
  }

  showReviewDialog.value = true
}

const submitReviewAction = async () => {
  if (!reviewForm.content || reviewForm.content.length < 5) {
    ElMessage.warning('评价内容至少 5 个字')
    return
  }

  reviewSubmitting.value = true
  try {
    const payload = {
      singerId: Number(route.params.id),
      rating: reviewForm.rating,
      content: reviewForm.content
    }

    if (hasReviewed.value && currentReviewId.value) {
      await updateReview(currentReviewId.value, payload)
      ElMessage.success('评价已更新')
    } else {
      await submitReview(payload)
      ElMessage.success('评价成功')
      hasReviewed.value = true
    }

    showReviewDialog.value = false
    await Promise.all([loadReviews(), loadSinger(), loadReviewStatus()])
  } finally {
    reviewSubmitting.value = false
  }
}

const openNeteaseMusic = () => {
  if (singer.value?.neteaseUrl) {
    window.open(singer.value.neteaseUrl, '_blank')
  }
}

const goToSinger = (id) => {
  router.push(`/singer/${id}`)
}

watch(
  () => route.params.id,
  () => {
    loadPageData()
  }
)

onMounted(() => {
  loadPageData()
})
</script>

<style scoped lang="scss">
.singer-detail {
  max-width: 1280px;
  margin: 0 auto;
  padding: 36px 20px 48px;
  position: relative;
  z-index: 1;
}

.singer-card {
  background: rgba(15, 23, 42, 0.7);
  border: 1px solid rgba(148, 163, 184, 0.14);
  backdrop-filter: blur(16px);
  border-radius: 28px;
  color: #fff;

  :deep(.el-card__body) {
    padding: 26px;
  }
}

.singer-header {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 28px;
}

.singer-avatar {
  width: 100%;
  height: 360px;
  border-radius: 26px;
  overflow: hidden;
  background: rgba(30, 41, 59, 0.85);
}

.image-slot {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.2), rgba(15, 23, 42, 0.8));
}

.avatar-text {
  font-size: 96px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.38);
}

.title-row {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;

  h1 {
    margin: 0;
    font-size: 42px;
  }
}

.genre-tag {
  background: rgba(56, 189, 248, 0.18);
  border-color: rgba(56, 189, 248, 0.22);
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin: 14px 0 18px;
  color: #94a3b8;

  span {
    display: inline-flex;
    align-items: center;
    gap: 6px;
  }
}

.stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.stat-item {
  padding: 18px;
  border-radius: 18px;
  background: rgba(30, 41, 59, 0.62);
  border: 1px solid rgba(148, 163, 184, 0.1);
}

.stat-item.accent {
  display: grid;
  place-items: center;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
}

.stat-label {
  color: #94a3b8;
  font-size: 13px;
  margin-top: 8px;
}

.description {
  color: #e2e8f0;
  line-height: 1.8;
}

.reason-strip {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 18px 0;
}

.reason-pill {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(56, 189, 248, 0.12);
  border: 1px solid rgba(56, 189, 248, 0.16);
  color: #bae6fd;
  font-size: 13px;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.action-btn {
  min-width: 120px;
}

.glass-btn {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
  border-color: rgba(148, 163, 184, 0.16);
}

.section-divider {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 30px 0 18px;
  color: #fff;
  font-size: 18px;
  font-weight: 600;

  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(148, 163, 184, 0.35), transparent);
  }
}

.music-section,
.reviews-section {
  padding: 6px 0;
}

.custom-table {
  background: transparent !important;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.04);
  --el-table-row-hover-bg-color: rgba(148, 163, 184, 0.08);
  --el-table-border-color: rgba(148, 163, 184, 0.12);
  color: #e2e8f0;
}

.similar-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.similar-card {
  display: flex;
  gap: 14px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(30, 41, 59, 0.58);
  border: 1px solid rgba(148, 163, 184, 0.1);
  cursor: pointer;
  transition: transform 0.25s ease, border-color 0.25s ease;

  &:hover {
    transform: translateY(-4px);
    border-color: rgba(56, 189, 248, 0.28);
  }
}

.similar-avatar,
.user-avatar {
  background: linear-gradient(135deg, #0ea5e9, #38bdf8);
  color: #fff;
}

.similar-info {
  flex: 1;
}

.similar-name {
  font-weight: 600;
  color: #fff;
}

.similar-meta,
.similar-stats {
  color: #94a3b8;
  font-size: 13px;
}

.similar-stats {
  display: flex;
  gap: 12px;
  margin-top: 10px;
}

.reviews-list {
  display: grid;
  gap: 14px;
}

.review-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(30, 41, 59, 0.56);
  border: 1px solid rgba(148, 163, 184, 0.1);
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.review-user-info {
  flex: 1;
}

.username {
  color: #fff;
  font-weight: 600;
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 6px;
  color: #94a3b8;
  font-size: 13px;
}

.review-content {
  color: #e2e8f0;
  line-height: 1.75;
  margin-top: 14px;
}

.review-pagination {
  margin-top: 22px;
  justify-content: center;
}

.empty-reviews {
  padding: 16px 0;
}

.custom-tabs {
  :deep(.el-tabs__item) {
    color: #94a3b8;
  }

  :deep(.el-tabs__item.is-active) {
    color: #38bdf8;
  }
}

@media (max-width: 1024px) {
  .singer-header {
    grid-template-columns: 1fr;
  }

  .similar-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .singer-detail {
    padding: 24px 14px 40px;
  }

  .stats,
  .similar-grid {
    grid-template-columns: 1fr;
  }

  .title-row h1 {
    font-size: 32px;
  }
}
</style>
