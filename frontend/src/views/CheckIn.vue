<template>
  <div class="check-in-container">
    <el-row :gutter="20">
      <!-- 左侧：打卡操作 -->
      <el-col :span="8">
        <el-card class="check-in-card">
          <template #header>
            <div class="card-header">
              <span>归寝打卡</span>
            </div>
          </template>
          
          <div class="check-in-info">
            <!-- 定位状态 -->
            <div class="location-section" style="margin-bottom: 15px;">
              <el-alert
                v-if="locationError"
                :title="locationError"
                type="error"
                :closable="false"
                show-icon
              />
              <el-alert
                v-else-if="currentLocation"
                :title="`当前位置：${currentLocation.latitude.toFixed(6)}, ${currentLocation.longitude.toFixed(6)}`"
                type="success"
                :closable="false"
                show-icon
              >
                <template #default>
                  <span>精度：约 {{ Math.round(currentLocation.accuracy) }} 米</span>
                </template>
              </el-alert>
              <el-alert
                v-else-if="locating"
                title="正在获取位置信息..."
                type="info"
                :closable="false"
                show-icon
              />
            </div>
            
            <div class="time-display">
              <div class="current-time">{{ currentTime }}</div>
              <div class="current-date">{{ currentDate }}</div>
            </div>
            
            <el-divider />
            
            <div class="status-info" v-if="todayStatus">
              <el-tag :type="todayStatus.checkedIn ? 'success' : 'info'" size="large">
                {{ todayStatus.checkedIn ? '今日已打卡' : '今日未打卡' }}
              </el-tag>
              <div class="check-time" v-if="todayStatus.checkTime">
                打卡时间：{{ todayStatus.checkTime }}
              </div>
            </div>
            
            <el-button 
              type="primary" 
              size="large" 
              class="check-in-btn"
              :disabled="checking || (todayStatus && todayStatus.checkedIn)"
              @click="handleCheckIn"
            >
              <el-icon><Position /></el-icon>
              {{ checking ? '打卡中...' : '立即打卡' }}
            </el-button>
          </div>
        </el-card>
        
        <!-- 规则提示 -->
        <el-card class="rule-card">
          <template #header>
            <span>打卡规则</span>
          </template>
          <div class="rule-content" v-if="checkRule">
            <p><strong>打卡时间：</strong>
              {{ checkRule.checkInStartTime }} - {{ checkRule.checkInEndTime }}
            </p>
            <p><strong>允许迟到：</strong>{{ checkRule.lateThreshold }} 分钟</p>
            <p><strong>允许早退：</strong>{{ checkRule.earlyLeaveThreshold }} 分钟</p>
            <p><strong>说明：</strong>{{ checkRule.description || '无' }}</p>
          </div>
          <el-empty v-else description="暂无规则" :image-size="60" />
        </el-card>
      </el-col>
      
      <!-- 右侧：打卡记录 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的打卡记录</span>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                @change="loadRecords"
              />
            </div>
          </template>
          
          <el-table :data="records" stripe v-loading="loading">
            <el-table-column prop="checkInTime" label="打卡时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.checkInTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="checkType" label="打卡方式" width="120">
              <template #default="{ row }">
                {{ getCheckTypeText(row.checkType) }}
              </template>
            </el-table-column>
            <el-table-column prop="buildingName" label="楼栋" />
            <el-table-column prop="roomNumber" label="房间" />
            <el-table-column prop="remark" label="备注" />
          </el-table>
          
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadRecords"
            @current-change="loadRecords"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Position } from '@element-plus/icons-vue'
import { checkIn, getMyRecords, getTodayStatus } from '@/api/checkIn'
import { getActiveRules } from '@/api/checkRule'

const currentTime = ref('')
const currentDate = ref('')
const checking = ref(false)
const loading = ref(false)
const todayStatus = ref(null)
const checkRule = ref(null)
const records = ref([])
const dateRange = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

// 定位相关
const currentLocation = ref(null)
const locating = ref(false)
const locationError = ref(null)

let timeInterval = null

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  currentDate.value = now.toLocaleDateString('zh-CN', { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long'
  })
}

