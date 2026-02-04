<template>
  <div class="admin">
    <el-card class="glass-card">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="custom-tabs">
        <el-tab-pane label="歌手管理" name="singers">
          <template #label>
            <span class="tab-label"><el-icon><UserFilled /></el-icon> 歌手管理</span>
          </template>
          
          <div class="tab-header">
            <el-button type="primary" :icon="Plus" @click="handleAdd" round class="action-btn">
              添加歌手
            </el-button>
          </div>

          <el-table :data="singers" v-loading="loading" class="custom-table" :header-cell-style="{background: 'rgba(255,255,255,0.05)', color: '#fff'}" :row-style="{background: 'transparent', color: '#fff'}">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="头像" width="80">
              <template #default="{ row }">
                <el-avatar :size="50" :src="row.avatar" shape="square" class="singer-avatar" />
              </template>
            </el-table-column>
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="genre" label="流派" width="100">
              <template #default="{ row }">
                <el-tag effect="dark" round size="small">{{ row.genre }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="country" label="国家/地区" width="120" />
            <el-table-column prop="avgRating" label="评分" width="150">
              <template #default="{ row }">
                <el-rate :model-value="Number(row.avgRating)" disabled text-color="#ff9900" />
              </template>
            </el-table-column>
            <el-table-column prop="favoriteCount" label="收藏数" width="100" />
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <div class="operation-btns">
                  <el-button
                    type="primary"
                    size="small"
                    :icon="Edit"
                    @click="handleEdit(row)"
                    circle
                    plain
                  />
                  <el-popconfirm
                    title="确定要删除这个歌手吗？"
                    @confirm="handleDelete(row.id)"
                    width="200"
                  >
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
              v-model:current-page="queryParams.page"
              v-model:page-size="queryParams.size"
              :total="total"
              layout="total, prev, pager, next"
              @current-change="loadSingers"
              background
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="评论审核" name="reviews">
          <template #label>
            <span class="tab-label"><el-icon><ChatDotSquare /></el-icon> 评论审核</span>
          </template>
          
          <el-table :data="reviews" v-loading="reviewLoading" class="custom-table" :header-cell-style="{background: 'rgba(255,255,255,0.05)', color: '#fff'}" :row-style="{background: 'transparent', color: '#fff'}">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="用户" width="150">
              <template #default="{ row }">
                <div style="display: flex; align-items: center; gap: 8px;">
                  <el-avatar :size="30" :src="row.userAvatar" class="user-avatar">{{ row.username.charAt(0) }}</el-avatar>
                  <span>{{ row.username }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="singerName" label="歌手" width="120" />
            <el-table-column prop="rating" label="评分" width="150">
              <template #default="{ row }">
                <el-rate :model-value="row.rating" disabled text-color="#ff9900" />
              </template>
            </el-table-column>
            <el-table-column prop="content" label="评论内容" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="warning" effect="dark">待审核</el-tag>
                <el-tag v-else-if="row.status === 1" type="success" effect="dark">已通过</el-tag>
                <el-tag v-else type="danger" effect="dark">已拒绝</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <div class="operation-btns">
                  <el-button
                    v-if="row.status === 0"
                    type="success"
                    size="small"
                    @click="handleApproveReview(row.id)"
                    plain
                  >
                    通过
                  </el-button>
                  <el-button
                    v-if="row.status === 0"
                    type="warning"
                    size="small"
                    @click="handleRejectReview(row.id)"
                    plain
                  >
                    拒绝
                  </el-button>
                  <el-popconfirm
                    title="确定要删除这条评论吗？"
                    @confirm="handleDeleteReview(row.id)"
                    width="200"
                  >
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
              v-model:current-page="reviewQueryParams.page"
              v-model:page-size="reviewQueryParams.size"
              :total="reviewTotal"
              layout="total, prev, pager, next"
              @current-change="loadReviews"
              background
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="showDialog"
      :title="dialogTitle"
      width="600px"
      class="custom-dialog"
    >
      <el-form :model="singerForm" label-width="100px" class="custom-form">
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
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="头像URL">
          <el-input v-model="singerForm.avatar" placeholder="请输入头像URL" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="singerForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入歌手简介"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showDialog = false" class="cancel-btn">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting" class="submit-btn">
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getSingers, addSinger, updateSinger, deleteSinger } from '@/api/singer'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete, UserFilled, ChatDotSquare } from '@element-plus/icons-vue'
import request from '@/utils/request'

const activeTab = ref('singers')
const loading = ref(false)
const submitting = ref(false)
const singers = ref([])
const total = ref(0)
const showDialog = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10
})

// 评论审核相关
const reviewLoading = ref(false)
const reviews = ref([])
const reviewTotal = ref(0)
const reviewQueryParams = reactive({
  page: 1,
  size: 10
})

const singerForm = reactive({
  name: '',
  genre: '',
  country: '',
  birthDate: '',
  avatar: '',
  description: ''
})

const dialogTitle = computed(() => isEdit.value ? '编辑歌手' : '添加歌手')

