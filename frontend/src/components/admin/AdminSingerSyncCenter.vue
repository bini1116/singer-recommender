<template>
  <div class="sync-center">
    <el-card class="panel-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <div class="card-title">批量导入歌手数据</div>
            <div class="card-subtitle">支持 CSV / XLSX 文件，适合一次性扩充歌手库，再配合在线同步补图和补专辑</div>
          </div>
          <div class="header-actions">
            <el-button plain @click="downloadTemplate">下载模板</el-button>
            <el-button type="primary" :loading="fileImporting" :disabled="!selectedFile" @click="handleFileImport">
              开始导入
            </el-button>
          </div>
        </div>
      </template>

      <div class="batch-import-grid">
        <div class="batch-panel">
          <div class="panel-label">导入模式</div>
          <el-radio-group v-model="fileForm.mode">
            <el-radio-button label="UPSERT">自动合并</el-radio-button>
            <el-radio-button label="CREATE">仅新增</el-radio-button>
            <el-radio-button label="UPDATE">仅更新</el-radio-button>
          </el-radio-group>

          <div class="panel-label panel-label-gap">模板字段</div>
          <div class="hint-list">
            <span>“歌手名称”为必填字段</span>
            <span>可选列：流派、国家地区、简介、出生日期、头像、详情图、网易云链接、专辑、热门歌曲</span>
            <span>未提供头像、详情图、简介时，系统会自动补默认头像和占位简介</span>
            <span>专辑和热门歌曲支持用 `A|B|C` 分隔，歌曲也支持 `歌曲名@专辑名` 的写法</span>
          </div>
        </div>

        <div class="batch-panel">
          <div class="panel-label">上传文件</div>
          <el-upload
            class="upload-box"
            drag
            :auto-upload="false"
            :show-file-list="true"
            :limit="1"
            accept=".csv,.xlsx,.xls"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
          >
            <el-icon class="upload-icon"><UploadFilled /></el-icon>
            <div class="el-upload__text">拖拽文件到这里，或点击上传</div>
            <template #tip>
              <div class="upload-tip">推荐使用 UTF-8 编码 CSV 或 `.xlsx` 文件。</div>
            </template>
          </el-upload>
          <div v-if="selectedFile" class="selected-file">当前文件：{{ selectedFile.name }}</div>
        </div>
      </div>

      <div v-if="fileImportResult" class="import-result">
        <div class="result-summary">
          <div class="summary-chip">
            <span>总行数</span>
            <strong>{{ fileImportResult.totalRows }}</strong>
          </div>
          <div class="summary-chip success">
            <span>新增</span>
            <strong>{{ fileImportResult.importedCount }}</strong>
          </div>
          <div class="summary-chip warning">
            <span>更新</span>
            <strong>{{ fileImportResult.updatedCount }}</strong>
          </div>
          <div class="summary-chip muted">
            <span>跳过</span>
            <strong>{{ fileImportResult.skippedCount }}</strong>
          </div>
          <div class="summary-chip danger">
            <span>失败</span>
            <strong>{{ fileImportResult.failedCount }}</strong>
          </div>
        </div>

        <el-table :data="fileImportResult.details || []" class="sync-table" max-height="320">
          <el-table-column prop="rowNumber" label="行号" width="90" />
          <el-table-column prop="singerName" label="歌手" min-width="140" />
          <el-table-column prop="action" label="结果" width="110">
            <template #default="{ row }">
              <el-tag
                :type="row.action === 'IMPORTED' ? 'success' : row.action === 'UPDATED' ? 'warning' : row.action === 'FAILED' ? 'danger' : 'info'"
                effect="dark"
              >
                {{ row.action }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="说明" min-width="260" show-overflow-tooltip />
        </el-table>
      </div>
    </el-card>

    <el-card class="panel-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <div class="card-title">在线同步歌手数据</div>
            <div class="card-subtitle">基于 MusicBrainz、TheAudioDB 与 Last.fm 检索歌手基础资料、图片、专辑与热门歌曲</div>
          </div>
          <div class="header-actions">
            <el-input-number v-model="enrichForm.limit" :min="20" :max="500" :step="20" />
            <el-button type="warning" plain :loading="enrichStarting" :disabled="enriching" @click="handleEnrich">
              {{ enriching ? '补全任务进行中' : '补全缺失图片/作品' }}
            </el-button>
          </div>
        </div>
      </template>

      <div class="sync-toolbar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="输入歌手名，如 周杰伦 / Taylor Swift"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
        <el-input-number v-model="searchForm.limit" :min="3" :max="12" />
        <el-button type="primary" :loading="searching" @click="handleSearch">搜索候选</el-button>
      </div>

      <div class="hint-list inline-hints">
        <span>优先使用 MusicBrainz 与 TheAudioDB，配置 `LASTFM_API_KEY` 后会自动启用 Last.fm 兜底补图和补作品</span>
      </div>

      <el-table v-loading="searching" :data="candidates" class="sync-table" empty-text="输入关键词后搜索候选歌手">
        <el-table-column label="候选歌手" min-width="260">
          <template #default="{ row }">
            <div class="candidate-cell">
              <el-avatar :src="getImageUrl(row.avatar)" :size="48" class="candidate-avatar">
                {{ getInitial(row.name) }}
              </el-avatar>
              <div>
                <div class="candidate-name">{{ row.name }}</div>
                <div class="candidate-subtitle">
                  {{ row.country || '地区待补充' }}
                  <span v-if="row.genre"> · {{ row.genre }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="别名" min-width="220">
          <template #default="{ row }">
            <div class="tag-group">
              <el-tag
                v-for="alias in (row.aliases || []).slice(0, 3)"
                :key="alias"
                size="small"
                effect="plain"
              >
                {{ alias }}
              </el-tag>
              <span v-if="!(row.aliases || []).length" class="muted-text">无</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="120">
          <template #default="{ row }">
            <el-tag effect="dark" round>{{ row.source }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" plain size="small" :loading="previewingId === row.sourceId" @click="handlePreview(row)">
              预览导入
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="enrichTask" class="import-result sync-result">
        <div class="result-summary result-summary-compact">
          <div class="summary-chip">
            <span>任务状态</span>
            <strong>{{ enrichStatusLabel }}</strong>
          </div>
          <div class="summary-chip">
            <span>已处理</span>
            <strong>{{ enrichTask.processedRows }} / {{ enrichTask.totalRows || enrichTask.limit || 0 }}</strong>
          </div>
          <div class="summary-chip">
            <span>处理歌手</span>
            <strong>{{ enrichTask.totalRows || 0 }}</strong>
          </div>
          <div class="summary-chip warning">
            <span>已更新</span>
            <strong>{{ enrichResult.updatedCount }}</strong>
          </div>
          <div class="summary-chip muted">
            <span>跳过</span>
            <strong>{{ enrichResult.skippedCount }}</strong>
          </div>
          <div class="summary-chip danger">
            <span>失败</span>
            <strong>{{ enrichResult.failedCount }}</strong>
          </div>
        </div>

        <el-progress
          :percentage="enrichProgress"
          :status="enrichTask.status === 'FAILED' ? 'exception' : enrichTask.status === 'COMPLETED' ? 'success' : undefined"
          :stroke-width="12"
          class="sync-progress"
        />

        <div class="progress-meta">
          <span>{{ enrichTask.message || '资料补全任务执行中' }}</span>
          <span v-if="enrichTask.currentSingerName">当前歌手：{{ enrichTask.currentSingerName }}</span>
        </div>

        <el-table v-if="(enrichResult.details || []).length" :data="enrichResult.details || []" class="sync-table" max-height="300">
          <el-table-column prop="rowNumber" label="序号" width="90" />
          <el-table-column prop="singerName" label="歌手" min-width="140" />
          <el-table-column prop="action" label="结果" width="110">
            <template #default="{ row }">
              <el-tag
                :type="row.action === 'UPDATED' ? 'warning' : row.action === 'FAILED' ? 'danger' : 'info'"
                effect="dark"
              >
                {{ row.action }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="说明" min-width="260" show-overflow-tooltip />
        </el-table>
      </div>
    </el-card>

    <el-card class="panel-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <div class="card-title">导入预览</div>
            <div class="card-subtitle">先校验重复，再决定新建还是覆盖现有歌手资料</div>
          </div>
          <div class="header-actions">
            <el-button type="primary" plain :disabled="!previewData" :loading="importing && importMode === 'create'" @click="handleImport('create')">
              新建导入
            </el-button>
            <el-button
              type="warning"
              :disabled="!previewData || !previewData?.duplicate"
              :loading="importing && importMode === 'update'"
              @click="handleImport('update')"
            >
              覆盖更新
            </el-button>
          </div>
        </div>
      </template>

      <el-empty v-if="!previewData" description="请选择候选歌手查看导入预览" />
      <template v-else>
        <el-alert
          v-if="previewData.duplicate"
          class="duplicate-alert"
          type="warning"
          show-icon
          :closable="false"
          :title="`检测到本地已有同名歌手：${previewData.existingSingerName || previewData.name}`"
          description="你可以选择覆盖更新，或继续新建导入为独立歌手条目。"
        />

        <div class="preview-layout">
          <div class="preview-main">
            <div class="preview-hero">
              <el-avatar :src="getImageUrl(previewData.photo || previewData.avatar)" :size="88" shape="square" class="preview-avatar">
                {{ getInitial(previewData.name) }}
              </el-avatar>
              <div>
                <div class="preview-name">{{ previewData.name }}</div>
                <div class="preview-meta">
                  <el-tag effect="dark" round>{{ previewData.source }}</el-tag>
                  <span>{{ previewData.country || '地区待补充' }}</span>
                  <span v-if="previewData.genre">· {{ previewData.genre }}</span>
                </div>
              </div>
            </div>

            <el-descriptions :column="2" border class="preview-descriptions">
              <el-descriptions-item label="来源 ID">{{ previewData.sourceId }}</el-descriptions-item>
              <el-descriptions-item label="重复检测">
                {{ previewData.duplicate ? `已匹配 #${previewData.existingSingerId || '-'} ` : '未发现重复' }}
              </el-descriptions-item>
              <el-descriptions-item label="简介" :span="2">
                {{ previewData.description || '暂无简介' }}
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <div class="preview-side">
            <div class="json-panel">
              <div class="panel-label">专辑预览</div>
              <div class="json-list">
                <div v-for="album in parsedAlbums.slice(0, 6)" :key="album.name" class="json-item">
                  <strong>{{ album.name || '未命名专辑' }}</strong>
                  <span>{{ album.year || '年份待补充' }}</span>
                </div>
                <span v-if="!parsedAlbums.length" class="muted-text">暂无专辑数据</span>
              </div>
            </div>

            <div class="json-panel">
              <div class="panel-label">热门歌曲预览</div>
              <div class="json-list">
                <div v-for="song in parsedSongs.slice(0, 6)" :key="song.title || song.name" class="json-item">
                  <strong>{{ song.title || song.name || '未命名歌曲' }}</strong>
                  <span>{{ song.album || '专辑待补充' }}</span>
                </div>
                <span v-if="!parsedSongs.length" class="muted-text">暂无歌曲数据</span>
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, UploadFilled } from '@element-plus/icons-vue'
import { getSingerEnrichTask, importSingerSync, importSingerSyncFile, previewSingerSync, searchSingerSyncCandidates, startSingerEnrichTask } from '@/api/admin'
import { downloadCsv } from '@/utils/export'

const emit = defineEmits(['imported'])

const searchForm = reactive({
  keyword: '',
  limit: 8
})

const fileForm = reactive({
  mode: 'UPSERT'
})

const enrichForm = reactive({
  limit: 120
})

const searching = ref(false)
const previewingId = ref('')
const importing = ref(false)
const importMode = ref('create')
const candidates = ref([])
const previewData = ref(null)
const selectedFile = ref(null)
const fileImporting = ref(false)
const fileImportResult = ref(null)
const enrichStarting = ref(false)
const enrichTask = ref(null)
const enrichResult = ref(null)
let enrichPollingTimer = null

const safeJsonParse = (value) => {
  if (!value) {
    return []
  }

  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed : []
  } catch (error) {
    console.error('解析同步预览数据失败', error)
    return []
  }
}

const parsedAlbums = computed(() => safeJsonParse(previewData.value?.albums))
const parsedSongs = computed(() => safeJsonParse(previewData.value?.songs))
const enriching = computed(() => ['PENDING', 'RUNNING'].includes(enrichTask.value?.status))
const enrichStatusLabel = computed(() => {
  const statusMap = {
    PENDING: '排队中',
    RUNNING: '执行中',
    COMPLETED: '已完成',
    FAILED: '失败'
  }
  return statusMap[enrichTask.value?.status] || '未开始'
})
const enrichProgress = computed(() => {
  const total = enrichTask.value?.totalRows || 0
  if (!total) {
    return 0
  }
  return Math.min(100, Math.round(((enrichTask.value?.processedRows || 0) / total) * 100))
})

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? url : `/${url}`
}

const getInitial = (value) => {
  if (!value) return '?'
  return value.trim().charAt(0).toUpperCase()
}

const handleSearch = async () => {
  if (!searchForm.keyword.trim()) {
    ElMessage.warning('请输入要搜索的歌手名称')
    return
  }

  searching.value = true
  try {
    const res = await searchSingerSyncCandidates({
      keyword: searchForm.keyword.trim(),
      limit: searchForm.limit
    })
    candidates.value = res.data || []
    if (!candidates.value.length) {
      ElMessage.info('没有找到可导入的候选歌手')
    }
  } finally {
    searching.value = false
  }
}

const handlePreview = async (row) => {
  previewingId.value = row.sourceId
  try {
    const res = await previewSingerSync({
      source: row.source,
      sourceId: row.sourceId,
      artistName: row.name
    })
    previewData.value = res.data
  } finally {
    previewingId.value = ''
  }
}

const handleImport = async (mode) => {
  if (!previewData.value) {
    return
  }

  importing.value = true
  importMode.value = mode
  try {
    await importSingerSync({
      source: previewData.value.source,
      sourceId: previewData.value.sourceId,
      artistName: previewData.value.name,
      mode,
      existingSingerId: previewData.value.existingSingerId
    })
    ElMessage.success(mode === 'update' ? '歌手资料已覆盖更新' : '歌手已导入本地库')
    emit('imported')
  } finally {
    importing.value = false
  }
}

const handleFileChange = (uploadFile) => {
  selectedFile.value = uploadFile.raw
  fileImportResult.value = null
}

const handleFileRemove = () => {
  selectedFile.value = null
  fileImportResult.value = null
}

const clearEnrichPolling = () => {
  if (enrichPollingTimer) {
    clearTimeout(enrichPollingTimer)
    enrichPollingTimer = null
  }
}

const applyEnrichTask = (task) => {
  enrichTask.value = task
  enrichResult.value = task?.result || {
    totalRows: 0,
    updatedCount: 0,
    skippedCount: 0,
    failedCount: 0,
    details: []
  }
}

const pollEnrichTask = async (taskId) => {
  try {
    const res = await getSingerEnrichTask(taskId)
    applyEnrichTask(res.data)
    if (['PENDING', 'RUNNING'].includes(res.data?.status)) {
      enrichPollingTimer = setTimeout(() => {
        pollEnrichTask(taskId)
      }, 2500)
      return
    }

    clearEnrichPolling()
    if (res.data?.status === 'COMPLETED') {
      ElMessage.success(res.data?.message || '缺失资料补全任务已完成')
      emit('imported')
    } else if (res.data?.status === 'FAILED') {
      ElMessage.error(res.data?.message || '缺失资料补全任务执行失败')
    }
  } catch (error) {
    clearEnrichPolling()
    ElMessage.error('补全任务状态查询失败')
  }
}

const handleEnrich = async () => {
  enrichStarting.value = true
  try {
    clearEnrichPolling()
    const res = await startSingerEnrichTask(enrichForm.limit)
    applyEnrichTask(res.data)
    if (['PENDING', 'RUNNING'].includes(res.data?.status)) {
      ElMessage.success('缺失资料补全任务已启动')
      enrichPollingTimer = setTimeout(() => {
        pollEnrichTask(res.data.taskId)
      }, 1200)
      return
    }

    if (res.data?.status === 'COMPLETED') {
      ElMessage.success(res.data?.message || '缺失资料补全任务已完成')
      emit('imported')
    }
  } finally {
    enrichStarting.value = false
  }
}

const handleFileImport = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择要导入的文件')
    return
  }

  const formData = new FormData()
  formData.append('file', selectedFile.value)

  fileImporting.value = true
  try {
    const res = await importSingerSyncFile(formData, fileForm.mode)
    fileImportResult.value = res.data
    ElMessage.success('批量导入已完成')
    emit('imported')
  } finally {
    fileImporting.value = false
  }
}

