<template>
  <div class="inspection-plan">
    <div class="page-header">
      <h2>检查计划管理</h2>
      <div class="header-actions">
        <el-input
          v-model="searchText"
          placeholder="搜索计划名称"
          style="width: 200px; margin-right: 10px"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="filterType" placeholder="检查类型" style="width: 120px; margin-right: 10px" @change="handleFilter">
          <el-option label="全部" :value="null" />
          <el-option label="安全检查" value="SAFETY" />
          <el-option label="卫生检查" value="HYGIENE" />
          <el-option label="综合检查" value="COMPREHENSIVE" />
        </el-select>
        <el-select v-model="filterStatus" placeholder="状态筛选" style="width: 120px; margin-right: 10px" @change="handleFilter">
          <el-option label="全部" :value="null" />
          <el-option label="待执行" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-button type="primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          新增计划
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <el-card class="stat-card pending">
        <div class="stat-content">
          <div class="stat-number">{{ pendingCount }}</div>
          <div class="stat-label">待执行</div>
        </div>
      </el-card>
      <el-card class="stat-card processing">
        <div class="stat-content">
          <div class="stat-number">{{ processingCount }}</div>
          <div class="stat-label">进行中</div>
        </div>
      </el-card>
      <el-card class="stat-card completed">
        <div class="stat-content">
          <div class="stat-number">{{ completedCount }}</div>
          <div class="stat-label">已完成</div>
        </div>
      </el-card>
    </div>

    <!-- 计划列表 -->
    <el-card>
      <el-table :data="plans" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="计划名称" min-width="150" />
        <el-table-column label="检查类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="buildingName" label="楼栋" width="120" />
        <el-table-column prop="floorRange" label="楼层范围" width="100" />
        <el-table-column label="计划时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.planDate) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="创建人" width="100" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0" 
              type="success" 
              size="small"
              @click="handleStatusChange(row, 1)"
            >
              开始执行
            </el-button>
            <el-button 
              v-if="row.status === 1" 
              type="warning" 
              size="small"
              @click="handleStatusChange(row, 2)"
            >
              完成检查
            </el-button>
            <el-button type="primary" size="small" @click="showEditDialog(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑计划' : '新增计划'"
      width="600px"
    >
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="计划名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入计划名称" />
        </el-form-item>
        <el-form-item label="检查类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择检查类型" style="width: 100%">
            <el-option label="安全检查" value="SAFETY" />
            <el-option label="卫生检查" value="HYGIENE" />
            <el-option label="综合检查" value="COMPREHENSIVE" />
          </el-select>
        </el-form-item>
        <el-form-item label="检查楼栋" prop="buildingId">
          <el-select v-model="form.buildingId" placeholder="请选择楼栋" style="width: 100%">
            <el-option 
              v-for="building in buildings" 
              :key="building.id" 
              :label="building.name" 
              :value="building.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层范围" prop="floorRange">
          <el-input v-model="form.floorRange" placeholder="如: 1-6 或 1,2,3" />
        </el-form-item>
        <el-form-item label="计划时间" prop="planDate">
          <el-date-picker
            v-model="form.planDate"
            type="datetime"
            placeholder="选择计划时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="计划描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入计划描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getPlans, createPlan, updatePlan, deletePlan } from '../api/inspection'
import api from '../utils/api'

const plans = ref([])
const buildings = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const searchText = ref('')
const filterType = ref(null)
const filterStatus = ref(null)

// 统计数据
const pendingCount = computed(() => plans.value.filter(p => p.status === 0).length)
const processingCount = computed(() => plans.value.filter(p => p.status === 1).length)
const completedCount = computed(() => plans.value.filter(p => p.status === 2).length)

const form = reactive({
  id: null,
  title: '',
  type: null,
  buildingId: null,
  floorRange: '',
  planDate: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择检查类型', trigger: 'change' }],
  buildingId: [{ required: true, message: '请选择楼栋', trigger: 'change' }],
  planDate: [{ required: true, message: '请选择计划时间', trigger: 'change' }]
}

// 类型映射
const getTypeName = (type) => {
  const types = { SAFETY: '安全检查', HYGIENE: '卫生检查', COMPREHENSIVE: '综合检查' }
  return types[type] || '未知'
}

const getTypeTagType = (type) => {
  const types = { SAFETY: 'danger', HYGIENE: 'success', COMPREHENSIVE: 'warning' }
  return types[type] || 'info'
}

// 状态映射
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

const getStatusName = (status) => {
  const names = { 0: '待执行', 1: '进行中', 2: '已完成', 3: '已取消' }
  return names[status] || '未知'
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 加载计划列表
const loadPlans = async () => {
  try {
    const res = await getPlans()
    if (res.code === 200) {
      plans.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载计划列表失败')
  }
}

// 加载楼栋列表
const loadBuildings = async () => {
  try {
    const res = await api.get('/buildings')
    if (res.code === 200) {
      buildings.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载楼栋列表失败')
  }
}

// 搜索
const handleSearch = async () => {
  if (!searchText.value) {
    loadPlans()
    return
  }
  try {
    const res = await getPlans({ title: searchText.value })
    if (res.code === 200) {
      plans.value = res.data
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  }
}

// 筛选
const handleFilter = async () => {
  if (filterType.value === null && filterStatus.value === null) {
    loadPlans()
    return
  }
  try {
    const params = {}
    if (filterType.value) params.type = filterType.value
    if (filterStatus.value !== null) params.status = filterStatus.value
    const res = await getPlans(params)
    if (res.code === 200) {
      plans.value = res.data
    }
  } catch (error) {
    ElMessage.error('筛选失败')
  }
}

// 显示新增对话框
const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    type: null,
    buildingId: null,
    floorRange: '',
    planDate: '',
    description: ''
  })
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    type: row.type,
    buildingId: row.buildingId,
    floorRange: row.floorRange,
    planDate: row.planDate ? row.planDate.replace('T', ' ').substring(0, 19) : '',
    description: row.description
  })
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      if (isEdit.value) {
        await updatePlan(form.id, form)
        ElMessage.success('更新成功')
      } else {
        await createPlan(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadPlans()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  })
}

// 状态更新
const handleStatusChange = async (row, status) => {
  try {
    const statusName = status === 1 ? '开始执行' : '完成检查'
    await ElMessageBox.confirm(`确认${statusName}？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await updatePlan(row.id, { ...row, status })
    ElMessage.success('状态更新成功')
    loadPlans()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该检查计划？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deletePlan(row.id)
    ElMessage.success('删除成功')
    loadPlans()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadPlans()
  loadBuildings()
})
</script>

<style scoped>
.inspection-plan {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  align-items: center;
}

.stats-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  max-width: 200px;
}

.stat-content {
  text-align: center;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.pending .stat-number { color: #909399; }
.processing .stat-number { color: #e6a23c; }
.completed .stat-number { color: #67c23a; }
</style>