// 加载歌手列表
const loadSingers = async () => {
  loading.value = true
  try {
    const res = await getSingers(queryParams)
    singers.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取歌手列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 添加
const handleAdd = () => {
  isEdit.value = false
  resetForm()
  showDialog.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  Object.assign(singerForm, {
    name: row.name,
    genre: row.genre,
    country: row.country,
    birthDate: row.birthDate,
    avatar: row.avatar,
    description: row.description
  })
  showDialog.value = true
}

// 删除
const handleDelete = async (id) => {
  try {
    await deleteSinger(id)
    ElMessage.success('删除成功')
    loadSingers()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 提交
const handleSubmit = async () => {
  if (!singerForm.name) {
    ElMessage.warning('请输入歌手名称')
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateSinger(editId.value, singerForm)
      ElMessage.success('更新成功')
    } else {
      await addSinger(singerForm)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    loadSingers()
  } catch (error) {
    console.error('提交失败：', error)
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(singerForm, {
    name: '',
    genre: '',
    country: '',
    birthDate: '',
    avatar: '',
    description: ''
  })
}

// 标签页切换
const handleTabClick = (tab) => {
  if (tab.props.name === 'reviews') {
    loadReviews()
  }
}

// 加载评论列表
const loadReviews = async () => {
  reviewLoading.value = true
  try {
    const res = await request.get('/reviews/admin/all', {
      params: reviewQueryParams
    })
    reviews.value = res.data.records
    reviewTotal.value = res.data.total
  } catch (error) {
    console.error('加载评论失败：', error)
  } finally {
    reviewLoading.value = false
  }
}

// 审核通过
const handleApproveReview = async (id) => {
  try {
    await request.put(`/reviews/${id}/status`, { status: 1 })
    ElMessage.success('审核通过')
    loadReviews()
  } catch (error) {
    console.error('审核失败：', error)
  }
}

// 审核拒绝
const handleRejectReview = async (id) => {
  try {
    await request.put(`/reviews/${id}/status`, { status: 2 })
    ElMessage.success('已拒绝')
    loadReviews()
  } catch (error) {
    console.error('操作失败：', error)
  }
}

// 删除评论
const handleDeleteReview = async (id) => {
  try {
    await request.delete(`/reviews/${id}`)
    ElMessage.success('删除成功')
    loadReviews()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

onMounted(() => {
  loadSingers()
})
</script>

<style scoped lang="scss">
.admin {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  position: relative;
  z-index: 1;
}

.glass-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  padding: 20px;
  color: #fff;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  
  :deep(.el-card__body) {
    padding: 0;
  }
}

.tab-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
}

.action-btn {
  background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
  border: none;
  padding: 10px 25px;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(56, 189, 248, 0.4);
  }
}

.custom-table {
  background-color: transparent !important;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.05);
  --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.1);
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  color: #e2e8f0;

  :deep(th.el-table__cell) {
    background-color: rgba(255, 255, 255, 0.05) !important;
    color: #fff;
    font-weight: 600;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  }

  :deep(td.el-table__cell) {
    border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  }

  :deep(.el-table__inner-wrapper::before) {
    display: none;
  }
}

.singer-avatar {
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
}

.user-avatar {
  background: linear-gradient(135deg, #0ea5e9 0%, #38bdf8 100%);
  color: white;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.operation-btns {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  
  :deep(.el-pagination.is-background .el-pager li:not(.is-disabled)) {
    background-color: rgba(255, 255, 255, 0.05);
    color: #94a3b8;
    
    &.is-active {
      background-color: #0ea5e9;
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
    
    &:disabled {
      color: rgba(255, 255, 255, 0.2);
    }
  }
}

/* 标签页样式 */
.custom-tabs {
  :deep(.el-tabs__item) {
    color: #94a3b8;
    font-size: 16px;
    height: 50px;
    
    &.is-active {
      color: #fff;
      font-weight: 600;
    }
    
    &:hover {
      color: #38bdf8;
    }
  }

  :deep(.el-tabs__nav-wrap::after) {
    background-color: rgba(255, 255, 255, 0.1);
    height: 1px;
  }

  :deep(.el-tabs__active-bar) {
    background-color: #0ea5e9;
    height: 3px;
    border-radius: 3px;
  }
}

/* 对话框样式 */
.custom-dialog {
  :deep(.el-dialog) {
    background: #1e293b;
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 16px;
    box-shadow: 0 20px 50px rgba(0, 0, 0, 0.5);
  }
  
  :deep(.el-dialog__title) {
    color: #fff;
  }
  
  :deep(.el-dialog__headerbtn .el-dialog__close) {
    color: #94a3b8;
    &:hover {
      color: #fff;
    }
  }
}

.custom-form {
  :deep(.el-form-item__label) {
    color: #cbd5e1;
  }
  
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) {
    background-color: rgba(15, 23, 42, 0.5);
    box-shadow: none;
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: #fff;
    
    &:hover, &.is-focus {
      border-color: #0ea5e9;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  
  .cancel-btn {
    background: transparent;
    border: 1px solid rgba(255, 255, 255, 0.2);
    color: #cbd5e1;
    
    &:hover {
      border-color: #fff;
      color: #fff;
    }
  }
  
  .submit-btn {
    background: #0ea5e9;
    border: none;
    
    &:hover {
      background: #0891b2;
    }
  }
}
</style>
