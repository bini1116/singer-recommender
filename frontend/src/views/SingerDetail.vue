<template>
  <div class="singer-detail" v-loading="loading">
    <el-card v-if="singer" class="singer-card">
      <!-- 歌手头部信息 -->
      <div class="singer-header">
        <el-image
          :src="getAvatarUrl(singer.photo || singer.avatar)"
          fit="cover"
          class="singer-avatar"
        >
          <template #error>
            <div class="image-slot">
              <span class="avatar-text">{{ getInitial(singer.name) }}</span>
            </div>
          </template>
        </el-image>

        <div class="singer-info">
          <h1>{{ singer.name }}</h1>
          
          <div class="meta">
            <el-tag effect="dark" round class="genre-tag">{{ singer.genre }}</el-tag>
            <span class="country"><el-icon><Location /></el-icon> {{ singer.country }}</span>
            <span class="birth-date" v-if="singer.birthDate">
              出生: {{ singer.birthDate }}
            </span>
          </div>

          <div class="stats">
            <div class="stat-item">
              <el-rate
                v-model="singer.avgRating"
                disabled
                show-score
                text-color="#ff9900"
                score-template="{value}"
              />
              <div class="stat-label">平均评分</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ singer.favoriteCount || 0 }}</div>
              <div class="stat-label">收藏数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ singer.viewCount || 0 }}</div>
              <div class="stat-label">浏览量</div>
            </div>
          </div>

          <div class="description" v-if="singer.description">
            <p>{{ singer.description }}</p>
          </div>

          <!-- 操作按钮 -->
          <div class="actions" v-if="userStore.isLoggedIn">
            <el-button
              type="primary"
              :icon="isFavorited ? StarFilled : Star"
              @click="toggleFavorite"
              :loading="favoriteLoading"
              class="action-btn"
              :class="{ 'is-active': isFavorited }"
            >
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button
              class="action-btn glass-btn"
              :icon="Edit"
              @click="showReviewDialog = true"
              :disabled="hasReviewed"
            >
              {{ hasReviewed ? '已评价' : '写评价' }}
            </el-button>
            <el-button
              type="warning"
              class="action-btn"
              v-if="singer.neteaseUrl"
              @click="openNeteaseMusic"
            >
              <el-icon><Connection /></el-icon>
              <span>网易云音乐</span>
            </el-button>
          </div>
        </div>
      </div>

      <!-- 专辑和歌曲 -->
      <div class="section-divider">
        <span>音乐作品</span>
      </div>
      
      <div class="music-section">
        <el-tabs class="custom-tabs">
          <el-tab-pane label="热门歌曲" v-if="singerSongs.length > 0">
            <el-table :data="singerSongs" style="width: 100%" class="custom-table">
              <el-table-column prop="name" label="歌曲名" />
              <el-table-column prop="album" label="所属专辑" />
              <el-table-column label="操作" width="150">
                <template #default>
                  <el-button size="small" type="primary" plain round @click="openNeteaseMusic">
                    试听
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          
          <el-tab-pane label="专辑" v-if="singerAlbums.length > 0">
            <el-table :data="singerAlbums" style="width: 100%" class="custom-table">
              <el-table-column prop="name" label="专辑名" />
              <el-table-column prop="year" label="发行年份" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 评价列表 -->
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
              <el-avatar :src="review.userAvatar" :size="40" class="user-avatar">
                {{ review.username.charAt(0) }}
              </el-avatar>
              <div class="review-user-info">
                <div class="username">{{ review.username }}</div>
                <div class="review-meta">
                  <el-rate v-model="review.rating" disabled text-color="#ff9900" />
                  <span class="review-time">{{ review.createTime }}</span>
                </div>
              </div>
            </div>
            <div class="review-content">
              {{ review.content }}
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <el-pagination
          v-if="reviewTotal > reviewPageSize"
          v-model:current-page="reviewPage"
          :page-size="reviewPageSize"
          :total="reviewTotal"
          layout="prev, pager, next"
          @current-change="loadReviews"
          class="review-pagination"
          background
        />
      </div>
    </el-card>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="showReviewDialog"
      title="写评价"
      width="500px"
      class="custom-dialog"
    >
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="80px">
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="reviewForm.rating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
        </el-form-item>
        <el-form-item label="评论" prop="content">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="5"
            placeholder="分享你对这位歌手的看法..."
            maxlength="500"
            show-word-limit
            class="custom-textarea"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false" class="dialog-btn">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="reviewSubmitting" class="dialog-btn primary">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled, Edit, Connection, Location } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const singer = ref(null)
const isFavorited = ref(false)
const hasReviewed = ref(false)
const favoriteLoading = ref(false)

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

// 解析歌曲和专辑数据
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

// 评价相关
const reviews = ref([])
const reviewPage = ref(1)
const reviewPageSize = ref(10)
const reviewTotal = ref(0)
const showReviewDialog = ref(false)
const reviewSubmitting = ref(false)
const reviewFormRef = ref(null)

