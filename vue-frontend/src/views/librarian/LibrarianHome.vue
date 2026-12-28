<template>
  <div class="librarian-home">
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>{{ greeting }}，{{ realName }}</h2>
        <p>{{ $t('librarian.homeTitle') }}</p>
      </div>
      <div class="current-time">{{ currentTime }}</div>
    </div>

    <div class="stats-row">
      <div class="stat-card" @click="$router.push('/librarian/borrow')">
        <div class="stat-icon" style="background: #6B8F71">
          <el-icon :size="28"><Reading /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayBorrowings || 0 }}</div>
          <div class="stat-label">{{ $t('librarian.todayLent') }}</div>
        </div>
      </div>
      <div class="stat-card" @click="$router.push('/librarian/records')">
        <div class="stat-icon" style="background: #2C3E50">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalBorrowings || 0 }}</div>
          <div class="stat-label">{{ $t('librarian.onLoan') }}</div>
        </div>
      </div>
      <div class="stat-card" @click="$router.push('/librarian/reservations')">
        <div class="stat-icon" style="background: #C0785C">
          <el-icon :size="28"><Calendar /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayReservations || 0 }}</div>
          <div class="stat-label">{{ $t('librarian.todayReservations') }}</div>
        </div>
      </div>
      <div class="stat-card" @click="$router.push('/librarian/fines')">
        <div class="stat-icon" style="background: #A85454">
          <el-icon :size="28"><Money /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.overdueBooks || 0 }}</div>
          <div class="stat-label">{{ $t('librarian.overdueNotReturned') }}</div>
        </div>
      </div>
    </div>

    <section class="work-queue">
      <div class="section-header">
        <h3>待处理工作队列</h3>
        <el-button text type="primary" @click="loadQueue">刷新</el-button>
      </div>
      <div v-if="queueLoading" class="queue-skeleton" role="status" aria-live="polite">正在加载待处理任务...</div>
      <el-alert v-else-if="queueError" :title="queueError" type="error" show-icon />
      <div v-else-if="queueItems.length" class="queue-list">
        <button
          v-for="item in queueItems"
          :key="item.key"
          class="queue-item"
          type="button"
          :aria-label="`${item.kind}：${item.title}`"
          @click="$router.push(item.route)"
        >
          <el-tag :type="item.tone" size="small">{{ item.kind }}</el-tag>
          <span class="queue-title">{{ item.title }}</span>
          <span class="queue-meta">{{ item.meta }}</span>
          <el-icon><ArrowRight /></el-icon>
        </button>
      </div>
      <el-empty v-else description="当前没有待处理任务" :image-size="72" />
    </section>

    <div class="quick-actions">
      <h3>{{ $t('librarian.quickActions') }}</h3>
      <div class="action-grid">
        <div class="action-item primary" @click="$router.push('/librarian/borrow')">
          <el-icon :size="28" color="#C0785C"><Reading /></el-icon>
          <span>{{ $t('librarian.borrowReturnTitle') }}</span>
        </div>
        <div class="action-item" @click="$router.push('/librarian/records')">
          <el-icon :size="24" color="#3D5A80"><Document /></el-icon>
          <span>{{ $t('common.menu.borrowingRecords') }}</span>
        </div>
        <div class="action-item" @click="$router.push('/librarian/reservations')">
          <el-icon :size="24" color="#A85454"><Calendar /></el-icon>
          <span>{{ $t('common.menu.reservationApproval') }}</span>
        </div>
        <div class="action-item" @click="$router.push('/librarian/fines')">
          <el-icon :size="24" color="#D4A84B"><Money /></el-icon>
          <span>{{ $t('common.menu.fineManagement') }}</span>
        </div>
      </div>
    </div>

    <div class="tips-section">
      <h3>{{ $t('librarian.tips') }}</h3>
      <div class="tip-list">
        <div class="tip-item">
          <el-icon color="#6B8F71"><CircleCheck /></el-icon>
          <span>{{ $t('librarian.tipBorrow') }}</span>
        </div>
        <div class="tip-item">
          <el-icon color="#D4A84B"><Warning /></el-icon>
          <span>{{ $t('librarian.tipReturn') }}</span>
        </div>
        <div class="tip-item">
          <el-icon color="#C0785C"><InfoFilled /></el-icon>
          <span>{{ $t('librarian.tipRenew') }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getDashboardStatistics } from '@/api/statistics'
import { getReservationsByStatus } from '@/api/reservation'
import { getBorrowings } from '@/api/borrowing'

