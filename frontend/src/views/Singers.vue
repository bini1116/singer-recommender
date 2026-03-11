<template>
  <div class="singers">
    <el-card class="filter-card">
      <el-form :inline="true">
        <el-form-item label="搜索">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索歌手名称"
            clearable
            @clear="handleFilterSearch"
            @input="handleKeywordInput"
            @keyup.enter="handleFilterSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleFilterSearch" />
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="流派">
          <el-select
            v-model="queryParams.genre"
            placeholder="选择流派"
            clearable
            @change="handleFilterSearch"
          >
            <el-option label="全部" value="" />
            <el-option label="流行" value="流行" />
            <el-option label="摇滚" value="摇滚" />
            <el-option label="说唱" value="说唱" />
            <el-option label="民谣" value="民谣" />
            <el-option label="电子" value="电子" />
            <el-option label="古典" value="古典" />
            <el-option label="爵士" value="爵士" />
          </el-select>
        </el-form-item>

        <el-form-item label="排序">
          <el-select v-model="queryParams.sortBy" @change="handleFilterSearch">
            <el-option label="评分最高" value="rating" />
            <el-option label="收藏最多" value="favorite" />
            <el-option label="浏览最多" value="view" />
            <el-option label="最新添加" value="time" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" v-loading="loading" style="margin-top: 20px;">
      <el-col :xs="12" :sm="8" :md="6" v-for="singer in singers" :key="singer.id">
        <div class="singer-card" @click="goToDetail(singer.id)">
          <div class="singer-cover">
            <el-image
              class="cover-image"
              :src="getAvatarUrl(singer.avatar)"
              fit="cover"
              loading="lazy"
            >
              <template #error>
                <div class="image-slot">
                  <span v-if="singer.name" class="avatar-text">{{ getInitial(singer.name) }}</span>
                  <el-icon v-else><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="cover-overlay">
              <el-button circle type="primary" :icon="View">查看详情</el-button>
            </div>
          </div>
          
          <div class="singer-info">
            <h3 class="singer-name">{{ singer.name }}</h3>
            <p class="singer-genre">
              <el-tag size="small">{{ singer.genre }}</el-tag>
            </p>
            
            <div class="singer-stats">
              <div class="stat">
                <el-rate
                  v-model="singer.avgRating"
                  disabled
                  show-score
                  :score-template="`${singer.avgRating}`"
                />
              </div>
              <div class="stat">
                <el-icon><Star /></el-icon>
                {{ singer.favoriteCount }}
              </div>
              <div class="stat">
                <el-icon><View /></el-icon>
                {{ singer.viewCount }}
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="!loading && singers.length === 0" description="暂无歌手数据" />

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :page-sizes="[12, 24, 36, 48]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getSingers } from '@/api/singer'
import { Search, Picture, View, Star } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const singers = ref([])
const total = ref(0)
let keywordTimer = null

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

const queryParams = reactive({
  page: 1,
  size: 12,
  keyword: '',
  genre: '',
  sortBy: 'rating'
})

// 加载歌手列表
const loadSingers = async () => {
  loading.value = true
  try {
    const res = await getSingers(queryParams)
    singers.value = res.data.records.map(singer => ({
      ...singer,
      avgRating: Number(singer.avgRating) || 0
    }))
    total.value = res.data.total
  } catch (error) {
    console.error('获取歌手列表失败：', error)
  } finally {
    loading.value = false
  }
}

const executeSearch = (resetPage = true) => {
  if (resetPage) {
    queryParams.page = 1
  }
  loadSingers()
}

const handleKeywordInput = () => {
  if (keywordTimer) {
    clearTimeout(keywordTimer)
  }
  keywordTimer = setTimeout(() => {
    executeSearch(true)
  }, 350)
}

const handleFilterSearch = () => {
  if (keywordTimer) {
    clearTimeout(keywordTimer)
    keywordTimer = null
  }
  executeSearch(true)
}

const handlePageChange = () => {
  loadSingers()
}

const handleSizeChange = () => {
  queryParams.page = 1
  loadSingers()
}

// 跳转详情
const goToDetail = (id) => {
  router.push(`/singer/${id}`)
}

onMounted(() => {
  loadSingers()
})

onBeforeUnmount(() => {
  if (keywordTimer) {
    clearTimeout(keywordTimer)
  }
})
</script>

<style scoped>
.singers {
  max-width: 1400px;
  margin: 0 auto;
  min-height: 100vh;
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
  color: #fff;
}

.filter-card {
  margin-bottom: 30px;
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  border-radius: 16px !important;
  backdrop-filter: blur(10px);
}

:deep(.el-card__body) {
  padding: 24px;
}

:deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.8);
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  background-color: rgba(255, 255, 255, 0.05);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
}

:deep(.el-input__wrapper:hover), :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.3) inset;
}

:deep(.el-input__wrapper.is-focus), :deep(.el-select__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #38bdf8 inset;
}

:deep(.el-input__inner) {
  color: #fff;
}

.singer-card {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s ease;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(12px);
}

.singer-card:hover {
  transform: translateY(-8px) scale(1.02);
  border-color: rgba(255, 255, 255, 0.4);
  box-shadow: 0 20px 40px -10px rgba(0, 0, 0, 0.2);
  background: rgba(255, 255, 255, 0.2);
}

.singer-cover {
  position: relative;
  width: 100%;
  height: 260px;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  transition: transform 0.6s ease;
}

.singer-card:hover .cover-image {
  transform: scale(1.1);
}

.cover-overlay {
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

.singer-card:hover .cover-overlay {
  opacity: 1;
}

.image-slot {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.3);
  font-size: 64px;
}

.avatar-text {
  font-size: 80px;
  font-weight: bold;
  color: rgba(255, 255, 255, 0.2);
}

.singer-info {
  padding: 20px;
}

.singer-name {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.singer-genre {
  margin: 0 0 16px;
}

:deep(.el-tag) {
  background-color: rgba(56, 189, 248, 0.1);
  border-color: rgba(56, 189, 248, 0.2);
  color: #7dd3fc;
}

.singer-stats {
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 12px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

:deep(.el-pagination) {
  --el-pagination-bg-color: transparent;
  --el-pagination-text-color: rgba(255, 255, 255, 0.7);
  --el-pagination-hover-color: #38bdf8;
}

:deep(.el-pagination button:disabled) {
  background-color: transparent;
  color: rgba(255, 255, 255, 0.3);
}

:deep(.el-pager li) {
  background-color: transparent;
}

:deep(.el-pager li.is-active) {
  color: #38bdf8;
  font-weight: bold;
}
</style>