const downloadTemplate = () => {
  downloadCsv(
    'singer-import-template.csv',
    [
      { label: '歌手名称', value: 'name' },
      { label: '流派', value: 'genre' },
      { label: '国家地区', value: 'country' },
      { label: '简介', value: 'description' },
      { label: '出生日期', value: 'birthDate' },
      { label: '头像', value: 'avatar' },
      { label: '详情图', value: 'photo' },
      { label: '网易云链接', value: 'neteaseUrl' },
      { label: '专辑', value: 'albums' },
      { label: '热门歌曲', value: 'songs' }
    ],
    [
      {
        name: '示例歌手',
        genre: '流行',
        country: '中国大陆',
        description: '这里填写歌手简介',
        birthDate: '1990-01-01',
        avatar: '/avatar/example.jpg',
        photo: '/avatar/example-detail.jpg',
        neteaseUrl: 'https://music.163.com/#/artist?id=12345',
        albums: '示例专辑A|示例专辑B',
        songs: '代表作A@示例专辑A|代表作B@示例专辑B'
      }
    ]
  )
}

onBeforeUnmount(() => {
  clearEnrichPolling()
})
</script>

<style scoped lang="scss">
.sync-center {
  display: grid;
  gap: 18px;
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
  color: #fff;
  font-size: 16px;
  font-weight: 700;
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

.batch-import-grid {
  display: grid;
  grid-template-columns: minmax(280px, 0.9fr) minmax(0, 1.1fr);
  gap: 16px;
  margin-bottom: 18px;
}

.batch-panel {
  padding: 18px;
  border-radius: 18px;
  background: rgba(30, 41, 59, 0.58);
  border: 1px solid rgba(148, 163, 184, 0.12);
}

.sync-toolbar {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 120px 120px;
  gap: 12px;
  margin-bottom: 18px;
}

.inline-hints {
  margin-bottom: 18px;
}

.sync-table {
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

.candidate-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.candidate-avatar,
.preview-avatar {
  border: 1px solid rgba(255, 255, 255, 0.14);
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.9), rgba(56, 189, 248, 0.7));
  color: #fff;
}