export default {
  name: 'LibrarianHome',
  data() {
    return {
      stats: {},
      currentTime: '',
      timer: null,
      queueItems: [],
      queueLoading: false,
      queueError: ''
    }
  },
  computed: {
    realName() {
      return this.$store.getters.realName || this.$t('auth.role.librarian')
    },
    greeting() {
      const hour = new Date().getHours()
      if (hour < 6) return this.$t('common.greeting.earlyMorning')
      if (hour < 9) return this.$t('common.greeting.morning')
      if (hour < 12) return this.$t('common.greeting.forenoon')
      if (hour < 14) return this.$t('common.greeting.noon')
      if (hour < 17) return this.$t('common.greeting.afternoon')
      if (hour < 19) return this.$t('common.greeting.evening')
      return this.$t('common.greeting.night')
    }
  },
  mounted() {
    this.loadStats()
    this.loadQueue()
    this.updateTime()
    this.timer = setInterval(this.updateTime, 1000)
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    async loadStats() {
      try {
        this.stats = await getDashboardStatistics()
      } catch (error) {
        console.error('加载统计失败:', error)
      }
    },
    async loadQueue() {
      this.queueLoading = true
      this.queueError = ''
      try {
        const [reservations, borrowings] = await Promise.all([
          getReservationsByStatus(0),
          getBorrowings()
        ])
        const now = new Date()
        const overdue = (Array.isArray(borrowings) ? borrowings : [])
          .filter(item => item.status === 1 && item.dueDate && new Date(item.dueDate) < now)
          .slice(0, 5)
        const pending = (Array.isArray(reservations) ? reservations : []).slice(0, 5)
        this.queueItems = [
          ...pending.map(item => ({
            key: `reservation-${item.id}`,
            kind: '预约审批',
            title: item.bookTitle || item.seatNumber || `预约 #${item.id}`,
            meta: item.readerName || '待审批',
            route: '/librarian/reservations',
            tone: 'warning'
          })),
          ...overdue.map(item => ({
            key: `overdue-${item.id}`,
            kind: '逾期跟进',
            title: item.bookTitle || `借阅 #${item.id}`,
            meta: `应还 ${this.formatDate(item.dueDate)}`,
            route: '/librarian/fines',
            tone: 'danger'
          }))
        ]
      } catch (error) {
        this.queueError = error.message || '工作队列加载失败'
      } finally {
        this.queueLoading = false
      }
    },
    formatDate(value) {
      return value ? new Date(value).toLocaleDateString(this.$i18n.locale === 'en-US' ? 'en-US' : 'zh-CN') : '-'
    },
    updateTime() {
      const now = new Date()
      this.currentTime = now.toLocaleString(this.$i18n.locale === 'en-US' ? 'en-US' : 'zh-CN', { month: '2-digit', day: '2-digit', weekday: 'short', hour: '2-digit', minute: '2-digit' })
    }
  }
}
</script>

<style scoped>
.librarian-home { padding: 24px;   }

.welcome-banner {
  background: #6B8F71;
  border-radius: 12px; padding: 24px 32px;  color: white;
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 24px;
}

.welcome-text h2 { margin: 0 0 8px 0; font-size: 22px; }
.welcome-text p { margin: 0; opacity: 0.85; font-size: 14px; }
.current-time { font-size: 13px; opacity: 0.8; }

.stats-row {
  display: grid; grid-template-columns: repeat(4, 1fr);
  gap: 16px; margin-bottom: 24px;  
}

.work-queue {
  background: white; border-radius: 10px; padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(44,62,80,0.04); margin-bottom: 16px;
}

.section-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;
}

.section-header h3 { margin: 0; font-size: 16px; color: var(--el-text-color-primary); }
.queue-list { display: grid; gap: 8px; }
.queue-item {
  display: grid; grid-template-columns: 84px minmax(0, 1fr) minmax(120px, auto) 20px;
  align-items: center; gap: 12px; width: 100%; padding: 12px;
  border: 1px solid var(--el-border-color-lighter); border-radius: 8px;
  background: var(--el-fill-color-extra-light); text-align: left; cursor: pointer;
}
.queue-item:hover { border-color: var(--el-color-primary); }
.queue-title { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 600; }
.queue-meta { color: var(--el-text-color-secondary); font-size: 12px; text-align: right; }
.queue-skeleton { padding: 18px 0; color: var(--el-text-color-secondary); }

.stat-card {
  background: white; border-radius: 10px; padding: 24px; 
  display: flex; align-items: center; gap: 16px;
  box-shadow: 0 2px 12px rgba(44,62,80,0.04); cursor: pointer;
  transition: transform 0.28s var(--ease-out), box-shadow 0.28s var(--ease-out);
}

.stat-card:hover { transform: translateY(-3px); box-shadow: 0 6px 20px rgba(44,62,80,0.10); }

.stat-icon {
  width: 56px; height: 56px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  color: white; flex-shrink: 0;
}

.stat-value { font-size: 28px; font-weight: 700; color: var(--el-text-color-primary); }
.stat-label { font-size: 13px; color: #7A8599; margin-top: 4px;   }

.quick-actions, .tips-section {
  background: white; border-radius: 10px; padding: 24px; 
  box-shadow: 0 2px 12px rgba(44,62,80,0.04); margin-bottom: 16px;  
}

.quick-actions h3, .tips-section h3 {
  margin: 0 0 16px 0; color: var(--el-text-color-primary); font-size: 16px;
}

.action-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px;
}

.action-item {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  padding: 16px;  border-radius: 8px; cursor: pointer;
  transition: background-color 0.28s var(--ease-out), border-color 0.28s var(--ease-out), color 0.28s var(--ease-out); font-size: 13px; color: var(--el-text-color-regular);
}

.action-item.primary {
  background: #F5F0E8;
  color: #C0785C; font-weight: 600;
}

.action-item:hover { background-color: var(--el-fill-color-lighter); color: #C0785C; }

.tip-list { display: flex; flex-direction: column; gap: 10px; }

.tip-item {
  display: flex; align-items: center; gap: 10px;
  font-size: 13px; color: var(--el-text-color-regular); padding: 8px 0;
  border-bottom: 1px solid var(--el-fill-color-lighter);
}

.tip-item:last-child { border-bottom: none; }
</style>