const reviewForm = reactive({
  rating: 5,
  content: ''
})

const reviewRules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [
    { required: true, message: '请输入评论内容', trigger: 'blur' },
    { min: 5, max: 500, message: '评论内容长度在5-500字之间', trigger: 'blur' }
  ]
}

// 加载歌手详情
const loadSinger = async () => {
  loading.value = true
  try {
    const res = await request.get(`/singers/${route.params.id}`)
    singer.value = res.data
    
    // 如果已登录，检查收藏和评价状态
    if (userStore.isLoggedIn) {
      checkFavoriteStatus()
      checkReviewStatus()
    }
    
    // 加载评价列表
    loadReviews()
  } catch (error) {
    ElMessage.error('加载歌手信息失败')
  } finally {
    loading.value = false
  }
}

// 检查收藏状态
const checkFavoriteStatus = async () => {
  try {
    const res = await request.get(`/favorites/check/${route.params.id}`)
    isFavorited.value = res.data
  } catch (error) {
    console.error('检查收藏状态失败', error)
  }
}

// 检查评价状态
const checkReviewStatus = async () => {
  try {
    const res = await request.get(`/reviews/check/${route.params.id}`)
    hasReviewed.value = res.data
  } catch (error) {
    console.error('检查评价状态失败', error)
  }
}