.candidate-name,
.preview-name {
  color: #fff;
  font-weight: 700;
}

.candidate-subtitle,
.muted-text {
  color: #94a3b8;
  font-size: 12px;
}

.tag-group {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.duplicate-alert {
  margin-bottom: 18px;
}

.preview-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(320px, 0.9fr);
  gap: 18px;
}

.preview-main,
.preview-side {
  display: grid;
  gap: 16px;
}

.preview-hero {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px;
  border-radius: 18px;
  background: rgba(30, 41, 59, 0.68);
}

.preview-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  color: #cbd5e1;
  margin-top: 8px;
}

.preview-descriptions :deep(.el-descriptions__label) {
  width: 96px;
  color: #cbd5e1;
  background: rgba(15, 23, 42, 0.7);
}

.preview-descriptions :deep(.el-descriptions__content) {
  color: #fff;
  background: rgba(30, 41, 59, 0.55);
}

.json-panel {
  padding: 18px;
  border-radius: 18px;
  background: rgba(30, 41, 59, 0.58);
  border: 1px solid rgba(148, 163, 184, 0.12);
}

.panel-label {
  color: #fff;
  font-weight: 600;
  margin-bottom: 12px;
}

.panel-label-gap {
  margin-top: 18px;
}

.hint-list {
  display: grid;
  gap: 8px;
  color: #cbd5e1;
  font-size: 13px;
}

