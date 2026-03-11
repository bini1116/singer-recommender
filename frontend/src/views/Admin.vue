<template>
  <div class="admin">
    <div class="stats-grid">
      <el-card v-for="item in statCards" :key="item.label" class="stats-card glass-card" shadow="never">
        <div class="stats-icon" :class="item.tone">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div class="stats-content">
          <div class="stats-label">{{ item.label }}</div>
          <div class="stats-value">{{ item.value }}</div>
          <div class="stats-extra">{{ item.extra }}</div>
        </div>
      </el-card>
    </div>

    <el-card class="glass-card main-card" shadow="never">
      <el-tabs v-model="activeTab" class="custom-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="总览" name="overview">
          <div class="overview-grid">
            <el-card class="panel-card" shadow="never">
              <template #header>
                <span>系统运营状态</span>
              </template>
              <div class="metric-list">
                <div class="metric-item">
                  <span>近 7 天新增用户</span>
                  <strong>{{ stats.newUsersIn7Days || 0 }}</strong>
                </div>
                <div class="metric-item">
                  <span>歌手总数</span>
                  <strong>{{ stats.totalSingers || 0 }}</strong>
                </div>
                <div class="metric-item">
                  <span>评论总数</span>
                  <strong>{{ stats.totalReviews || 0 }}</strong>
                </div>
                <div class="metric-item">
                  <span>收藏总数</span>
                  <strong>{{ stats.totalFavorites || 0 }}</strong>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="歌手管理" name="singers">
          <div class="toolbar">
            <div class="toolbar-left">
              <el-input
                v-model="singerQuery.keyword"
                placeholder="搜索歌手名称"
                clearable
                @keyup.enter="searchSingers"
                @clear="searchSingers"
              >
                <template #append>
                  <el-button :icon="Search" @click="searchSingers" />
                </template>
              </el-input>
            </div>
            <div class="toolbar-right">
              <el-button plain :icon="Download" :disabled="!singers.length" @click="exportSingers">
                导出当前页
              </el-button>
              <el-button type="danger" plain :disabled="selectedSingerIds.length === 0" @click="handleBatchSingerDelete">
                批量删除
              </el-button>
              <el-button type="primary" :icon="Plus" round @click="handleAddSinger">
                添加歌手
              </el-button>
            </div>
          </div>

          <el-table
            v-loading="singerLoading"
            :data="singers"
            class="custom-table"
            @selection-change="handleSingerSelectionChange"
          >
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="图片" width="92">
              <template #default="{ row }">
                <el-avatar :size="54" :src="getImageUrl(row.photo || row.avatar)" shape="square" class="singer-avatar">
                  {{ getInitial(row.name) }}
                </el-avatar>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="名称" min-width="140" />
            <el-table-column prop="genre" label="流派" width="110">
              <template #default="{ row }">
                <el-tag effect="dark" round size="small">{{ row.genre || '未分类' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="country" label="国家/地区" width="120" />
            <el-table-column prop="avgRating" label="评分" width="170">
              <template #default="{ row }">
                <el-rate :model-value="Number(row.avgRating) || 0" disabled />
              </template>
            </el-table-column>
            <el-table-column prop="favoriteCount" label="收藏数" width="100" />
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <div class="operation-btns">
                  <el-button type="primary" size="small" :icon="Edit" circle plain @click="handleEditSinger(row)" />
                  <el-popconfirm title="确定删除这个歌手吗？" width="220" @confirm="handleDeleteSinger(row.id)">
                    <template #reference>
                      <el-button type="danger" size="small" :icon="Delete" circle plain />
                    </template>
                  </el-popconfirm>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="singerQuery.page"
              v-model:page-size="singerQuery.size"
              :total="singerTotal"
              layout="total, prev, pager, next"
              background
              @current-change="loadSingers"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="用户管理" name="users">
          <div class="toolbar">
            <div class="toolbar-left">
              <el-input
                v-model="userQuery.keyword"
                placeholder="搜索用户名或邮箱"
                clearable
                @keyup.enter="searchUsers"
                @clear="searchUsers"
              >
                <template #append>
                  <el-button :icon="Search" @click="searchUsers" />
                </template>
              </el-input>
            </div>
            <div class="toolbar-right">
              <el-button plain :icon="Download" :disabled="!users.length" @click="exportUsers">
                导出当前页
              </el-button>
              <el-button type="warning" plain :disabled="selectedUserIds.length === 0" @click="handleBatchUserStatus(0)">
                批量禁用
              </el-button>
              <el-button type="success" plain :disabled="selectedUserIds.length === 0" @click="handleBatchUserStatus(1)">
                批量恢复
              </el-button>
            </div>
          </div>

          <el-table v-loading="userLoading" :data="users" class="custom-table" @selection-change="handleUserSelectionChange">
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="用户" min-width="220">
              <template #default="{ row }">
                <div class="user-cell">
                  <el-avatar :src="getImageUrl(row.avatar)" :size="42" class="user-avatar">
                    {{ getInitial(row.username) }}
                  </el-avatar>
                  <div>
                    <div class="cell-title">{{ row.username }}</div>
                    <div class="cell-subtitle">{{ row.email || '未填写邮箱' }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="role" label="角色" width="110">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="dark">
                  {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="110">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'warning'" effect="dark">
                  {{ row.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间" width="180" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button
                  :type="row.status === 1 ? 'warning' : 'success'"
                  size="small"
                  plain
                  :disabled="row.role === 'ADMIN'"
                  @click="handleToggleUserStatus(row)"
                >
                  {{ row.status === 1 ? '禁用' : '恢复' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="userQuery.page"
              v-model:page-size="userQuery.size"
              :total="userTotal"
              layout="total, prev, pager, next"
              background
              @current-change="loadUsers"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="评论审核" name="reviews">
          <div class="toolbar">
            <div class="toolbar-right full-width">
              <el-button plain :icon="Download" :disabled="!reviews.length" @click="exportReviews">
                导出当前页
              </el-button>
              <el-button type="success" plain :disabled="selectedReviewIds.length === 0" @click="handleBatchReviewStatus(1)">
                批量通过
              </el-button>
              <el-button type="warning" plain :disabled="selectedReviewIds.length === 0" @click="handleBatchReviewStatus(2)">
                批量拒绝
              </el-button>
              <el-button type="danger" plain :disabled="selectedReviewIds.length === 0" @click="handleBatchReviewDelete">
                批量删除
              </el-button>
            </div>
          </div>

          <el-table
            v-loading="reviewLoading"
            :data="reviews"
            class="custom-table"
            @selection-change="handleReviewSelectionChange"
          >
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="用户" min-width="180">
              <template #default="{ row }">
                <div class="user-cell">
                  <el-avatar :size="36" :src="getImageUrl(row.userAvatar)" class="user-avatar">
                    {{ getInitial(row.username) }}
                  </el-avatar>
                  <span>{{ row.username }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="singerName" label="歌手" width="140" />
            <el-table-column prop="rating" label="评分" width="160">
              <template #default="{ row }">
                <el-rate :model-value="row.rating" disabled />
              </template>
            </el-table-column>
            <el-table-column prop="content" label="评论内容" min-width="240" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="warning" effect="dark">待审核</el-tag>
                <el-tag v-else-if="row.status === 1" type="success" effect="dark">已通过</el-tag>
                <el-tag v-else type="danger" effect="dark">已拒绝</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" width="180" />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <div class="operation-btns">
                  <el-button v-if="row.status !== 1" type="success" size="small" plain @click="updateReviewStatus(row.id, 1)">
                    通过
                  </el-button>
                  <el-button v-if="row.status !== 2" type="warning" size="small" plain @click="updateReviewStatus(row.id, 2)">
                    拒绝
                  </el-button>
                  <el-popconfirm title="确定删除这条评论吗？" width="220" @confirm="handleDeleteReview(row.id)">
                    <template #reference>
                      <el-button type="danger" size="small" :icon="Delete" circle plain />
                    </template>
                  </el-popconfirm>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="reviewQuery.page"
              v-model:page-size="reviewQuery.size"
              :total="reviewTotal"
              layout="total, prev, pager, next"
              background
              @current-change="loadReviews"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="数据同步中心" name="sync" lazy>
          <AdminSingerSyncCenter @imported="handleSingerImported" />
        </el-tab-pane>

        <el-tab-pane label="推荐中心" name="recommendations" lazy>
          <AdminRecommendCenter />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="showSingerDialog" :title="isEditSinger ? '编辑歌手' : '添加歌手'" width="720px" class="custom-dialog">
      <el-form :model="singerForm" label-width="96px" class="custom-form">
        <div class="upload-panel">
          <div class="upload-preview">
            <el-image v-if="singerPreview" :src="singerPreview" fit="cover" class="preview-image" />
            <div v-else class="preview-placeholder">{{ getInitial(singerForm.name || '歌') }}</div>
          </div>
          <div class="upload-actions">
            <el-upload :show-file-list="false" :http-request="handleSingerImageUpload" accept="image/*">
              <el-button type="primary" plain>上传歌手图片</el-button>
            </el-upload>
            <span class="upload-hint">上传后会同时写入头像和详情图，优先用于前台展示。</span>
          </div>
        </div>

        <el-form-item label="歌手名称">
          <el-input v-model="singerForm.name" placeholder="请输入歌手名称" />
        </el-form-item>
        <el-form-item label="流派">
          <el-select v-model="singerForm.genre" placeholder="选择流派" style="width: 100%">
            <el-option label="流行" value="流行" />
            <el-option label="摇滚" value="摇滚" />
            <el-option label="说唱" value="说唱" />
            <el-option label="民谣" value="民谣" />
            <el-option label="电子" value="电子" />
            <el-option label="古典" value="古典" />
            <el-option label="爵士" value="爵士" />
          </el-select>
        </el-form-item>
        <el-form-item label="国家/地区">
          <el-input v-model="singerForm.country" placeholder="请输入国家/地区" />
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker
            v-model="singerForm.birthDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择出生日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="图片地址">
          <el-input v-model="singerForm.avatar" placeholder="可手动填写图片地址" />
        </el-form-item>
        <el-form-item label="网易云链接">
          <el-input v-model="singerForm.neteaseUrl" placeholder="可选：填写网易云音乐歌手页链接" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="singerForm.description"
            type="textarea"
            :rows="5"
            maxlength="500"
            show-word-limit
            placeholder="请输入歌手简介"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSingerDialog = false">取消</el-button>
        <el-button type="primary" :loading="singerSubmitting" @click="handleSubmitSinger">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ChatDotSquare,
  Delete,
  Download,
  Edit,
  Plus,
  Search,
  Star,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import { addSinger, deleteSinger, getSingers, updateSinger } from '@/api/singer'
import { batchUpdateAdminUserStatus, getAdminStatistics, getAdminUsers, updateAdminUserStatus } from '@/api/admin'
import { uploadSingerImage } from '@/api/upload'
import AdminRecommendCenter from '@/components/admin/AdminRecommendCenter.vue'
import AdminSingerSyncCenter from '@/components/admin/AdminSingerSyncCenter.vue'
import { downloadCsv } from '@/utils/export'
import request from '@/utils/request'

const activeTab = ref('overview')

const stats = reactive({
  totalUsers: 0,
  totalSingers: 0,
  totalReviews: 0,
  totalFavorites: 0,
  newUsersIn7Days: 0
})

const singerLoading = ref(false)
const singers = ref([])
const singerTotal = ref(0)
const selectedSingerIds = ref([])

const userLoading = ref(false)
const users = ref([])
const userTotal = ref(0)
const selectedUserIds = ref([])

const reviewLoading = ref(false)
const reviews = ref([])
const reviewTotal = ref(0)
const selectedReviewIds = ref([])

const showSingerDialog = ref(false)
const singerSubmitting = ref(false)
const isEditSinger = ref(false)
const editingSingerId = ref(null)

const singerQuery = reactive({
  page: 1,
  size: 10,
  keyword: ''
})

const userQuery = reactive({
  page: 1,
  size: 10,
  keyword: ''
})

const reviewQuery = reactive({
  page: 1,
  size: 10
})

const singerForm = reactive({
  name: '',
  genre: '',
  country: '',
  birthDate: '',
  avatar: '',
  photo: '',
  neteaseUrl: '',
  description: ''
})

const statCards = computed(() => [
  {
    label: '用户总数',
    value: stats.totalUsers || 0,
    extra: `近 7 天新增 ${stats.newUsersIn7Days || 0}`,
    icon: User,
    tone: 'cyan'
  },
  {
    label: '歌手总数',
    value: stats.totalSingers || 0,
    extra: '用于推荐与搜索展示',
    icon: UserFilled,
    tone: 'blue'
  },
  {
    label: '评论总数',
    value: stats.totalReviews || 0,
    extra: '支持审核与治理',
    icon: ChatDotSquare,
    tone: 'gold'
  },
  {
    label: '收藏总数',
    value: stats.totalFavorites || 0,
    extra: '体现偏好沉淀',
    icon: Star,
    tone: 'pink'
  }
])

const singerPreview = computed(() => getImageUrl(singerForm.photo || singerForm.avatar))

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? url : `/${url}`
}

const getInitial = (value) => {
  if (!value) return '?'
  return value.trim().charAt(0).toUpperCase()
}

const loadStatistics = async () => {
  try {
    const res = await getAdminStatistics()
    Object.assign(stats, res.data || {})
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

const loadSingers = async () => {
  singerLoading.value = true
  try {
    const res = await getSingers(singerQuery)
    singers.value = (res.data.records || []).map((item) => ({
      ...item,
      avgRating: Number(item.avgRating) || 0
    }))
    singerTotal.value = res.data.total || 0
  } finally {
    singerLoading.value = false
  }
}

const loadUsers = async () => {
  userLoading.value = true
  try {
    const res = await getAdminUsers(userQuery)
    users.value = res.data.records || []
    userTotal.value = res.data.total || 0
  } finally {
    userLoading.value = false
  }
}

const loadReviews = async () => {
  reviewLoading.value = true
  try {
    const res = await request.get('/reviews/admin/all', {
      params: reviewQuery
    })
    reviews.value = res.data.records || []
    reviewTotal.value = res.data.total || 0
  } finally {
    reviewLoading.value = false
  }
}

const handleTabChange = async (name) => {
  if (name === 'singers') {
    await loadSingers()
  } else if (name === 'users') {
    await loadUsers()
  } else if (name === 'reviews') {
    await loadReviews()
  }
}

const searchSingers = () => {
  singerQuery.page = 1
  loadSingers()
}

const searchUsers = () => {
  userQuery.page = 1
  loadUsers()
}

const handleSingerSelectionChange = (rows) => {
  selectedSingerIds.value = rows.map((item) => item.id)
}

const handleUserSelectionChange = (rows) => {
  selectedUserIds.value = rows.filter((item) => item.role !== 'ADMIN').map((item) => item.id)
}

const handleReviewSelectionChange = (rows) => {
  selectedReviewIds.value = rows.map((item) => item.id)
}

const resetSingerForm = () => {
  Object.assign(singerForm, {
    name: '',
    genre: '',
    country: '',
    birthDate: '',
    avatar: '',
    photo: '',
    neteaseUrl: '',
    description: ''
  })
}

const handleAddSinger = () => {
  isEditSinger.value = false
  editingSingerId.value = null
  resetSingerForm()
  showSingerDialog.value = true
}

const handleEditSinger = (row) => {
  isEditSinger.value = true
  editingSingerId.value = row.id
  Object.assign(singerForm, {
    name: row.name || '',
    genre: row.genre || '',
    country: row.country || '',
    birthDate: row.birthDate || '',
    avatar: row.avatar || '',
    photo: row.photo || '',
    neteaseUrl: row.neteaseUrl || '',
    description: row.description || ''
  })
  showSingerDialog.value = true
}

const handleSingerImageUpload = async ({ file }) => {
  const res = await uploadSingerImage(file)
  singerForm.avatar = res.data
  singerForm.photo = res.data
  ElMessage.success('图片上传成功')
}

const handleSubmitSinger = async () => {
  if (!singerForm.name) {
    ElMessage.warning('请输入歌手名称')
    return
  }

  singerSubmitting.value = true
  try {
    const payload = {
      ...singerForm,
      photo: singerForm.photo || singerForm.avatar
    }

    if (isEditSinger.value) {
      await updateSinger(editingSingerId.value, payload)
      ElMessage.success('歌手信息已更新')
    } else {
      await addSinger(payload)
      ElMessage.success('歌手已添加')
    }

    showSingerDialog.value = false
    await Promise.all([loadSingers(), loadStatistics()])
  } finally {
    singerSubmitting.value = false
  }
}

const handleDeleteSinger = async (id) => {
  await deleteSinger(id)
  ElMessage.success('删除成功')
  await Promise.all([loadSingers(), loadStatistics()])
}

const handleBatchSingerDelete = async () => {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedSingerIds.value.length} 位歌手吗？`, '批量删除', {
    type: 'warning'
  })
  await Promise.all(selectedSingerIds.value.map((id) => deleteSinger(id)))
  ElMessage.success('批量删除完成')
  selectedSingerIds.value = []
  await Promise.all([loadSingers(), loadStatistics()])
}

const handleToggleUserStatus = async (row) => {
  const nextStatus = row.status === 1 ? 0 : 1
  await updateAdminUserStatus(row.id, { status: nextStatus })
  ElMessage.success(nextStatus === 1 ? '用户已恢复' : '用户已禁用')
  await Promise.all([loadUsers(), loadStatistics()])
}

const handleBatchUserStatus = async (status) => {
  if (!selectedUserIds.value.length) {
    return
  }

  await batchUpdateAdminUserStatus({
    userIds: selectedUserIds.value,
    status
  })
  ElMessage.success(status === 1 ? '批量恢复完成' : '批量禁用完成')
  selectedUserIds.value = []
  await Promise.all([loadUsers(), loadStatistics()])
}

const updateReviewStatus = async (id, status) => {
  await request.put(`/reviews/${id}/status`, { status })
  ElMessage.success(status === 1 ? '评论已通过' : '评论已拒绝')
  await Promise.all([loadReviews(), loadStatistics()])
}

const handleDeleteReview = async (id) => {
  await request.delete(`/reviews/${id}`)
  ElMessage.success('评论已删除')
  await Promise.all([loadReviews(), loadStatistics()])
}

const handleBatchReviewStatus = async (status) => {
  await Promise.all(selectedReviewIds.value.map((id) => request.put(`/reviews/${id}/status`, { status })))
  ElMessage.success(status === 1 ? '批量通过完成' : '批量拒绝完成')
  selectedReviewIds.value = []
  await Promise.all([loadReviews(), loadStatistics()])
}

const handleBatchReviewDelete = async () => {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedReviewIds.value.length} 条评论吗？`, '批量删除', {
    type: 'warning'
  })
  await Promise.all(selectedReviewIds.value.map((id) => request.delete(`/reviews/${id}`)))
  ElMessage.success('批量删除完成')
  selectedReviewIds.value = []
  await Promise.all([loadReviews(), loadStatistics()])
}

const exportSingers = () => {
  downloadCsv(
    'admin-singers.csv',
    [
      { label: 'ID', value: 'id' },
      { label: '歌手名称', value: 'name' },
      { label: '流派', value: 'genre' },
      { label: '国家地区', value: 'country' },
      { label: '评分', value: (row) => Number(row.avgRating || 0).toFixed(2) },
      { label: '收藏数', value: 'favoriteCount' },
      { label: '浏览量', value: 'viewCount' }
    ],
    singers.value
  )
}

const exportUsers = () => {
  downloadCsv(
    'admin-users.csv',
    [
      { label: 'ID', value: 'id' },
      { label: '用户名', value: 'username' },
      { label: '邮箱', value: 'email' },
      { label: '角色', value: (row) => (row.role === 'ADMIN' ? '管理员' : '普通用户') },
      { label: '状态', value: (row) => (row.status === 1 ? '正常' : '禁用') },
      { label: '注册时间', value: 'createTime' }
    ],
    users.value
  )
}

const exportReviews = () => {
  downloadCsv(
    'admin-reviews.csv',
    [
      { label: 'ID', value: 'id' },
      { label: '用户', value: 'username' },
      { label: '歌手', value: 'singerName' },
      { label: '评分', value: 'rating' },
      { label: '状态', value: (row) => (row.status === 0 ? '待审核' : row.status === 1 ? '已通过' : '已拒绝') },
      { label: '评论内容', value: 'content' },
      { label: '提交时间', value: 'createTime' }
    ],
    reviews.value
  )
}

const handleSingerImported = async () => {
  await Promise.all([loadStatistics(), loadSingers()])
}

onMounted(async () => {
  await Promise.all([loadStatistics(), loadSingers()])
})
</script>

<style scoped lang="scss">
.admin {
  max-width: 1480px;
  margin: 0 auto;
  padding: 32px 20px 48px;
  position: relative;
  z-index: 1;
}

.glass-card {
  background: rgba(15, 23, 42, 0.66);
  border: 1px solid rgba(148, 163, 184, 0.16);
  backdrop-filter: blur(16px);
  border-radius: 24px;
  color: #fff;
}

.main-card {
  padding: 8px;

  :deep(.el-card__body) {
    padding: 12px;
  }
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 22px;
}

.stats-card {
  display: flex;
  align-items: center;
  gap: 16px;
  min-height: 120px;
}

.stats-icon {
  width: 54px;
  height: 54px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;

  &.cyan {
    background: linear-gradient(135deg, rgba(6, 182, 212, 0.3), rgba(34, 211, 238, 0.1));
    color: #67e8f9;
  }

  &.blue {
    background: linear-gradient(135deg, rgba(59, 130, 246, 0.3), rgba(96, 165, 250, 0.1));
    color: #93c5fd;
  }

  &.gold {
    background: linear-gradient(135deg, rgba(245, 158, 11, 0.3), rgba(251, 191, 36, 0.1));
    color: #fcd34d;
  }

  &.pink {
    background: linear-gradient(135deg, rgba(236, 72, 153, 0.3), rgba(244, 114, 182, 0.1));
    color: #f9a8d4;
  }
}

.stats-label {
  color: #94a3b8;
  font-size: 14px;
}

.stats-value {
  font-size: 30px;
  font-weight: 700;
  margin: 6px 0;
}

.stats-extra {
  color: #cbd5e1;
  font-size: 13px;
}

.overview-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 18px;
}

.panel-card {
  background: rgba(15, 23, 42, 0.45);
  border: 1px solid rgba(148, 163, 184, 0.12);
  border-radius: 20px;
  color: #fff;

  :deep(.el-card__header) {
    border-bottom: 1px solid rgba(148, 163, 184, 0.12);
    color: #e2e8f0;
  }
}

.metric-list {
  display: grid;
  gap: 14px;
}

.metric-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  border-radius: 16px;
  background: rgba(30, 41, 59, 0.65);
  color: #cbd5e1;

  strong {
    color: #fff;
    font-size: 22px;
  }
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 18px;
}

.toolbar-left {
  width: min(360px, 100%);
}

.toolbar-right {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.toolbar-right.full-width {
  width: 100%;
}

.custom-table {
  background: transparent !important;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.04);
  --el-table-row-hover-bg-color: rgba(148, 163, 184, 0.08);
  --el-table-border-color: rgba(148, 163, 184, 0.12);
  color: #e2e8f0;

  :deep(th.el-table__cell) {
    background-color: rgba(255, 255, 255, 0.04) !important;
    color: #fff;
    font-weight: 600;
  }

  :deep(td.el-table__cell) {
    border-bottom: 1px solid rgba(148, 163, 184, 0.08);
  }

  :deep(.el-table__inner-wrapper::before) {
    display: none;
  }
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cell-title {
  color: #fff;
  font-weight: 600;
}

.cell-subtitle {
  color: #94a3b8;
  font-size: 12px;
}

.singer-avatar,
.user-avatar {
  border: 1px solid rgba(255, 255, 255, 0.16);
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.9), rgba(56, 189, 248, 0.75));
  color: #fff;
}

.operation-btns {
  display: flex;
  gap: 8px;
  align-items: center;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.upload-panel {
  display: flex;
  gap: 18px;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  border-radius: 20px;
  background: rgba(15, 23, 42, 0.55);
  border: 1px solid rgba(148, 163, 184, 0.12);
}

.upload-preview {
  width: 112px;
  height: 112px;
  border-radius: 20px;
  overflow: hidden;
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.12);
}

.preview-image {
  width: 100%;
  height: 100%;
}

.preview-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 44px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.45);
}

.upload-actions {
  display: grid;
  gap: 10px;
}

.upload-hint {
  color: #94a3b8;
  font-size: 13px;
}

.custom-tabs {
  :deep(.el-tabs__item) {
    color: #94a3b8;
    font-size: 15px;
  }

  :deep(.el-tabs__item.is-active) {
    color: #38bdf8;
  }

  :deep(.el-tabs__active-bar) {
    background: linear-gradient(90deg, #38bdf8, #7dd3fc);
  }

  :deep(.el-tabs__nav-wrap::after) {
    background-color: rgba(148, 163, 184, 0.12);
  }
}

@media (max-width: 1100px) {
  .stats-grid,
  .overview-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .admin {
    padding: 24px 14px 40px;
  }

  .stats-grid,
  .overview-grid {
    grid-template-columns: 1fr;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-left,
  .toolbar-right,
  .toolbar-right.full-width {
    width: 100%;
  }

  .upload-panel {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
