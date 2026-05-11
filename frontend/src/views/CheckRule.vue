<template>
  <div class="check-rule-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>打卡规则配置</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增规则
          </el-button>
        </div>
      </template>
      
      <el-table :data="rules" stripe v-loading="loading">
        <el-table-column prop="ruleName" label="规则名称" width="150" />
        <el-table-column label="打卡时段" width="200">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="lateThreshold" label="迟到阈值(分钟)" width="120" />
        <el-table-column prop="absentThreshold" label="缺卡阈值(分钟)" width="120" />
        <el-table-column label="适用范围" width="150">
          <template #default="{ row }">
            <el-tag v-if="row.applyScope === 1">全校</el-tag>
            <el-tag v-else-if="row.applyScope === 2">指定楼栋</el-tag>
            <el-tag v-else type="info">自定义</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="editingId ? '编辑规则' : '新增规则'"
      width="500px"
    >
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
      >
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="如：晚归打卡" />
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker
            v-model="form.startTime"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="选择开始时间"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker
            v-model="form.endTime"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="选择结束时间"
          />
        </el-form-item>
        
        <el-form-item label="迟到阈值" prop="lateThreshold">
          <el-input-number 
            v-model="form.lateThreshold" 
            :min="0" 
            :max="120"
          />
          <span style="margin-left: 10px; color: #909399;">分钟</span>
        </el-form-item>
        
        <el-form-item label="缺卡阈值" prop="absentThreshold">
          <el-input-number 
            v-model="form.absentThreshold" 
            :min="0" 
            :max="180"
          />
          <span style="margin-left: 10px; color: #909399;">分钟</span>
        </el-form-item>
        
        <el-form-item label="适用范围" prop="applyScope">
          <el-radio-group v-model="form.applyScope">
            <el-radio :value="1">全校</el-radio>
            <el-radio :value="2">指定楼栋</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item 
          v-if="form.applyScope === 2" 
          label="选择楼栋" 
          prop="buildingIds"
        >
          <el-select 
            v-model="form.buildingIds" 
            multiple 
            placeholder="选择楼栋"
            style="width: 100%"
          >
            <el-option
              v-for="building in buildings"
              :key="building.id"
              :label="building.buildingName"
              :value="building.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="是否启用" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="规则说明"
          />
        </el-form-item>
        
        <el-divider content-position="left">位置验证（可选）</el-divider>
        
        <el-form-item label="允许打卡纬度">
          <el-input-number 
            v-model="form.allowedLatitude" 
            :precision="6"
            :min="-90"
            :max="90"
            placeholder="如：30.7617"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">西南交大犀浦：30.7617</span>
        </el-form-item>
        
        <el-form-item label="允许打卡经度">
          <el-input-number 
            v-model="form.allowedLongitude" 
            :precision="6"
            :min="-180"
            :max="180"
            placeholder="如：103.9656"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">西南交大犀浦：103.9656</span>
        </el-form-item>
        
        <el-form-item label="允许范围半径">
          <el-input-number 
            v-model="form.allowedRadius" 
            :min="50"
            :max="5000"
            :step="100"
          />
          <span style="margin-left: 10px; color: #909399;">米（默认500米）</span>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { 
  getCheckRules, 
  createCheckRule, 
  updateCheckRule, 
  deleteCheckRule 
} from '@/api/checkRule'
import { buildingAPI } from '@/api/building'

const loading = ref(false)
const submitting = ref(false)
const rules = ref([])
const buildings = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const form = ref({
  ruleName: '',
  startTime: '',
  endTime: '',
  lateThreshold: 15,
  absentThreshold: 30,
  applyScope: 1,
  buildingIds: [],
  status: 1,
  description: '',
  allowedLatitude: null,
  allowedLongitude: null,
  allowedRadius: 500
})

const formRules = {
  ruleName: [
    { required: true, message: '请输入规则名称', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  lateThreshold: [
    { required: true, message: '请设置迟到阈值', trigger: 'change' }
  ],
  absentThreshold: [
    { required: true, message: '请设置缺卡阈值', trigger: 'change' }
  ],
  applyScope: [
    { required: true, message: '请选择适用范围', trigger: 'change' }
  ]
}

// 加载规则列表
const loadRules = async () => {
  loading.value = true
  try {
    const res = await getCheckRules()
    rules.value = res.data || []
  } catch (error) {
    ElMessage.error('加载规则列表失败')
  } finally {
    loading.value = false
  }
}

// 加载楼栋列表
const loadBuildings = async () => {
  try {
    const res = await buildingAPI.list()
    buildings.value = res.data || []
  } catch (error) {
    console.error('加载楼栋列表失败', error)
  }
}

// 新增
const handleAdd = () => {
  editingId.value = null
  form.value = {
    ruleName: '',
    startTime: '',
    endTime: '',
    lateThreshold: 15,
    absentThreshold: 30,
    applyScope: 1,
    buildingIds: [],
    status: 1,
    description: '',
    allowedLatitude: null,
    allowedLongitude: null,
    allowedRadius: 500
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  editingId.value = row.id
  form.value = {
    ruleName: row.ruleName,
    startTime: row.startTime,
    endTime: row.endTime,
    lateThreshold: row.lateThreshold,
    absentThreshold: row.absentThreshold,
    applyScope: row.applyScope,
    buildingIds: row.buildingIds || [],
    status: row.status,
    description: row.description || '',
    allowedLatitude: row.allowedLatitude || null,
    allowedLongitude: row.allowedLongitude || null,
    allowedRadius: row.allowedRadius || 500
  }
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该规则吗？', '确认', { type: 'warning' })
    
    const res = await deleteCheckRule(row.id)
    if (res.success) {
      ElMessage.success('删除成功')
      loadRules()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + error.message)
    }
  }
}

// 提交
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    let res
    if (editingId.value) {
      res = await updateCheckRule(editingId.value, form.value)
    } else {
      res = await createCheckRule(form.value)
    }
    
    if (res.success) {
      ElMessage.success(editingId.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadRules()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败：' + error.message)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadRules()
  loadBuildings()
})
</script>

<style scoped>
.check-rule-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>