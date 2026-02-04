<template>
  <div class="profile">
    <el-card class="glass-card profile-header-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
          <el-button
            type="primary"
            size="small"
            @click="$router.push('/preferences')"
            :icon="Setting"
            round
            class="setting-btn"
          >
            偏好设置
          </el-button>
        </div>
      </template>

      <div class="user-info">
        <el-avatar :size="100" :src="userStore.user?.avatar" class="user-avatar" />
        <div class="info-content">
          <h2>{{ userStore.user?.username }}</h2>
          <p class="email">{{ userStore.user?.email }}</p>
          <el-tag :type="userStore.isAdmin ? 'danger' : 'primary'" effect="dark" round>
            {{ userStore.isAdmin ? '管理员' : '普通用户' }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :xs="24" :sm="12">
        <el-card v-loading="favoritesLoading" class="glass-card list-card">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon><Star /></el-icon>
                <span>我的收藏 ({{ favorites.length }})</span>
              </div>
            </div>
          </template>
          
          <div v-if="favorites.length === 0">
            <el-empty description="还没有收藏任何歌手" :image-size="80" />
          </div>
          
          <div v-else class="list-container">
            <div 
              v-for="favorite in favorites" 
              :key="favorite.id" 
              class="list-item"
              @click="goToSinger(favorite.singerId)"
            >
              <el-avatar :src="favorite.singerPhoto" :size="50" class="item-avatar">
                {{ favorite.singerName?.charAt(0) }}
              </el-avatar>
              <div class="item-info">
                <div class="item-name">{{ favorite.singerName }}</div>
                <div class="item-meta">{{ favorite.singerGenre }}</div>
              </div>
              <div class="item-time">{{ formatTime(favorite.createTime) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12">
        <el-card v-loading="reviewsLoading" class="glass-card list-card">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon><ChatLineSquare /></el-icon>
                <span>我的评价 ({{ reviews.length }})</span>
              </div>
            </div>
          </template>
          
          <div v-if="reviews.length === 0">
            <el-empty description="还没有评价任何歌手" :image-size="80" />
          </div>
          
          <div v-else class="list-container">
            <div 
              v-for="review in reviews" 
              :key="review.id" 
              class="list-item review-item"
              @click="goToSinger(review.singerId)"
            >
              <div class="review-header">
                <div class="singer-name">{{ review.singerName }}</div>
                <el-rate v-model="review.rating" disabled size="small" text-color="#ff9900" />
              </div>
              <div class="review-content">{{ review.content }}</div>
              <div class="review-time">{{ formatTime(review.createTime) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Star, ChatLineSquare, Setting } from '@element-plus/icons-vue'
import { getMyFavorites } from '@/api/favorite'
import { getMyReviews } from '@/api/review'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const favoritesLoading = ref(false)
const reviewsLoading = ref(false)
const favorites = ref([])
const reviews = ref([])

// 加载收藏列表
const loadFavorites = async () => {
  favoritesLoading.value = true
  try {
    const res = await getMyFavorites()
    favorites.value = res.data || []
    console.log('我的收藏：', favorites.value)
  } catch (error) {
    console.error('加载收藏失败', error)
    ElMessage.error('加载收藏失败')
  } finally {
    favoritesLoading.value = false
  }
}

// 加载评价列表
const loadReviews = async () => {
  reviewsLoading.value = true
  try {
    const res = await getMyReviews()
    reviews.value = res.data || []
    console.log('我的评价：', reviews.value)
  } catch (error) {
    console.error('加载评价失败', error)
    ElMessage.error('加载评价失败')
  } finally {
    reviewsLoading.value = false
  }
}

// 跳转到歌手详情
const goToSinger = (singerId) => {
  router.push(`/singer/${singerId}`)
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  if (days < 365) return `${Math.floor(days / 30)}个月前`
  return `${Math.floor(days / 365)}年前`
}

onMounted(() => {
  loadFavorites()
  loadReviews()
})
</script>

<style scoped lang="scss">
.profile {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  position: relative;
  z-index: 1;
}

.glass-card {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  color: #fff;
  transition: all 0.3s ease;
  
  :deep(.el-card__header) {
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
    padding: 20px;
  }
  
  :deep(.el-card__body) {
    padding: 20px;
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  font-size: 18px;
  color: #fff;
  
  .header-title {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  .setting-btn {
    background: rgba(255, 255, 255, 0.1);
    border: 1px solid rgba(255, 255, 255, 0.2);
    color: #fff;
    
    &:hover {
      background: rgba(255, 255, 255, 0.2);
    }
  }
}

.user-info {
  display: flex;
  gap: 30px;
  align-items: center;
  padding: 20px 0;
  
  .user-avatar {
    border: 4px solid rgba(255, 255, 255, 0.1);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  }
}

.info-content h2 {
  margin: 0 0 10px;
  font-size: 32px;
  background: linear-gradient(135deg, #fff 0%, #7dd3fc 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.email {
  color: #94a3b8;
  margin: 0 0 15px;
  font-size: 16px;
}

.list-container {
  max-height: 500px;
  overflow-y: auto;
  padding-right: 5px;
  
  /* 自定义滚动条 */
  &::-webkit-scrollbar {
    width: 6px;
  }
  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.1);
    border-radius: 3px;
  }
  &::-webkit-scrollbar-track {
    background: transparent;
  }
}

.list-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 8px;

  &:hover {
    background-color: rgba(255, 255, 255, 0.05);
  }

  &:last-child {
    border-bottom: none;
  }
}

.item-avatar {
  background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
  color: white;
  font-weight: 600;
}

.item-info {
  flex: 1;
}

.item-name {
  font-weight: 600;
  margin-bottom: 5px;
  color: #fff;
  font-size: 16px;
}

.item-meta {
  font-size: 13px;
  color: #94a3b8;
}

.item-time {
  font-size: 12px;
  color: #64748b;
}

.review-item {
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.singer-name {
  font-weight: 600;
  color: #7dd3fc;
  font-size: 15px;
}

.review-content {
  color: #cbd5e1;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  font-size: 14px;
}

.review-time {
  font-size: 12px;
  color: #64748b;
  align-self: flex-end;
}

/* 覆盖 el-empty 样式 */
:deep(.el-empty__description p) {
  color: #94a3b8;
}
</style>
