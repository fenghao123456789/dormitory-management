<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon :size="28"><School /></el-icon>
        <span>宿舍管理系统</span>
      </div>
      <div class="role-badge student">学生</div>
      
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#67C23A"
      >
        <el-menu-item index="/student/home">
          <el-icon><HomeFilled /></el-icon>
          <span>我的首页</span>
        </el-menu-item>
        
        <el-menu-item index="/student/check-in">
          <el-icon><Clock /></el-icon>
          <span>归寝打卡</span>
        </el-menu-item>
        
        <el-menu-item index="/student/my-records">
          <el-icon><List /></el-icon>
          <span>我的打卡记录</span>
        </el-menu-item>
        
        <el-menu-item index="/student/leave-request">
          <el-icon><Document /></el-icon>
          <span>请假申请</span>
        </el-menu-item>
        
        <el-menu-item index="/student/my-leaves">
          <el-icon><Tickets /></el-icon>
          <span>我的请假记录</span>
        </el-menu-item>
        
        <el-menu-item index="/student/my-room">
          <el-icon><House /></el-icon>
          <span>我的宿舍</span>
        </el-menu-item>
        
        <el-menu-item index="/student/repairs">
          <el-icon><Tools /></el-icon>
          <span>报修申请</span>
        </el-menu-item>
        
        <el-menu-item index="/student/announcements">
          <el-icon><Bell /></el-icon>
          <span>公告通知</span>
        </el-menu-item>
        
        <el-menu-item index="/student/fees">
          <el-icon><Coin /></el-icon>
          <span>水电费用</span>
        </el-menu-item>

      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/student/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 通知铃铛 -->
          <el-popover
            placement="bottom"
            :width="320"
            trigger="click"
            @show="markAllRead"
          >
            <template #reference>
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
                <el-button :icon="Bell" circle />
              </el-badge>
            </template>
            <div class="notification-list">
              <div v-if="notifications.length === 0" class="notification-empty">暂无通知</div>
              <div
                v-for="n in notifications.slice(0, 10)"
                :key="n.id"
                class="notification-item"
              >
                <div class="notify-type">
                  <el-tag size="small" :type="notifyTagType(n.type)">{{ notifyLabel(n.type) }}</el-tag>
                </div>
                <div class="notify-content">{{ n.content }}</div>
                <div class="notify-time">{{ formatTime(n.createTime) }}</div>
              </div>
            </div>
          </el-popover>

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
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authAPI } from '@/api/auth'
import { dormSelectionAPI } from '@/api/dormSelection'
import {
  School,
  HomeFilled,
  Clock,
  List,
  Document,
  Tickets,
  House,
  Tools,
  Bell,
  Coin,
  UserFilled,
  ArrowDown,
  User,
  Lock,
  SwitchButton,
  Monitor
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '首页')
const username = computed(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return user.name || user.username || '同学'
})

const notifications = ref([])
const unreadCount = ref(0)

const notifyTagType = (type) => {
  const t = { auto_confirm: 'success', relocation_approved: 'warning', relocation_rejected: 'danger', relocation_executed: 'primary' }
  return t[type] || 'info'
}
const notifyLabel = (type) => {
  const l = { auto_confirm: '自动确认', relocation_approved: '申请通过', relocation_rejected: '申请驳回', relocation_executed: '调换完成' }
  return l[type] || type
}
const formatTime = (t) => {
  if (!t) return '-'
  return new Date(t).toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const loadNotifications = async () => {
  try {
    const res = await dormSelectionAPI.myNotifications()
    const list = res.data || []
    notifications.value = list
    unreadCount.value = list.length
  } catch (e) { /* ignore */ }
}

const markAllRead = () => {
  unreadCount.value = 0
}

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
    router.push('/student/profile')
  } else if (command === 'password') {
    passwordDialogVisible.value = true
  }
}

onMounted(() => {
  loadNotifications()
})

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

.role-badge.student {
  background-color: #67C23A;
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

.notification-list {
  max-height: 360px;
  overflow-y: auto;
}

.notification-empty {
  text-align: center;
  color: #c0c4cc;
  padding: 20px;
}

.notification-item {
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.notification-item:last-child {
  border-bottom: none;
}

.notify-content {
  font-size: 13px;
  color: #606266;
  margin: 4px 0;
}

.notify-time {
  font-size: 11px;
  color: #c0c4cc;
}
</style>