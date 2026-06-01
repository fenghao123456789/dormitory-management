<template>
  <div class="dorm-selection-container">
    <!-- 加载中 -->
    <div v-if="loading" class="state-box">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <!-- 无批次 -->
    <div v-else-if="!student.dormBatchId" class="state-box">
      <el-empty description="暂未分配选宿批次" />
    </div>

    <!-- 问卷未开放 -->
    <div v-else-if="batchRunning && !batchStarted" class="state-box">
      <el-empty description="问卷尚未开放">
        <template #image>
          <el-icon :size="60"><Clock /></el-icon>
        </template>
        <p class="state-hint">开放时间：{{ formatTime(batch.startTime) }} — {{ formatTime(batch.endTime) }}</p>
      </el-empty>
    </div>

    <!-- 问卷阶段：填写中 -->
    <div v-else-if="batchRunning && batchStarted && !batchEnded">
      <el-card class="batch-info-card">
        <div class="batch-header">
          <div>
            <h2>{{ batch.name }}</h2>
            <p class="batch-time">
              问卷开放：{{ formatTime(batch.startTime) }} — {{ formatTime(batch.endTime) }}
            </p>
          </div>
          <el-tag v-if="hasSubmitted" type="success">已提交</el-tag>
          <el-tag v-else type="warning">未提交</el-tag>
        </div>
        <el-alert
          v-if="hasSubmitted"
          title="你已提交过问卷，截止时间前可修改并重新提交"
          type="info"
          show-icon
          :closable="false"
        />
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>选宿问卷</span>
        </template>

        <el-form ref="formRef" :model="formData" label-position="top">
          <div v-for="q in questions" :key="q.id" class="question-block">
            <div class="question-header">
              <span class="question-text">{{ q.questionText }}</span>
              <el-tag v-if="q.isRequired" type="danger" size="small">必答</el-tag>
              <el-tag v-else type="info" size="small">选答</el-tag>
            </div>

            <el-radio-group v-model="formData[q.id]" class="option-group">
              <el-radio
                v-for="opt in q.options"
                :key="opt.id"
                :value="opt.id"
                class="option-item"
              >
                {{ opt.optionText }}
              </el-radio>
            </el-radio-group>
          </div>
        </el-form>

        <div class="form-footer">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
            提交问卷
          </el-button>
          <el-button size="large" @click="handleReset">重置</el-button>
        </div>
      </el-card>
    </div>

    <!-- 确认阶段：显示分配结果 -->
    <div v-else-if="batchConfirming || batchFinished">
      <el-card class="batch-info-card">
        <div class="batch-header">
          <div>
            <h2>{{ batch.name }}</h2>
            <p class="batch-time">
              确认截止：{{ formatTime(batch.confirmDeadline) }}
            </p>
          </div>
          <el-tag :type="batchConfirming ? 'warning' : 'info'">
            {{ batchConfirming ? '确认中' : '已结束' }}
          </el-tag>
        </div>
      </el-card>

      <el-card v-if="allocation" class="result-card">
        <template #header>
          <span>分配结果</span>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="房间号">{{ allocation.roomNumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="床位号">{{ allocation.bedNumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="匹配度">{{ allocation.matchScore }}%</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="allocationStatusTag(allocation.status)">
              {{ allocationStatusLabel(allocation.status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="batchConfirming && allocation.status === 'recommended'" class="action-bar">
          <el-button type="primary" @click="handleConfirm" :loading="confirmLoading">
            确认入住
          </el-button>
          <el-button
            type="warning"
            @click="handleReallocate"
            :loading="reallocateLoading"
            :disabled="reallocationUsed >= 1"
          >
            重新匹配
          </el-button>
          <span v-if="reallocationUsed >= 1" class="text-hint">
            (已使用重新匹配机会)
          </span>
        </div>
      </el-card>

      <el-card v-else class="result-card">
        <el-empty description="暂无分配结果" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Clock } from '@element-plus/icons-vue'
import { dormSelectionAPI } from '@/api/dormSelection'

const loading = ref(true)
const submitting = ref(false)
const confirmLoading = ref(false)
const reallocateLoading = ref(false)
const formRef = ref(null)

const student = reactive({ dormBatchId: null })
const batch = reactive({ id: null, name: '', startTime: '', endTime: '', confirmDeadline: '', matchStatus: '' })
const allocation = ref(null)
const questions = ref([])
const hasSubmitted = ref(false)
const reallocationUsed = ref(0)
const formData = reactive({})

const batchRunning = computed(() => batch.matchStatus === 'running')
const batchConfirming = computed(() => batch.matchStatus === 'confirming')
const batchFinished = computed(() => batch.matchStatus === 'finished')

const batchStarted = computed(() => {
  if (!batch.startTime) return false
  return new Date() >= new Date(batch.startTime)
})

const batchEnded = computed(() => {
  if (!batch.endTime) return false
  return new Date() > new Date(batch.endTime)
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
  })
}

const allocationStatusTag = (s) => {
  return { recommended: 'warning', confirmed: 'success', auto_confirmed: 'info', adjusted: 'primary' }[s] || 'info'
}
const allocationStatusLabel = (s) => {
  return { recommended: '待确认', confirmed: '已确认', auto_confirmed: '自动确认', adjusted: '已调整' }[s] || s
}

const loadSurvey = async () => {
  loading.value = true
  try {
    const res = await dormSelectionAPI.mySurvey()
    const data = res.data

    Object.assign(student, data.student || {})
    if (data.batch) {
      Object.assign(batch, data.batch)
      reallocationUsed.value = data.batch.reallocationUsed || 0
    }
    hasSubmitted.value = data.student?.hasSubmitted || false
    allocation.value = data.allocation || null

    const qs = data.questions || []
    questions.value = qs
    qs.forEach(q => {
      const selectedOpt = q.options?.find(o => o.selected)
      if (selectedOpt) {
        formData[q.id] = selectedOpt.id
      }
    })
  } catch (error) {
    ElMessage.error(error.message || '加载问卷失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  const requiredQIds = questions.value
    .filter(q => q.isRequired)
    .map(q => q.id)

  for (const qId of requiredQIds) {
    if (!formData[qId]) {
      const q = questions.value.find(q => q.id === qId)
      ElMessage.warning(`请回答必答题：${q?.questionText || qId}`)
      return
    }
  }

  const answers = Object.entries(formData)
    .filter(([, optionId]) => optionId != null)
    .map(([qId, optionId]) => ({
      qId: Number(qId),
      optionId: Number(optionId)
    }))

  if (answers.length === 0) {
    ElMessage.warning('请至少回答一道题目')
    return
  }

  submitting.value = true
  try {
    await dormSelectionAPI.submitAnswers(answers)
    ElMessage.success('提交成功')
    hasSubmitted.value = true
    loadSurvey()
  } catch (error) {
    ElMessage.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  questions.value.forEach(q => {
    formData[q.id] = null
  })
  loadSurvey()
}

const handleConfirm = async () => {
  confirmLoading.value = true
  try {
    await dormSelectionAPI.confirmAllocation()
    ElMessage.success('确认入住成功')
    loadSurvey()
  } catch (error) {
    ElMessage.error(error.message || '确认失败')
  } finally {
    confirmLoading.value = false
  }
}

const handleReallocate = async () => {
  reallocateLoading.value = true
  try {
    await dormSelectionAPI.requestReallocation()
    ElMessage.success('已申请重新匹配，请等待新结果')
    loadSurvey()
  } catch (error) {
    ElMessage.error(error.message || '重新匹配失败')
  } finally {
    reallocateLoading.value = false
  }
}

onMounted(() => {
  loadSurvey()
})
</script>

<style scoped>
.dorm-selection-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  background: #fff;
  border-radius: 8px;
}

.state-hint {
  margin-top: 12px;
  color: #909399;
  font-size: 14px;
}

.batch-info-card {
  margin-bottom: 20px;
}

.batch-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.batch-header h2 {
  margin: 0 0 8px 0;
  font-size: 20px;
}

.batch-time {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.form-card {
  margin-bottom: 20px;
}

.result-card {
  margin-bottom: 20px;
}

.action-bar {
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.text-hint {
  color: #909399;
  font-size: 13px;
}

.question-block {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.question-block:last-child {
  border-bottom: none;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.question-text {
  font-size: 15px;
  font-weight: 500;
}

.option-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-item {
  padding: 10px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  margin: 0;
  width: 100%;
}

.option-item:hover {
  border-color: #409eff;
}

.form-footer {
  display: flex;
  gap: 12px;
  padding-top: 20px;
}
</style>