// 切换收藏
const toggleFavorite = async () => {
  favoriteLoading.value = true
  try {
    if (isFavorited.value) {
      await request.delete(`/favorites/${route.params.id}`)
      ElMessage.success('取消收藏成功')
      isFavorited.value = false
      singer.value.favoriteCount = Math.max(0, (singer.value.favoriteCount || 0) - 1)
    } else {
      await request.post(`/favorites/${route.params.id}`)
      ElMessage.success('收藏成功')
      isFavorited.value = true
      singer.value.favoriteCount = (singer.value.favoriteCount || 0) + 1
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    favoriteLoading.value = false
  }
}

// 加载评价列表
const loadReviews = async () => {
  try {
    const res = await request.get(`/reviews/singer/${route.params.id}`, {
      params: {
        page: reviewPage.value,
        size: reviewPageSize.value
      }
    })
    console.log('评价数据：', res.data) // 调试日志
    reviews.value = res.data.records || [] // 修复：字段名从list改为records
    reviewTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载评价失败', error)
  }
}

// 提交评价
const submitReview = async () => {
  await reviewFormRef.value.validate()
  
  reviewSubmitting.value = true
  try {
    await request.post('/reviews', {
      singerId: Number(route.params.id),
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    
    ElMessage.success('评价成功')
    showReviewDialog.value = false
    hasReviewed.value = true
    
    // 重新加载评价列表和歌手信息
    loadReviews()
    loadSinger()
    
    // 重置表单
    reviewForm.rating = 5
    reviewForm.content = ''
  } catch (error) {
    ElMessage.error(error.message || '评价失败')
  } finally {
    reviewSubmitting.value = false
  }
}

// 打开网易云音乐
const openNeteaseMusic = () => {
  if (singer.value?.neteaseUrl) {
    window.open(singer.value.neteaseUrl, '_blank')
  } else {
    ElMessage.warning('暂无网易云音乐链接')
  }
}

onMounted(() => {
  loadSinger()
})
</script>

<style scoped lang="scss">
.singer-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  position: relative;
  z-index: 1;
}

.singer-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: 20px;
  color: #fff;
  transition: transform 0.3s ease, box-shadow 0.3s ease;

  &:hover {
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  }
}

.singer-header {
  display: flex;
  gap: 40px;
  margin-bottom: 40px;
  
  @media (max-width: 768px) {
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 20px;
  }
  
  .singer-avatar {
    width: 300px;
    height: 300px;
    border-radius: 16px;
    flex-shrink: 0;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
    border: 2px solid rgba(255, 255, 255, 0.1);
    
    .image-slot {
      display: flex;
      justify-content: center;
      align-items: center;
      width: 100%;
      height: 100%;
      background: rgba(255, 255, 255, 0.05);
      color: #909399;
      font-size: 60px;
    }

    .avatar-text {
      font-size: 72px;
      font-weight: 700;
      color: rgba(255, 255, 255, 0.55);
      letter-spacing: 2px;
    }
  }
  
  .singer-info {
    flex: 1;
    
    h1 {
      margin: 0 0 20px 0;
      font-size: 42px;
      font-weight: 700;
      background: linear-gradient(135deg, #fff 0%, #7dd3fc 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      letter-spacing: -0.5px;
    }
    
    .meta {
      display: flex;
      align-items: center;
      gap: 20px;
      margin-bottom: 30px;
      
      @media (max-width: 768px) {
        justify-content: center;
        flex-wrap: wrap;
      }

      .genre-tag {
        background: linear-gradient(135deg, #38bdf8 0%, #0ea5e9 100%);
        border: none;
        color: white;
        font-weight: 500;
        padding: 0 15px;
      }
      
      .country, .birth-date {
        color: #94a3b8;
        font-size: 15px;
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }
    
    .stats {
      display: flex;
      gap: 50px;
      margin-bottom: 30px;
      
      @media (max-width: 768px) {
        justify-content: center;
      }
      
      .stat-item {
        .stat-value {
          font-size: 32px;
          font-weight: bold;
          color: #fff;
          margin-bottom: 5px;
          font-family: 'DIN Alternate', sans-serif;
        }
        
        .stat-label {
          color: #94a3b8;
          font-size: 13px;
          text-transform: uppercase;
          letter-spacing: 1px;
        }
      }
    }
    
    .description {
      margin-bottom: 30px;
      color: #cbd5e1;
      line-height: 1.8;
      font-size: 16px;
      background: rgba(255, 255, 255, 0.1);
      padding: 20px;
      border-radius: 12px;
      border: 1px solid rgba(255, 255, 255, 0.2);
    }
    
    .actions {
      display: flex;
      gap: 15px;
      
      @media (max-width: 768px) {
        justify-content: center;
      }

      .action-btn {
        height: 40px;
        padding: 0 25px;
        border-radius: 20px;
        font-weight: 500;
        transition: all 0.3s ease;

        &.glass-btn {
          background: rgba(255, 255, 255, 0.1);
          border: 1px solid rgba(255, 255, 255, 0.2);
          color: #fff;

          &:hover {
            background: rgba(255, 255, 255, 0.2);
          }
        }
      }
    }
  }
}

.section-divider {
  display: flex;
  align-items: center;
  margin: 40px 0 20px;
  
  &::before, &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  }
  
  span {
    padding: 0 20px;
    font-size: 18px;
    font-weight: 500;
    color: #7dd3fc;
    letter-spacing: 1px;
  }
}

.music-section {
  :deep(.custom-tabs) {
    .el-tabs__item {
      color: #94a3b8;
      font-size: 16px;
      
      &.is-active {
        color: #38bdf8;
        font-weight: 600;
      }
      
      &:hover {
        color: #7dd3fc;
      }
    }
    
    .el-tabs__nav-wrap::after {
      background-color: rgba(255, 255, 255, 0.1);
    }
  }

  :deep(.custom-table) {
    background-color: transparent;
    --el-table-tr-bg-color: transparent;
    --el-table-header-bg-color: rgba(255, 255, 255, 0.05);
    --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.1);
    --el-table-border-color: rgba(255, 255, 255, 0.08);
    color: #e2e8f0;

    th.el-table__cell {
      background-color: rgba(255, 255, 255, 0.05);
      color: #fff;
      font-weight: 600;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    }

    td.el-table__cell {
      border-bottom: 1px solid rgba(255, 255, 255, 0.05);
    }

    .el-table__inner-wrapper::before {
      display: none;
    }
  }
}

.reviews-section {
  .empty-reviews {
    padding: 40px 0;
    :deep(.el-empty__description p) {
      color: #94a3b8;
    }
  }

  .reviews-list {
    .review-item {
      padding: 25px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.08);
      transition: background-color 0.3s ease;
      
      &:hover {
        background-color: rgba(255, 255, 255, 0.02);
      }
      
      &:last-child {
        border-bottom: none;
      }
      
      .review-header {
        display: flex;
        gap: 15px;
        margin-bottom: 15px;
        
        .user-avatar {
          background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
          color: white;
          font-weight: 600;
        }
        
        .review-user-info {
          flex: 1;
          
          .username {
            font-weight: 600;
            margin-bottom: 5px;
            color: #fff;
            font-size: 16px;
          }
          
          .review-meta {
            display: flex;
            align-items: center;
            gap: 15px;
            
            .review-time {
              color: #64748b;
              font-size: 12px;
            }
          }
        }
      }
      
      .review-content {
        color: #cbd5e1;
        line-height: 1.7;
        padding-left: 55px;
        font-size: 15px;
      }
    }
  }
  
  .review-pagination {
    margin-top: 30px;
    justify-content: center;
    
    :deep(.el-pagination.is-background .el-pager li:not(.is-disabled)) {
      background-color: rgba(255, 255, 255, 0.05);
      color: #94a3b8;
      
      &.is-active {
        background-color: #38bdf8;
        color: #fff;
      }
      
      &:hover {
        color: #38bdf8;
      }
    }
    
    :deep(.el-pagination.is-background .btn-prev),
    :deep(.el-pagination.is-background .btn-next) {
      background-color: rgba(255, 255, 255, 0.05);
      color: #94a3b8;
    }
  }
}

/* 全局样式覆盖 */
:deep(.el-card) {
  border: none;
  background: transparent;
}
</style>
