<template>
  <div class="student-room">
    <el-card v-if="roomInfo">
      <template #header>
        <span>我的宿舍</span>
      </template>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="楼栋">{{ roomInfo.buildingName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ roomInfo.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ roomInfo.floor }}层</el-descriptions-item>
        <el-descriptions-item label="床位号">{{ roomInfo.bedNumber }}</el-descriptions-item>
        <el-descriptions-item label="房间类型">{{ roomInfo.roomType }}</el-descriptions-item>
        <el-descriptions-item label="入住人数">{{ roomInfo.occupancy }}/{{ roomInfo.capacity }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
    
    <el-card style="margin-top: 20px" v-if="roommates.length > 0">
      <template #header>
        <span>室友信息</span>
      </template>
      
      <el-table :data="roommates" stripe>
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="studentId" label="学号" width="150" />
        <el-table-column prop="bedNumber" label="床位号" width="100" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="className" label="班级" />
      </el-table>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <template #header>
        <span>水电费用</span>
      </template>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="本月用电">{{ utilityInfo.electricityUsage }} 度</el-descriptions-item>
        <el-descriptions-item label="本月用水">{{ utilityInfo.waterUsage }} 吨</el-descriptions-item>
        <el-descriptions-item label="电费余额">
          <span :class="{ 'text-danger': utilityInfo.electricityBalance < 20 }">
            {{ utilityInfo.electricityBalance }} 元
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="水费余额">
          <span :class="{ 'text-danger': utilityInfo.waterBalance < 20 }">
            {{ utilityInfo.waterBalance }} 元
          </span>
        </el-descriptions-item>
      </el-descriptions>
      
      <div style="margin-top: 20px">
        <el-button type="primary" @click="goToFees">查看详情</el-button>
      </div>
    </el-card>
    
    <el-empty v-if="!roomInfo" description="暂未分配宿舍" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { studentAPI } from '@/api/student'

const router = useRouter()
const roomInfo = ref(null)
const roommates = ref([])
const utilityInfo = reactive({
  electricityUsage: 0,
  waterUsage: 0,
  electricityBalance: 0,
  waterBalance: 0
})

const goToFees = () => router.push('/student/fees')

const loadData = async () => {
  try {
    const [roomRes, roommatesRes, utilityRes] = await Promise.all([
      studentAPI.getMyRoom(),
      studentAPI.getRoommates(),
      studentAPI.getUtilityInfo()
    ])
    
    roomInfo.value = roomRes.data
    roommates.value = roommatesRes.data || []
    
    if (utilityRes.data) {
      Object.assign(utilityInfo, utilityRes.data)
    }
  } catch (error) {
    console.error('加载失败', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.student-room {
  padding: 0;
}

.text-danger {
  color: #f56c6c;
}
</style>