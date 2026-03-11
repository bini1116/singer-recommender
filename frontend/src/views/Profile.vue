<template>
  <div class="profile">
    <el-card class="glass-card profile-header-card" shadow="never">
      <div class="profile-hero">
        <div class="hero-user">
          <el-avatar :size="108" :src="displayAvatar" class="user-avatar">
            {{ getInitial(userStore.user?.username) }}
          </el-avatar>
          <div class="hero-content">
            <div class="hero-title-row">
              <h2>{{ userStore.user?.username }}</h2>
              <el-tag :type="userStore.isAdmin ? 'danger' : 'primary'" effect="dark" round>
                {{ userStore.isAdmin ? '管理员' : '普通用户' }}
              </el-tag>
            </div>
            <p class="hero-email">{{ userStore.user?.email || '未设置邮箱' }}</p>
            <div class="hero-actions">
              <el-button type="primary" round @click="openProfileDialog">编辑资料</el-button>
              <el-button plain round @click="showPasswordDialog = true">修改密码</el-button>
              <el-button plain round @click="$router.push('/preferences')">偏好设置</el-button>
            </div>
          </div>
        </div>

        <div class="hero-stats">
          <div class="hero-stat">
            <span>收藏歌手</span>
            <strong>{{ favorites.length }}</strong>
          </div>
          <div class="hero-stat">
            <span>我的评价</span>
            <strong>{{ reviews.length }}</strong>
          </div>
          <div class="hero-stat">
            <span>通过评价</span>
            <strong>{{ approvedReviewCount }}</strong>
          </div>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="content-row">
      <el-col :xs="24" :lg="12">
        <el-card v-loading="favoritesLoading" class="glass-card list-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon><Star /></el-icon>
                <span>我的收藏 ({{ favorites.length }})</span>
              </div>
            </div>
          </template>

          <el-empty v-if="favorites.length === 0" description="还没有收藏任何歌手" :image-size="90" />

          <div v-else class="list-container">
            <div v-for="favorite in favorites" :key="favorite.id" class="list-item">
              <div class="item-main" @click="goToSinger(favorite.singerId)">
                <el-avatar :src="getImageUrl(favorite.singerPhoto)" :size="52" class="item-avatar">
                  {{ getInitial(favorite.singerName) }}
                </el-avatar>
                <div class="item-info">
                  <div class="item-name">{{ favorite.singerName }}</div>
                  <div class="item-meta">{{ favorite.singerGenre || '未分类' }}</div>
                  <div class="item-time">收藏于 {{ favorite.createTime }}</div>
                </div>
              </div>
              <div class="item-actions">
                <el-button type="danger" plain size="small" @click.stop="handleRemoveFavorite(favorite.singerId)">
                  取消收藏
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card v-loading="reviewsLoading" class="glass-card list-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon><ChatLineSquare /></el-icon>
                <span>我的评价 ({{ reviews.length }})</span>
              </div>
            </div>
          </template>

          <el-empty v-if="reviews.length === 0" description="还没有评价任何歌手" :image-size="90" />

          <div v-else class="list-container">
            <div v-for="review in reviews" :key="review.id" class="list-item review-item">
              <div class="item-main" @click="goToSinger(review.singerId)">
                <div class="item-info full-width">
                  <div class="review-topline">
                    <div class="item-name">{{ review.singerName }}</div>
                    <el-tag :type="getReviewStatusType(review.status)" effect="dark" size="small">
                      {{ getReviewStatusLabel(review.status) }}
                    </el-tag>
                  </div>
                  <el-rate :model-value="review.rating" disabled size="small" />
                  <div class="review-content">{{ review.content }}</div>
                  <div class="item-time">提交于 {{ review.createTime }}</div>
                </div>
              </div>
              <div class="item-actions vertical">
                <el-button type="primary" plain size="small" @click.stop="openReviewDialog(review)">
                  编辑
                </el-button>
                <el-button type="danger" plain size="small" @click.stop="handleDeleteReview(review.id)">
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showProfileDialog" title="编辑资料" width="560px" class="custom-dialog">
      <div class="upload-panel">
        <div class="avatar-preview">
          <el-avatar :size="88" :src="profileForm.avatar" class="preview-avatar">
            {{ getInitial(userStore.user?.username) }}
          </el-avatar>
        </div>
        <div class="upload-actions">
          <el-upload :show-file-list="false" :http-request="handleAvatarUpload" accept="image/*">
            <el-button type="primary" plain>上传头像</el-button>
          </el-upload>
          <span class="upload-hint">支持 jpg、png、gif、webp。</span>
        </div>
      </div>

      <el-form :model="profileForm" label-width="86px">
        <el-form-item label="用户名">
          <el-input :model-value="userStore.user?.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="头像地址">
          <el-input v-model="profileForm.avatar" placeholder="也可以手动填写头像地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProfileDialog = false">取消</el-button>
        <el-button type="primary" :loading="profileSubmitting" @click="submitProfileUpdate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPasswordDialog" title="修改密码" width="500px" class="custom-dialog">
      <el-form :model="passwordForm" label-width="96px">
        <el-form-item label="当前密码">
          <el-input v-model="passwordForm.currentPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" :loading="passwordSubmitting" @click="submitPasswordUpdate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReviewDialog" title="编辑评价" width="520px" class="custom-dialog">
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
            placeholder="请输入评价内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="submitReviewUpdate">更新</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatLineSquare, Star } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getMyFavorites, removeFavorite } from '@/api/favorite'
