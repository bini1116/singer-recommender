<template>
  <div class="home">
    <!-- 欢迎横幅 -->
    <div class="banner">
      <div class="banner-content">
        <h1>
          <el-icon class="banner-icon"><StarFilled /></el-icon>
          发现你喜欢的音乐人
        </h1>
        <p>探索、评价、分享，找到属于你的音乐世界</p>
        <el-button type="primary" size="large" round class="explore-btn" @click="$router.push('/singers')">
          开始探索
        </el-button>
      </div>
      <HomeFloatingDeck class="banner-deck" />
    </div>

    <!-- 统计数据 -->
    <div class="stats">
      <div class="stat-item">
        <el-icon class="stat-icon"><User /></el-icon>
        <div class="stat-text">
          <div class="stat-number">1000+</div>
          <div class="stat-label">注册用户</div>
        </div>
      </div>
      <div class="stat-item">
        <el-icon class="stat-icon"><Headset /></el-icon>
        <div class="stat-text">
          <div class="stat-number">500+</div>
          <div class="stat-label">歌手</div>
        </div>
      </div>
      <div class="stat-item">
        <el-icon class="stat-icon"><ChatLineSquare /></el-icon>
        <div class="stat-text">
          <div class="stat-number">5000+</div>
          <div class="stat-label">评价</div>
        </div>
      </div>
    </div>

    <!-- 功能特色 -->
    <div class="features">
      <h2 class="section-title">平台特色</h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <div class="feature-card">
            <el-icon class="feature-icon"><Search /></el-icon>
            <h3>智能搜索</h3>
            <p>快速找到你想要的歌手</p>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="feature-card">
            <el-icon class="feature-icon"><Star /></el-icon>
            <h3>真实评价</h3>
            <p>来自用户的真实评分和评论</p>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="feature-card" @click="$router.push('/recommend')">
            <el-icon class="feature-icon"><CollectionTag /></el-icon>
            <h3>智能推荐算法</h3>
            <p>协同过滤 + 内容分析，精准推荐</p>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="feature-card" @click="$router.push('/preferences')">
            <el-icon class="feature-icon"><MagicStick /></el-icon>
            <h3>偏好重建</h3>
            <p>左滑右滑，快速建立偏好画像</p>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="feature-card">
            <el-icon class="feature-icon"><Share /></el-icon>
            <h3>社区交流</h3>
            <p>与其他乐迷分享你的想法</p>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 热门歌手预览 -->
    <div class="hot-singers">
      <h2 class="section-title">热门歌手</h2>
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="12" :sm="8" :md="6" v-for="singer in hotSingers" :key="singer.id">
          <div class="singer-card" @click="$router.push(`/singer/${singer.id}`)">
            <el-image
              :src="getAvatarUrl(singer.avatar)"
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
              <h4>{{ singer.name }}</h4>
              <p class="genre">{{ singer.genre }}</p>
              <div class="rating">
                <el-rate
                  v-model="singer.avgRating"
                  disabled
                  show-score
                  text-color="#ff9900"
                />
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <div class="view-more">
        <el-button type="primary" plain round class="view-more-btn" @click="$router.push('/singers')">
          查看更多歌手
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHotRecommend } from '@/api/recommend'
import {
  StarFilled, User, Headset, ChatLineSquare,
  Search, Star, CollectionTag, Share, MagicStick
} from '@element-plus/icons-vue'
import HomeFloatingDeck from '@/components/HomeFloatingDeck.vue'

const loading = ref(false)
const hotSingers = ref([])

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

// 获取热门歌手（使用推荐算法）
const loadHotSingers = async () => {
  loading.value = true
  try {
    const res = await getHotRecommend({ limit: 8 })
    hotSingers.value = res.data.map(singer => ({
      ...singer,
      avgRating: Number(singer.avgRating) || 0
    }))
  } catch (error) {
    console.error('获取热门歌手失败：', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadHotSingers()
})
</script>

<style scoped lang="scss">
.home {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  position: relative;
  z-index: 1;
}

.banner {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 24px;
  padding: 70px 40px;
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(0, 0.8fr);
  gap: 32px;
  align-items: center;
  text-align: left;
  color: #fff;
  margin-bottom: 60px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  }
}

