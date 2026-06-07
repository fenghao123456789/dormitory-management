<template>
  <div class="room-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>房间管理</span>
          <div class="header-actions">
            <el-select v-model="filterBuildingId" placeholder="选择楼栋" clearable @change="onFilterChange" style="margin-right: 10px;">
              <el-option
                v-for="b in buildings"
                :key="b.id"
                :label="b.name"
                :value="b.id"
              />
            </el-select>
            <el-button type="primary" @click="handleAdd" v-if="isAdmin">
              <el-icon><Plus /></el-icon>
              添加房间
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="rooms" v-loading="loading" stripe>
        <el-table-column prop="roomNumber" label="房间号" width="120" />
        <el-table-column label="所属楼栋" width="120">
          <template #default="{ row }">
            {{ getBuildingName(row.buildingId) }}
          </template>
        </el-table-column>
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="capacity" label="容量" width="80" />
        <el-table-column prop="currentCount" label="已入住" width="80">
          <template #default="{ row }">
            <el-tag :type="row.currentCount >= row.capacity ? 'danger' : 'success'">
              {{ row.currentCount }} / {{ row.capacity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
              :disabled="!isAdmin"
            />
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right" v-if="isAdmin">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑房间' : '添加房间'"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属楼栋" prop="buildingId">
          <el-select v-model="form.buildingId" placeholder="请选择楼栋" style="width: 100%;">
            <el-option
              v-for="b in buildings"
              :key="b.id"
              :label="b.name"
              :value="b.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="form.roomNumber" placeholder="如：101" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="form.floor" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" rows="3" />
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
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getRooms, createRoom, updateRoom, deleteRoom, updateRoomStatus } from '../api/room'
import { buildingAPI } from '../api/building'

const loading = ref(false)
const rooms = ref([])
const buildings = ref([])
const filterBuildingId = ref(null)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  buildingId: null,
  roomNumber: '',
  floor: 1,
  capacity: 4,
  remark: ''
})

const rules = {
  buildingId: [{ required: true, message: '请选择楼栋', trigger: 'change' }],
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }]
}

const isAdmin = computed(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return user.role?.toUpperCase() === 'ADMIN'
})

const getBuildingName = (buildingId) => {
  const building = buildings.value.find(b => b.id === buildingId)
  return building ? building.name : '-'
}

const loadBuildings = async () => {
  try {
    const res = await buildingAPI.list()
    buildings.value = res.data
  } catch (error) {
    console.error('加载楼栋列表失败')
  }
}

// 使用 watch 响应 v-model 的分页变化
watch(currentPage, (newVal, oldVal) => {
  if (newVal !== oldVal) {
    console.log('页码变化：', oldVal, '->', newVal)
    loadRooms()
  }
})

watch(pageSize, (newVal, oldVal) => {
  if (newVal !== oldVal) {
    console.log('每页条数变化：', oldVal, '->', newVal)
    currentPage.value = 1
    loadRooms()
  }
})

const onFilterChange = () => {
  currentPage.value = 1
  // 如果 currentPage 已为 1，watch 不会触发，需要手动加载
  if (currentPage.value === 1 && filterBuildingId.value !== undefined) {
    loadRooms()
  }
}

const loadRooms = async () => {
  loading.value = true
  try {
    // 同时发送多种参数名，兼容各种后端
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      page: currentPage.value,
      size: pageSize.value
    }
    if (filterBuildingId.value) {
      params.buildingId = filterBuildingId.value
    }
    console.log('发送的分页参数：', params)
    const res = await getRooms(params)
    console.log('后端返回结果：', res)
    // 兼容 list/content/rows + total/totalElements/count 多种后端格式
    const data = res.data || res
    rooms.value = data.list || data.content || data.rows || data
    total.value = data.total || data.totalElements || data.count || 0
  } catch (error) {
    ElMessage.error('加载房间列表失败')
    console.error('加载房间列表错误：', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    buildingId: filterBuildingId.value || null,
    roomNumber: '',
    floor: 1,
    capacity: 4,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    if (isEdit.value) {
      await updateRoom(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createRoom(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadRooms()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除房间 ${row.roomNumber} 吗？`, '提示', {
      type: 'warning'
    })
    await deleteRoom(row.id)
    ElMessage.success('删除成功')
    loadRooms()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleStatusChange = async (row) => {
  try {
    await updateRoomStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

onMounted(() => {
  loadBuildings()
  loadRooms()
})
</script>

<style scoped>
.room-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}
</style>