import { deleteReview, getMyReviews, updateReview } from '@/api/review'
import { updateUserPassword, updateUserProfile } from '@/api/user'
import { uploadAvatar } from '@/api/upload'

const router = useRouter()
const userStore = useUserStore()

const favoritesLoading = ref(false)
const reviewsLoading = ref(false)
const favorites = ref([])
const reviews = ref([])

const showProfileDialog = ref(false)
const showPasswordDialog = ref(false)
const showReviewDialog = ref(false)

const profileSubmitting = ref(false)
const passwordSubmitting = ref(false)
const reviewSubmitting = ref(false)

const editingReviewId = ref(null)
const editingSingerId = ref(null)

const profileForm = reactive({
  email: '',
  avatar: ''
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const reviewForm = reactive({
  rating: 5,
  content: ''
})

const displayAvatar = computed(() => getImageUrl(userStore.user?.avatar))
const approvedReviewCount = computed(() => reviews.value.filter((item) => item.status === 1).length)

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? url : `/${url}`
}

const getInitial = (value) => {
  if (!value) return '?'
  return value.trim().charAt(0).toUpperCase()
}

const getReviewStatusLabel = (status) => {
  if (status === 0) return '待审核'
  if (status === 1) return '已通过'
  return '已拒绝'
}

const getReviewStatusType = (status) => {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  return 'danger'
}

const loadFavorites = async () => {
  favoritesLoading.value = true
  try {
    const res = await getMyFavorites()
    favorites.value = res.data || []
  } finally {
    favoritesLoading.value = false
  }
}

const loadReviews = async () => {
  reviewsLoading.value = true
  try {
    const res = await getMyReviews()
    reviews.value = res.data || []
  } finally {
    reviewsLoading.value = false
  }
}

const openProfileDialog = () => {
  profileForm.email = userStore.user?.email || ''
  profileForm.avatar = userStore.user?.avatar || ''
  showProfileDialog.value = true
}

const handleAvatarUpload = async ({ file }) => {
  const res = await uploadAvatar(file)
  profileForm.avatar = res.data
  ElMessage.success('头像上传成功')
}

const submitProfileUpdate = async () => {
  profileSubmitting.value = true
  try {
    const res = await updateUserProfile({
      email: profileForm.email,
      avatar: profileForm.avatar
    })
    userStore.user = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
    ElMessage.success('个人资料已更新')
    showProfileDialog.value = false
  } finally {
    profileSubmitting.value = false
  }
}

const submitPasswordUpdate = async () => {
  if (!passwordForm.currentPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请完整填写密码信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }

  passwordSubmitting.value = true
  try {
    await updateUserPassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    showPasswordDialog.value = false
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    userStore.logout()
  } finally {
    passwordSubmitting.value = false
  }
}

const openReviewDialog = (review) => {
  editingReviewId.value = review.id
  editingSingerId.value = review.singerId
  reviewForm.rating = review.rating
  reviewForm.content = review.content
  showReviewDialog.value = true
}

const submitReviewUpdate = async () => {
  if (!editingReviewId.value || !editingSingerId.value) return
  if (!reviewForm.content || reviewForm.content.length < 5) {
    ElMessage.warning('评价内容至少 5 个字')
    return
  }

  reviewSubmitting.value = true
  try {
    await updateReview(editingReviewId.value, {
      singerId: editingSingerId.value,
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    ElMessage.success('评价已更新')
    showReviewDialog.value = false
    await loadReviews()
  } finally {
    reviewSubmitting.value = false
  }
}

const handleRemoveFavorite = async (singerId) => {
  await removeFavorite(singerId)
  ElMessage.success('已取消收藏')
  await loadFavorites()
}

const handleDeleteReview = async (reviewId) => {
  await ElMessageBox.confirm('确定删除这条评价吗？', '删除确认', { type: 'warning' })
  await deleteReview(reviewId)
  ElMessage.success('评价已删除')
  await loadReviews()
}

const goToSinger = (singerId) => {
  router.push(`/singer/${singerId}`)
}

onMounted(() => {
  loadFavorites()
  loadReviews()
})
</script>

<style scoped lang="scss">
.profile {
  max-width: 1280px;
  margin: 0 auto;
  padding: 36px 20px 48px;
  position: relative;
  z-index: 1;
}

.glass-card {
  background: rgba(15, 23, 42, 0.68);
  border: 1px solid rgba(148, 163, 184, 0.14);
  backdrop-filter: blur(16px);
  border-radius: 24px;
  color: #fff;

  :deep(.el-card__header) {
    border-bottom: 1px solid rgba(148, 163, 184, 0.1);
    color: #fff;
  }
}

.profile-hero {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  align-items: center;
}

.hero-user {
  display: flex;
  align-items: center;
  gap: 22px;
}

.user-avatar {
  border: 4px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.24);
  background: linear-gradient(135deg, #0ea5e9, #38bdf8);
}

.hero-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.hero-content h2 {
  margin: 0;
  font-size: 34px;
  font-weight: 700;
}

.hero-email {
  color: #94a3b8;
  margin: 10px 0 14px;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(120px, 1fr));
  gap: 14px;
  min-width: 360px;
}

.hero-stat {
  padding: 18px;
  border-radius: 20px;
  background: rgba(30, 41, 59, 0.7);
  border: 1px solid rgba(148, 163, 184, 0.1);

  span {
    display: block;
    color: #94a3b8;
    font-size: 13px;
  }

  strong {
    display: block;
    margin-top: 10px;
    font-size: 26px;
    color: #fff;
  }
}

.content-row {
  margin-top: 20px;
}

.list-card {
  min-height: 520px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
}

.list-container {
  display: grid;
  gap: 14px;
  max-height: 580px;
  overflow-y: auto;
  padding-right: 6px;
}

.list-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(30, 41, 59, 0.55);
  border: 1px solid rgba(148, 163, 184, 0.08);
}

.item-main {
  display: flex;
  gap: 14px;
  flex: 1;
  cursor: pointer;
}

.item-avatar,
.preview-avatar {
  background: linear-gradient(135deg, #0ea5e9, #38bdf8);
  color: #fff;
}

.item-info {
  flex: 1;
}

.item-info.full-width {
  width: 100%;
}

.item-name {
  color: #fff;
  font-weight: 600;
  font-size: 16px;
}

.item-meta,
.item-time {
  color: #94a3b8;
  font-size: 13px;
}

.item-time {
  margin-top: 8px;
}

.item-actions {
  display: flex;
  align-items: center;
}

.item-actions.vertical {
  flex-direction: column;
  gap: 10px;
}

.review-topline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.review-content {
  color: #e2e8f0;
  line-height: 1.7;
  margin-top: 10px;
}

.upload-panel {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  margin-bottom: 18px;
  border-radius: 20px;
  background: rgba(30, 41, 59, 0.6);
  border: 1px solid rgba(148, 163, 184, 0.1);
}

.upload-actions {
  display: grid;
  gap: 8px;
}

.upload-hint {
  color: #94a3b8;
  font-size: 13px;
}

@media (max-width: 960px) {
  .profile-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-stats {
    min-width: unset;
    width: 100%;
  }
}

@media (max-width: 768px) {
  .profile {
    padding: 24px 14px 40px;
  }

  .hero-user {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-actions,
  .hero-stats {
    width: 100%;
  }

  .list-item {
    flex-direction: column;
  }

  .item-actions,
  .item-actions.vertical {
    width: 100%;
    flex-direction: row;
    justify-content: flex-end;
  }

  .upload-panel {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