.upload-box {
  width: 100%;
}

.upload-icon {
  font-size: 28px;
  color: #7dd3fc;
  margin-bottom: 8px;
}

.upload-tip,
.selected-file {
  color: #94a3b8;
  font-size: 12px;
}

.selected-file {
  margin-top: 10px;
}

.import-result {
  display: grid;
  gap: 14px;
}

.sync-result {
  margin-top: 18px;
}

.result-summary {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}

.result-summary-compact {
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
}

.summary-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.6);
  color: #cbd5e1;

  strong {
    color: #fff;
    font-size: 18px;
  }

  &.success {
    border: 1px solid rgba(74, 222, 128, 0.25);
  }

  &.warning {
    border: 1px solid rgba(250, 204, 21, 0.22);
  }

  &.danger {
    border: 1px solid rgba(248, 113, 113, 0.22);
  }

  &.muted {
    border: 1px solid rgba(148, 163, 184, 0.18);
  }
}

.sync-progress {
  :deep(.el-progress-bar__outer) {
    background: rgba(15, 23, 42, 0.72);
  }
}

.progress-meta {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 10px;
  color: #94a3b8;
  font-size: 13px;
}

.json-list {
  display: grid;
  gap: 10px;
}

.json-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.6);
  color: #cbd5e1;

  strong {
    color: #fff;
  }
}

@media (max-width: 1080px) {
  .batch-import-grid,
  .preview-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .result-summary,
  .sync-toolbar {
    grid-template-columns: 1fr;
  }

  .card-header {
    flex-direction: column;
  }

  .header-actions {
    width: 100%;
  }
}
</style>
