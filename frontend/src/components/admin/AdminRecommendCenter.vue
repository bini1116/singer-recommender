<template>
  <div class="recommend-center">
    <div class="center-grid">
      <el-card class="panel-card" shadow="never">
        <template #header>
          <div class="card-header">
            <div>
              <div class="card-title">推荐结果预览</div>
              <div class="card-subtitle">查看指定用户在不同算法下的推荐名单、分数拆解和推荐证据</div>
            </div>
            <div class="header-actions">
              <el-button type="primary" :icon="Connection" :loading="previewLoading" @click="handlePreview">
                生成预览
              </el-button>
              <el-button plain :icon="Download" :disabled="!previewRows.length" @click="handleExportPreview">
                导出结果
              </el-button>
            </div>
          </div>
        </template>

        <div class="form-grid">
          <el-select
            v-model="previewForm.userId"
            filterable
            remote
            clearable
            reserve-keyword
            placeholder="选择或搜索目标用户"
            :remote-method="remoteSearchUsers"
            :loading="userRemoteLoading"
          >
            <el-option v-for="item in userOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
          <el-select v-model="previewForm.algorithmType" placeholder="选择算法">
            <el-option label="混合推荐" value="HYBRID" />
            <el-option label="协同过滤" value="CF" />
            <el-option label="内容推荐" value="CB" />
            <el-option label="个性化推荐" value="PERSONALIZED" />
            <el-option label="热门推荐" value="HOT" />
          </el-select>
          <el-input-number v-model="previewForm.limit" :min="5" :max="30" />
        </div>

        <div class="preview-summary">
          <div class="summary-item">
            <span>当前算法</span>
            <strong>{{ algorithmLabelMap[previewForm.algorithmType] }}</strong>
          </div>
          <div class="summary-item">
            <span>预览结果数</span>
            <strong>{{ previewRows.length }}</strong>
          </div>
          <div class="summary-item">
            <span>平均综合分</span>
            <strong>{{ averageScore }}</strong>
          </div>
        </div>

        <el-table v-loading="previewLoading" :data="previewRows" class="custom-table" empty-text="先选择用户并生成推荐预览">
          <el-table-column prop="name" label="推荐歌手" min-width="140" />
          <el-table-column prop="algorithmType" label="算法" width="120">
            <template #default="{ row }">
              <el-tag effect="dark" round>{{ algorithmLabelMap[row.algorithmType] || row.algorithmType }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recommendScore" label="最终得分" width="120">
            <template #default="{ row }">
              {{ formatScore(row.recommendScore) }}
            </template>
          </el-table-column>
          <el-table-column prop="cfScore" label="CF" width="100">
            <template #default="{ row }">
              {{ formatScore(row.cfScore) }}
            </template>
          </el-table-column>
          <el-table-column prop="contentScore" label="内容" width="100">
            <template #default="{ row }">
              {{ formatScore(row.contentScore) }}
            </template>
          </el-table-column>
          <el-table-column prop="qualityScore" label="质量分" width="110">
            <template #default="{ row }">
              {{ formatScore(row.qualityScore) }}
            </template>
          </el-table-column>
          <el-table-column prop="recommendReason" label="推荐理由" min-width="220" show-overflow-tooltip />
          <el-table-column label="推荐证据" min-width="240">
            <template #default="{ row }">
              <div class="tag-group">
                <el-tag v-for="item in row.evidence || []" :key="item" size="small" effect="plain">
                  {{ item }}
                </el-tag>
                <span v-if="!(row.evidence || []).length" class="muted-text">无</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card class="panel-card" shadow="never">
        <template #header>
          <div class="card-header">
            <div>
              <div class="card-title">批量刷新任务</div>
              <div class="card-subtitle">为多个用户批量刷新推荐结果，用于日常运营刷新与演示联调</div>
            </div>
            <el-button type="warning" :icon="RefreshRight" :loading="batchLoading" @click="handleBatchRefresh">
              批量刷新
            </el-button>
          </div>
        </template>

        <div class="batch-grid">
          <el-select
            v-model="batchForm.userIds"
            multiple
            filterable
            remote
            reserve-keyword
            collapse-tags
            collapse-tags-tooltip
            placeholder="选择要刷新的用户"
            :remote-method="remoteSearchUsers"
            :loading="userRemoteLoading"
          >
            <el-option v-for="item in userOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
          <el-select v-model="batchForm.algorithmType" placeholder="选择算法">
            <el-option label="混合推荐" value="HYBRID" />
            <el-option label="协同过滤" value="CF" />
            <el-option label="内容推荐" value="CB" />
            <el-option label="个性化推荐" value="PERSONALIZED" />
            <el-option label="热门推荐" value="HOT" />
          </el-select>
          <el-input-number v-model="batchForm.limit" :min="5" :max="30" />
        </div>
      </el-card>
    </div>

    <div class="center-grid lower-grid">
      <el-card class="panel-card" shadow="never">
        <template #header>
          <div class="card-header">
            <div>
              <div class="card-title">推荐参数配置</div>
              <div class="card-subtitle">在线调整混合推荐参数与多样性约束，便于运营观察和答辩说明</div>
            </div>
            <el-button type="primary" :icon="Setting" :loading="configSaving" @click="handleSaveConfig">
              保存参数
            </el-button>
          </div>
        </template>

        <div class="config-grid">
          <div class="config-item">
            <span>协同过滤权重</span>
            <el-input-number v-model="configForm.cfScore" :min="0" :max="1" :step="0.05" :precision="2" />
          </div>
          <div class="config-item">
            <span>内容推荐权重</span>
            <el-input-number v-model="configForm.contentScore" :min="0" :max="1" :step="0.05" :precision="2" />
          </div>
          <div class="config-item">
            <span>混合 CF 权重</span>
            <el-input-number v-model="configForm.hybridCf" :min="0" :max="1" :step="0.05" :precision="2" />
          </div>
          <div class="config-item">
            <span>混合 CB 权重</span>
            <el-input-number v-model="configForm.hybridCb" :min="0" :max="1" :step="0.05" :precision="2" />
          </div>
          <div class="config-item">
            <span>时间衰减半衰期</span>
            <el-input-number v-model="configForm.halfLifeDays" :min="1" :max="365" />
          </div>
          <div class="config-item">
            <span>单流派最大推荐数</span>
            <el-input-number v-model="configForm.maxPerGenre" :min="1" :max="10" />
          </div>
        </div>
      </el-card>

      <el-card class="panel-card" shadow="never">
        <template #header>
          <div class="card-header">
            <div>
              <div class="card-title">推荐运行日志</div>
              <div class="card-subtitle">记录每次推荐预览或刷新任务的算法、结果量、耗时与异常信息</div>
            </div>
            <el-button plain :icon="Download" :disabled="!logRows.length" @click="handleExportLogs">
              导出日志
            </el-button>
          </div>
        </template>

        <div class="form-grid">
          <el-select
            v-model="logQuery.userId"
            filterable
            remote
            clearable
            reserve-keyword
            placeholder="按用户筛选"
            :remote-method="remoteSearchUsers"
            :loading="userRemoteLoading"
          >
            <el-option v-for="item in userOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
          <el-select v-model="logQuery.algorithmType" clearable placeholder="按算法筛选">
            <el-option label="混合推荐" value="HYBRID" />
            <el-option label="协同过滤" value="CF" />
            <el-option label="内容推荐" value="CB" />
            <el-option label="个性化推荐" value="PERSONALIZED" />
            <el-option label="热门推荐" value="HOT" />
          </el-select>
          <el-button type="primary" :icon="Cpu" @click="loadLogs">刷新日志</el-button>
        </div>

        <el-table v-loading="logsLoading" :data="logRows" class="custom-table">
          <el-table-column prop="targetUserId" label="用户 ID" width="96" />
          <el-table-column prop="algorithmType" label="算法" width="120">
            <template #default="{ row }">
              {{ algorithmLabelMap[row.algorithmType] || row.algorithmType }}
            </template>
          </el-table-column>
          <el-table-column prop="limitCount" label="TopN" width="90" />
          <el-table-column prop="resultCount" label="结果数" width="96" />
          <el-table-column prop="durationMs" label="耗时(ms)" width="110" />
          <el-table-column prop="status" label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" effect="dark">
                {{ row.status === 'SUCCESS' ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="信息" min-width="220" show-overflow-tooltip />
          <el-table-column prop="createdTime" label="时间" width="180" />
        </el-table>

        <div class="pagination">
          <el-pagination
            v-model:current-page="logQuery.page"
            v-model:page-size="logQuery.size"
            :total="logTotal"
            layout="total, prev, pager, next"
            background
            @current-change="loadLogs"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Connection, Cpu, Download, RefreshRight, Setting } from '@element-plus/icons-vue'
import {
  batchRefreshAdminRecommendations,
  getAdminRecommendConfig,
  getAdminRecommendLogs,
  getAdminUsers,
  previewAdminRecommendations,
  updateAdminRecommendConfig
} from '@/api/admin'
import { downloadCsv } from '@/utils/export'

const algorithmLabelMap = {
  HYBRID: '混合推荐',
  CF: '协同过滤',
  CB: '内容推荐',
  PERSONALIZED: '个性化推荐',
  HOT: '热门推荐'
}

const previewLoading = ref(false)
const batchLoading = ref(false)
const configSaving = ref(false)
const logsLoading = ref(false)
const userRemoteLoading = ref(false)

const previewRows = ref([])
const logRows = ref([])
const logTotal = ref(0)
const userOptions = ref([])

const previewForm = reactive({
  userId: null,
  algorithmType: 'HYBRID',
  limit: 10
})

const batchForm = reactive({
  userIds: [],
  algorithmType: 'HYBRID',
  limit: 10
})

const configForm = reactive({
  cfScore: 0.5,
  contentScore: 0.5,
  hybridCf: 0.7,
  hybridCb: 0.3,
  halfLifeDays: 30,
  maxPerGenre: 3
})

const logQuery = reactive({
  page: 1,
  size: 10,
  userId: null,
  algorithmType: ''
})

const averageScore = computed(() => {
  if (!previewRows.value.length) {
    return '0.00'
  }

  const total = previewRows.value.reduce((sum, row) => sum + (Number(row.recommendScore) || 0), 0)
  return (total / previewRows.value.length).toFixed(2)
})

const mergeUserOptions = (records = []) => {
  const map = new Map(userOptions.value.map((item) => [item.id, item]))
  records.forEach((item) => {
    map.set(item.id, {
      id: item.id,
      label: `${item.username} (#${item.id})`
    })
  })
  userOptions.value = Array.from(map.values()).slice(0, 60)
}

const fetchUsers = async (keyword = '') => {
  const res = await getAdminUsers({
    page: 1,
    size: 20,
    keyword
  })
  mergeUserOptions(res.data.records || [])
}

const remoteSearchUsers = async (keyword) => {
  userRemoteLoading.value = true
  try {
    await fetchUsers(keyword?.trim() || '')
  } finally {
    userRemoteLoading.value = false
  }
}

const formatScore = (value) => {
  if (value === null || value === undefined || value === '') {
    return '-'
  }
  return Number(value).toFixed(2)
}

const handlePreview = async () => {
  if (!previewForm.userId) {
    ElMessage.warning('请先选择目标用户')
    return
  }

  previewLoading.value = true
  try {
    const res = await previewAdminRecommendations(previewForm)
    previewRows.value = res.data || []
  } finally {
    previewLoading.value = false
  }
}

const handleBatchRefresh = async () => {
  if (!batchForm.userIds.length) {
    ElMessage.warning('请至少选择一个用户')
    return
  }

  batchLoading.value = true
  try {
    const res = await batchRefreshAdminRecommendations({
      userIds: batchForm.userIds,
      algorithmType: batchForm.algorithmType,
      limit: batchForm.limit
    })
    ElMessage.success(`批量刷新完成，成功处理 ${res.data || 0} 个用户`)
    await loadLogs()
  } finally {
    batchLoading.value = false
  }
}

const loadConfig = async () => {
  const res = await getAdminRecommendConfig()
  Object.assign(configForm, res.data || {})
}

const handleSaveConfig = async () => {
  configSaving.value = true
  try {
    const res = await updateAdminRecommendConfig(configForm)
    Object.assign(configForm, res.data || {})
    ElMessage.success('推荐参数已保存')
  } finally {
    configSaving.value = false
  }
}

const loadLogs = async () => {
  logsLoading.value = true
  try {
    const res = await getAdminRecommendLogs(logQuery)
    logRows.value = res.data.records || []
    logTotal.value = res.data.total || 0
  } finally {
    logsLoading.value = false
  }
}

const handleExportPreview = () => {
  downloadCsv(
    'recommend-preview.csv',
    [
      { label: '歌手', value: 'name' },
      { label: '算法', value: (row) => algorithmLabelMap[row.algorithmType] || row.algorithmType },
      { label: '最终得分', value: (row) => formatScore(row.recommendScore) },
      { label: 'CF分', value: (row) => formatScore(row.cfScore) },
      { label: '内容分', value: (row) => formatScore(row.contentScore) },
      { label: '质量分', value: (row) => formatScore(row.qualityScore) },
      { label: '推荐理由', value: 'recommendReason' },
      { label: '推荐证据', value: (row) => (row.evidence || []).join(' | ') }
    ],
    previewRows.value
  )
}

const handleExportLogs = () => {
  downloadCsv(
    'recommend-logs.csv',
    [
      { label: '用户ID', value: 'targetUserId' },
      { label: '算法', value: (row) => algorithmLabelMap[row.algorithmType] || row.algorithmType },
      { label: 'TopN', value: 'limitCount' },
      { label: '结果数', value: 'resultCount' },
      { label: '耗时(ms)', value: 'durationMs' },
      { label: '状态', value: 'status' },
      { label: '信息', value: 'message' },
      { label: '时间', value: 'createdTime' }
    ],
    logRows.value
  )
}

onMounted(async () => {
  await Promise.all([fetchUsers(''), loadConfig(), loadLogs()])
})
</script>

<style scoped lang="scss">
.recommend-center {
  display: grid;
  gap: 18px;
}

.center-grid {
  display: grid;
  grid-template-columns: 1.35fr 0.85fr;
  gap: 18px;
}

.lower-grid {
  grid-template-columns: 0.9fr 1.1fr;
}

.panel-card {
  background: rgba(15, 23, 42, 0.45);
  border: 1px solid rgba(148, 163, 184, 0.12);
  border-radius: 20px;
  color: #fff;

  :deep(.el-card__header) {
    border-bottom: 1px solid rgba(148, 163, 184, 0.12);
  }
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
}

.card-subtitle {
  color: #94a3b8;
  font-size: 13px;
  margin-top: 6px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.form-grid,
.batch-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) 160px 110px;
  gap: 12px;
  margin-bottom: 18px;
}

.preview-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.summary-item,
.config-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(30, 41, 59, 0.62);
  color: #cbd5e1;

  strong {
    color: #fff;
    font-size: 18px;
  }
}

.config-grid {
  display: grid;
  gap: 12px;
}

.custom-table {
  background: transparent !important;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.04);
  --el-table-row-hover-bg-color: rgba(148, 163, 184, 0.08);
  --el-table-border-color: rgba(148, 163, 184, 0.12);

  :deep(th.el-table__cell) {
    background-color: rgba(255, 255, 255, 0.04) !important;
    color: #fff;
  }

  :deep(.el-table__inner-wrapper::before) {
    display: none;
  }
}

.tag-group {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.muted-text {
  color: #94a3b8;
  font-size: 12px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 1180px) {
  .center-grid,
  .lower-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
  }

  .header-actions,
  .preview-summary,
  .form-grid,
  .batch-grid {
    grid-template-columns: 1fr;
  }
}
</style>
