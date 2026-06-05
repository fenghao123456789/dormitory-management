<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon building">
              <el-icon :size="32"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.buildingCount }}</div>
              <div class="stat-label">楼栋总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon room">
              <el-icon :size="32"><House /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.roomCount }}</div>
              <div class="stat-label">房间总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon student">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.studentCount }}</div>
              <div class="stat-label">入住学生</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon repair">
              <el-icon :size="32"><Tools /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingRepairs }}</div>
              <div class="stat-label">待处理报修</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 选宿统计 -->
    <el-row :gutter="20" style="margin-top: 20px" v-if="dormStats.activeBatches !== undefined">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon dorm-batch">
              <el-icon :size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dormStats.activeBatches }}</div>
              <div class="stat-label">活跃批次</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon dorm-allocated">
              <el-icon :size="32"><Checked /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dormStats.totalAllocated }}</div>
              <div class="stat-label">总分配人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon dorm-score">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dormStats.avgMatchScore }}</div>
              <div class="stat-label">平均匹配度</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon dorm-pending">
              <el-icon :size="32"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dormStats.pendingConfirm }}</div>
              <div class="stat-label">待确认人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 快捷操作 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/admin/buildings')">
              <el-icon><OfficeBuilding /></el-icon>
              楼栋管理
            </el-button>
            <el-button type="success" @click="$router.push('/admin/rooms')">
              <el-icon><House /></el-icon>
              房间管理
            </el-button>
            <el-button type="warning" @click="$router.push('/admin/students')">
              <el-icon><User /></el-icon>
              学生管理
            </el-button>
            <el-button @click="$router.push('/admin/visitors')">
              <el-icon><Avatar /></el-icon>
              访客登记
            </el-button>
            <el-button type="danger" @click="$router.push('/admin/repairs')">
              <el-icon><Tools /></el-icon>
              报修管理
            </el-button>
            <el-button type="info" @click="$router.push('/admin/utility-fees')">
              <el-icon><Coin /></el-icon>
              水电费用
            </el-button>
            <el-button @click="$router.push('/admin/announcements')">
              <el-icon><Bell /></el-icon>
              公告通知
            </el-button>
            <el-button type="primary" @click="$router.push('/admin/dorm-batches')">
              <el-icon><Calendar /></el-icon>
              批次管理
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <!-- 最近公告 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>最新公告</span>
              <el-button type="primary" link @click="$router.push('/announcements')">
                查看全部
              </el-button>
            </div>
          </template>
          <div class="announcement-list" v-loading="loadingAnnouncements">
            <div
              v-for="item in announcements"
              :key="item.id"
              class="announcement-item"
              @click="viewAnnouncement(item)"
            >
              <div class="announcement-title">
                <el-tag v-if="item.isTop === 1" type="danger" size="small">置顶</el-tag>
                <el-tag :type="getTypeTag(item.type)" size="small">{{ getTypeLabel(item.type) }}</el-tag>
                <span>{{ item.title }}</span>
              </div>
              <div class="announcement-time">{{ formatDate(item.publishTime) }}</div>
            </div>
            <el-empty v-if="announcements.length === 0" description="暂无公告" />
          </div>
        </el-card>
      </el-col>
      
      <!-- 入住统计 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>房间入住情况</span>
          </template>
          <div class="room-stats">
            <div class="stat-item">
              <span class="label">空闲房间</span>
              <el-progress :percentage="roomPercentage.free" :stroke-width="20" status="success" />
              <span class="count">{{ stats.freeRooms }} 间</span>
            </div>
            <div class="stat-item">
              <span class="label">部分入住</span>
              <el-progress :percentage="roomPercentage.partial" :stroke-width="20" />
              <span class="count">{{ stats.partialRooms }} 间</span>
            </div>
            <div class="stat-item">
              <span class="label">满员房间</span>
              <el-progress :percentage="roomPercentage.full" :stroke-width="20" status="exception" />
              <span class="count">{{ stats.fullRooms }} 间</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 报修状态统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>报修状态分布</span>
          </template>
          <div class="repair-stats">
            <div class="repair-item">
              <div class="repair-status">
                <el-tag type="info">待处理</el-tag>
                <span class="count">{{ repairStats.pending || 0 }}</span>
              </div>
              <el-progress :percentage="getRepairPercentage('pending')" :show-text="false" />
            </div>
            <div class="repair-item">
              <div class="repair-status">
                <el-tag type="warning">处理中</el-tag>
                <span class="count">{{ repairStats.processing || 0 }}</span>
              </div>
              <el-progress :percentage="getRepairPercentage('processing')" :show-text="false" color="#e6a23c" />
            </div>
            <div class="repair-item">
              <div class="repair-status">
                <el-tag type="primary">已完成</el-tag>
                <span class="count">{{ repairStats.completed || 0 }}</span>
              </div>
              <el-progress :percentage="getRepairPercentage('completed')" :show-text="false" color="#409eff" />
            </div>
            <div class="repair-item">
              <div class="repair-status">
                <el-tag type="success">已关闭</el-tag>
                <span class="count">{{ repairStats.closed || 0 }}</span>
              </div>
              <el-progress :percentage="getRepairPercentage('closed')" :show-text="false" color="#67c23a" />
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 水电费统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>水电费概览</span>
          </template>
          <div class="utility-stats">
            <div class="utility-item">
              <span class="label">本月应收水费</span>
              <span class="value">¥{{ utilityStats.waterFee || '0.00' }}</span>
            </div>
            <div class="utility-item">
              <span class="label">本月应收电费</span>
              <span class="value">¥{{ utilityStats.electricFee || '0.00' }}</span>
            </div>
            <div class="utility-item">
              <span class="label">本月已缴费</span>
              <span class="value success">¥{{ utilityStats.paidAmount || '0.00' }}</span>
            </div>
            <div class="utility-item">
              <span class="label">本月待缴费</span>
              <span class="value danger">¥{{ utilityStats.unpaidAmount || '0.00' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 公告详情对话框 -->
    <el-dialog v-model="announcementDialogVisible" title="公告详情" width="600px">
      <div class="announcement-detail" v-if="currentAnnouncement">
        <h2>{{ currentAnnouncement.title }}</h2>
        <div class="meta">
          <el-tag :type="getTypeTag(currentAnnouncement.type)">
            {{ getTypeLabel(currentAnnouncement.type) }}
          </el-tag>
          <span class="publisher">{{ currentAnnouncement.publisherName }}</span>
          <span class="time">{{ formatDate(currentAnnouncement.publishTime) }}</span>
        </div>
        <el-divider />
        <div class="content">{{ currentAnnouncement.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  OfficeBuilding,
  House,
  User,
  Tools,
  Avatar,
  Coin,
  Bell,
  Calendar,
  Checked,
  TrendCharts,
  Clock
} from '@element-plus/icons-vue'
import announcementAPI from '../api/announcement'

const router = useRouter()

const loadingAnnouncements = ref(false)
const announcements = ref([])
const currentAnnouncement = ref(null)
const announcementDialogVisible = ref(false)

const stats = reactive({
  buildingCount: 0,
  roomCount: 0,
  studentCount: 0,
  freeRooms: 0,
  partialRooms: 0,
  fullRooms: 0,
  pendingRepairs: 0
})

const repairStats = reactive({
  pending: 0,
  processing: 0,
  completed: 0,
  closed: 0
})

const utilityStats = reactive({
  waterFee: '0.00',
  electricFee: '0.00',
  paidAmount: '0.00',
  unpaidAmount: '0.00'
})

const dormStats = reactive({
  activeBatches: undefined,
  totalAllocated: 0,
  avgMatchScore: '0.0',
  pendingConfirm: 0
})

const roomPercentage = computed(() => {
  const total = stats.roomCount || 1
  return {
    free: Math.round((stats.freeRooms / total) * 100),
    partial: Math.round((stats.partialRooms / total) * 100),
    full: Math.round((stats.fullRooms / total) * 100)
  }
})

const getRepairPercentage = (status) => {
  const total = (repairStats.pending || 0) + (repairStats.processing || 0) + 
                (repairStats.completed || 0) + (repairStats.closed || 0) || 1
  return Math.round(((repairStats[status] || 0) / total) * 100)
}

const getTypeTag = (type) => {
  const tags = { 0: 'info', 1: 'warning', 2: 'danger' }
  return tags[type] || 'info'
}

const getTypeLabel = (type) => {
  const labels = { 0: '普通', 1: '重要', 2: '紧急' }
  return labels[type] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const viewAnnouncement = async (item) => {
  try {
    const res = await announcementAPI.getById(item.id)
    currentAnnouncement.value = res.data
    announcementDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载公告详情失败')
  }
}

const loadStats = async () => {
  try {
    const res = await fetch('/api/dashboard/overview', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    const data = await res.json()
    if (data.code === 200 && data.data) {
      Object.assign(stats, data.data)
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const loadRepairStats = async () => {
  try {
    const res = await fetch('/api/dashboard/repair', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    const data = await res.json()
    if (data.code === 200 && data.data) {
      Object.assign(repairStats, data.data)
    }
  } catch (error) {
    console.error('加载报修统计失败', error)
  }
}

const loadUtilityStats = async () => {
  try {
    const res = await fetch('/api/dashboard/utility', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    const data = await res.json()
    if (data.code === 200 && data.data) {
      Object.assign(utilityStats, data.data)
    }
  } catch (error) {
    console.error('加载水电费统计失败', error)
  }
}

const loadAnnouncements = async () => {
  loadingAnnouncements.value = true
  try {
    const res = await announcementAPI.getPublished()
    announcements.value = (res.data || []).slice(0, 5)
  } catch (error) {
    console.error('加载公告失败', error)
  } finally {
    loadingAnnouncements.value = false
  }
}

const loadDormStats = async () => {
  try {
    const res = await fetch('/api/dashboard/dorm-stats', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    const data = await res.json()
    if (data.code === 200 && data.data) {
      Object.assign(dormStats, data.data)
    }
  } catch (error) {
    console.error('加载选宿统计失败', error)
  }
}

onMounted(() => {
  loadStats()
  loadRepairStats()
  loadUtilityStats()
  loadAnnouncements()
  loadDormStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: white;
}

.stat-icon.building {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.room {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-icon.student {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.repair {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-icon.dorm-batch {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.dorm-allocated {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-icon.dorm-score {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.dorm-pending {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.quick-actions .el-button {
  width: calc(50% - 6px);
}

.announcement-list {
  max-height: 300px;
  overflow-y: auto;
}

.announcement-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.announcement-item:hover {
  background-color: #f5f7fa;
}

.announcement-item:last-child {
  border-bottom: none;
}

.announcement-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #303133;
}

.announcement-title .el-tag {
  flex-shrink: 0;
}

.announcement-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  margin-left: 70px;
}

.room-stats .stat-item {
  margin-bottom: 16px;
}

.room-stats .stat-item:last-child {
  margin-bottom: 0;
}

.room-stats .label {
  display: inline-block;
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.room-stats .count {
  float: right;
  font-size: 14px;
  color: #909399;
}

.repair-stats .repair-item {
  margin-bottom: 12px;
}

.repair-stats .repair-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.repair-stats .count {
  font-weight: bold;
  color: #303133;
}

.utility-stats .utility-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.utility-stats .utility-item:last-child {
  border-bottom: none;
}

.utility-stats .label {
  color: #606266;
}

.utility-stats .value {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.utility-stats .value.success {
  color: #67c23a;
}

.utility-stats .value.danger {
  color: #f56c6c;
}

.announcement-detail h2 {
  margin: 0 0 16px 0;
  font-size: 20px;
}

.announcement-detail .meta {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #909399;
  font-size: 14px;
}

.announcement-detail .content {
  line-height: 1.8;
  white-space: pre-wrap;
}
</style>