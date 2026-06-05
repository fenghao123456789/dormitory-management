<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon :size="28"><School /></el-icon>
        <span>宿舍管理系统</span>
      </div>
      <div class="role-badge admin">管理员</div>
      
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        
        <el-sub-menu index="building">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>楼栋房间</span>
          </template>
          <el-menu-item index="/admin/buildings">
            <el-icon><OfficeBuilding /></el-icon>
            <span>楼栋管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/rooms">
            <el-icon><House /></el-icon>
            <span>房间管理</span>
          </el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/admin/students">
          <el-icon><User /></el-icon>
          <span>学生管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/visitors">
          <el-icon><Avatar /></el-icon>
          <span>访客登记</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/repairs">
          <el-icon><Tools /></el-icon>
          <span>报修管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/utility-fees">
          <el-icon><Coin /></el-icon>
          <span>水电费管理</span>
        </el-menu-item>
        
        <el-sub-menu index="check">
          <template #title>
            <el-icon><Clock /></el-icon>
            <span>归寝检查</span>
          </template>
          <el-menu-item index="/admin/check-rules">
            <el-icon><Setting /></el-icon>
            <span>打卡规则</span>
          </el-menu-item>
          <el-menu-item index="/admin/check-records">
            <el-icon><List /></el-icon>
            <span>打卡记录</span>
          </el-menu-item>
          <el-menu-item index="/admin/check-exceptions">
            <el-icon><Warning /></el-icon>
            <span>异常记录</span>
          </el-menu-item>
          <el-menu-item index="/admin/leave-approval">
            <el-icon><Stamp /></el-icon>
            <span>请假审批</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="dorm-selection">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>智能选宿</span>
          </template>
          <el-menu-item index="/admin/college-major">
            <el-icon><School /></el-icon>
            <span>学院专业管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/questionnaires">
            <el-icon><Document /></el-icon>
            <span>问卷管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/dorm-batches">
            <el-icon><Calendar /></el-icon>
            <span>批次管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/batch-rooms">
            <el-icon><Connection /></el-icon>
            <span>房源划拨</span>
          </el-menu-item>
          <el-menu-item index="/admin/allocation-result">
            <el-icon><Grid /></el-icon>
            <span>分配结果</span>
          </el-menu-item>
          <el-menu-item index="/admin/allocation-report">
            <el-icon><Tickets /></el-icon>
            <span>分配报表</span>
          </el-menu-item>
          <el-menu-item index="/admin/allocation-statistics">
            <el-icon><TrendCharts /></el-icon>
            <span>统计分析</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/admin/announcements">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :icon="UserFilled" />
              <span class="username">{{ username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人信息
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="80px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authAPI } from '@/api/auth'
import {
  School,
  DataLine,
  OfficeBuilding,
  House,
  User,
  Avatar,
  Tools,
  Coin,
  Bell,
  UserFilled,
  ArrowDown,
  Lock,
  SwitchButton,
  Clock,
  Document,
  Stamp,
  Setting,
  Warning,
  List,
  Monitor,
  Calendar,
  Connection,
  Grid,
  Tickets,
  TrendCharts
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '首页')
const username = computed(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return user.name || user.username || '管理员'
})

const passwordDialogVisible = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/admin/profile')
  } else if (command === 'password') {
    passwordDialogVisible.value = true
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await authAPI.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
        ElMessage.success('密码修改成功')
        passwordDialogVisible.value = false
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '密码修改失败')
      }
    }
  })
}
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100vh;
  width: 100%;
}

.sidebar {
  background-color: #304156;
  color: #fff;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5b;
}

.role-badge {
  margin: 10px 20px;
  padding: 5px 15px;
  border-radius: 15px;
  font-size: 12px;
  text-align: center;
}

.role-badge.admin {
  background-color: #409EFF;
  color: white;
}

.el-menu {
  border-right: none;
  flex: 1;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f0f2f5;
}

.header {
  background-color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333;
}

.username {
  font-size: 14px;
}

.main {
  padding: 20px;
  overflow-y: auto;
}
</style>