.banner-content {
  position: relative;
  z-index: 2;
  max-width: 560px;

  h1 {
    font-size: 48px;
    margin: 0 0 20px;
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: 15px;
    background: linear-gradient(135deg, #fff 0%, #c4b5fd 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    font-weight: 800;
    letter-spacing: -1px;
    text-shadow: 0 0 30px rgba(139, 92, 246, 0.3);
    
    .banner-icon {
      color: #fbbf24;
      -webkit-text-fill-color: #fbbf24;
      filter: drop-shadow(0 0 10px rgba(251, 191, 36, 0.8));
    }
  }

  p {
    font-size: 20px;
    margin: 0 0 40px;
    color: #e2e8f0;
    font-weight: 300;
    letter-spacing: 1px;
  }

  .explore-btn {
    padding: 25px 50px;
    font-size: 18px;
    font-weight: 600;
    background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
    border: none;
    box-shadow: 0 10px 25px rgba(14, 165, 233, 0.5);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 15px 30px rgba(14, 165, 233, 0.6);
      background: linear-gradient(135deg, #38bdf8 0%, #7dd3fc 100%);
    }
  }
}

.banner-deck {
  position: relative;
  z-index: 3;
  justify-self: end;
}

.stats {
  display: flex;
  justify-content: space-around;
  gap: 30px;
  margin-bottom: 60px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 30px;
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  flex: 1;
  min-width: 250px;
  transition: transform 0.3s ease;

  &:hover {
    transform: translateY(-5px);
    background: rgba(30, 41, 59, 0.8);
  }

  .stat-icon {
    font-size: 48px;
    color: #38bdf8;
    background: rgba(56, 189, 248, 0.1);
    padding: 15px;
    border-radius: 16px;
  }

  .stat-text {
    .stat-number {
      font-size: 36px;
      font-weight: bold;
      color: #fff;
      font-family: 'DIN Alternate', sans-serif;
    }

    .stat-label {
      font-size: 14px;
      color: #94a3b8;
      margin-top: 5px;
      text-transform: uppercase;
      letter-spacing: 1px;
    }
  }
}

.section-title {
  font-size: 32px;
  margin: 0 0 40px;
  text-align: center;
  color: #fff;
  font-weight: 700;
  position: relative;
  display: inline-block;
  left: 50%;
  transform: translateX(-50%);
  
  &::after {
    content: '';
    display: block;
    width: 60px;
    height: 4px;
    background: linear-gradient(90deg, #0ea5e9, #38bdf8);
    margin: 15px auto 0;
    border-radius: 2px;
  }
}

.features {
  margin-bottom: 60px;
}

.feature-card {
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  padding: 40px 30px;
  text-align: center;
  transition: all 0.4s ease;
  cursor: pointer;
  height: 100%;

  &:hover {
    transform: translateY(-10px);
    background: rgba(30, 41, 59, 0.8);
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
    border-color: rgba(56, 189, 248, 0.3);

    .feature-icon {
      transform: scale(1.1) rotate(5deg);
      color: #7dd3fc;
    }
  }

  .feature-icon {
    font-size: 56px;
    color: #0ea5e9;
    margin-bottom: 25px;
    transition: all 0.4s ease;
    filter: drop-shadow(0 4px 10px rgba(14, 165, 233, 0.3));
  }

  h3 {
    font-size: 20px;
    margin: 0 0 15px;
    color: #fff;
    font-weight: 600;
  }

  p {
    font-size: 15px;
    color: #94a3b8;
    margin: 0;
    line-height: 1.6;
  }
}

.hot-singers {
  background: transparent;
  border-radius: 0;
  padding: 0;
}

.singer-card {
  background: rgba(30, 41, 59, 0.7);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s ease;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(12px);

  &:hover {
    transform: translateY(-10px);
    box-shadow: 0 15px 30px rgba(0, 0, 0, 0.3);
    border-color: rgba(56, 189, 248, 0.3);
    
    .singer-avatar {
      transform: scale(1.05);
    }
  }

  .singer-avatar {
    width: 100%;
    height: 240px;
    display: block;
    transition: transform 0.5s ease;
  }

  .image-slot {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: rgba(255, 255, 255, 0.05);
    color: #909399;
    font-size: 48px;
  }

  .avatar-text {
    font-size: 56px;
    font-weight: 700;
    color: rgba(255, 255, 255, 0.55);
    letter-spacing: 2px;
  }

  .singer-info {
    padding: 20px;
    background: linear-gradient(to bottom, rgba(0, 0, 0, 0.2), rgba(0, 0, 0, 0.5));

    h4 {
      margin: 0 0 10px;
      font-size: 18px;
      color: #fff;
      font-weight: 600;
    }

    .genre {
      font-size: 14px;
      color: #94a3b8;
      margin: 0 0 15px;
    }

    .rating {
      display: flex;
      align-items: center;
    }
  }
}

.view-more {
  text-align: center;
  margin-top: 40px;
  
  .view-more-btn {
    padding: 15px 40px;
    font-size: 16px;
    background: rgba(255, 255, 255, 0.1);
    border: 1px solid rgba(255, 255, 255, 0.2);
    color: #fff;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(255, 255, 255, 0.2);
      transform: translateY(-2px);
    }
  }
}

@media (max-width: 1024px) {
  .banner {
    grid-template-columns: 1fr;
    text-align: center;
    padding: 60px 30px;
  }

  .banner-content {
    max-width: none;

    h1 {
      justify-content: center;
    }
  }

  .banner-deck {
    justify-self: center;
  }
}
</style>