// 获取GPS定位
const getLocation = () => {
  if (!navigator.geolocation) {
    locationError.value = '您的浏览器不支持定位功能'
    return
  }

  locating.value = true
  locationError.value = null

  navigator.geolocation.getCurrentPosition(
    (position) => {
      currentLocation.value = {
        latitude: position.coords.latitude,
        longitude: position.coords.longitude,
        accuracy: position.coords.accuracy
      }
      locating.value = false
      ElMessage.success('位置获取成功')
    },
    (error) => {
      locating.value = false
      switch (error.code) {
        case error.PERMISSION_DENIED:
          locationError.value = '您拒绝了位置请求，请允许获取位置信息'
          break
        case error.POSITION_UNAVAILABLE:
          locationError.value = '无法获取位置信息，请检查定位是否开启'
          break
        case error.TIMEOUT:
          locationError.value = '获取位置超时，请重试'
          break
        default:
          locationError.value = '获取位置失败：' + error.message
      }
    },
    {
      enableHighAccuracy: true,
      timeout: 10000,
      maximumAge: 0
    }
  )
}

// 打卡
const handleCheckIn = async () => {
  // 如果没有位置信息且没有错误，尝试获取定位
  if (!currentLocation.value && !locationError.value) {
    getLocation()
    ElMessage.warning('正在获取位置信息，请稍后重试')
    return
  }

  checking.value = true
  try {
    const data = {
      checkType: 0 // 定位打卡
    }
    
    // 添加位置信息
    if (currentLocation.value) {
      data.latitude = currentLocation.value.latitude
      data.longitude = currentLocation.value.longitude
      data.locationAccuracy = currentLocation.value.accuracy
    }
    
    // 添加设备信息
    data.deviceInfo = navigator.userAgent
    
    const res = await checkIn(data)
    if (res.success || res.data) {
      ElMessage.success('打卡成功！')
      loadTodayStatus()
      loadRecords()
    } else {
      ElMessage.error(res.message || '打卡失败')
    }
  } catch (error) {
    ElMessage.error('打卡失败：' + error.message)
  } finally {
    checking.value = false
  }
}

// 加载今日状态
const loadTodayStatus = async () => {
  try {
    const res = await getTodayStatus()
    todayStatus.value = res.data
  } catch (error) {
    console.error('加载今日状态失败', error)
  }
}

// 加载打卡记录
const loadRecords = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getMyRecords(params)
    records.value = res.data || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载记录失败', error)
  } finally {
    loading.value = false
  }
}

// 加载规则
const loadRules = async () => {
  try {
    const res = await getActiveRules()
    if (res.data && res.data.length > 0) {
      checkRule.value = res.data[0]
    }
  } catch (error) {
    console.error('加载规则失败', error)
  }
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    0: 'success',   // 正常
    1: 'warning',   // 迟到
    2: 'danger',    // 缺卡
    3: 'info'       // 请假
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    0: '正常',
    1: '迟到',
    2: '缺卡',
    3: '请假'
  }
  return texts[status] || '未知'
}

// 获取打卡方式文本
const getCheckTypeText = (type) => {
  const texts = {
    1: '系统打卡',
    2: '人工补签',
    3: '扫码打卡'
  }
  return texts[type] || '未知'
}

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  loadTodayStatus()
  loadRecords()
  loadRules()
  getLocation() // 页面加载时获取位置
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
.check-in-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.check-in-card {
  margin-bottom: 20px;
}

.check-in-info {
  text-align: center;
}

.time-display {
  padding: 20px 0;
}

.current-time {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
}

.current-date {
  font-size: 16px;
  color: #666;
  margin-top: 10px;
}

.status-info {
  margin: 20px 0;
}

.check-time {
  margin-top: 10px;
  color: #666;
}

.check-in-btn {
  width: 100%;
  height: 60px;
  font-size: 18px;
  margin-top: 20px;
}

.rule-card {
  margin-top: 20px;
}

.rule-content p {
  margin: 10px 0;
  font-size: 14px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>