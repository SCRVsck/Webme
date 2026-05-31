<script setup lang="ts">
import { ref, onMounted, shallowRef, watch, nextTick } from 'vue'
import api from '../services/api'
import gsap from 'gsap'
import * as echarts from 'echarts'
import VChart from 'vue-echarts'

const activePage = ref('dashboard')
const stats = ref<any>({})
const friendGraph = ref<any>({ nodes: [], links: [] })
const groupGraph = ref<any>({ nodes: [], links: [] })
const messageStats = ref<any[]>([])
const userStats = ref<any[]>([])
const aiAnalysis = ref<any>({})
const loading = ref(true)

function getScoreClass(score: number): string {
  if (!score || score === 0) return 'score-low'
  if (score >= 80) return 'score-high'
  if (score >= 50) return 'score-mid'
  return 'score-low'
}

// ECharts instances
const friendChartRef = shallowRef<InstanceType<typeof VChart> | null>(null)
const groupChartRef = shallowRef<InstanceType<typeof VChart> | null>(null)
const messageChartRef = shallowRef<InstanceType<typeof VChart> | null>(null)
const userChartRef = shallowRef<InstanceType<typeof VChart> | null>(null)

const pages = [
  { id: 'dashboard', label: '数据概览', icon: '📊' },
  { id: 'friend-graph', label: '好友关系图', icon: '🔗' },
  { id: 'group-graph', label: '群聊关系图', icon: '👥' },
  { id: 'statistics', label: '数据统计', icon: '📈' },
  { id: 'ai-analysis', label: 'AI 分析', icon: '🤖' },
]

// Dashboard stats keys for display
const statLabels: Record<string, string> = {
  totalUsers: '总用户数',
  totalGroups: '总群组数',
  totalMessages: '总消息数',
  totalFriendships: '好友关系数',
  onlineUsers: '在线用户',
  activeGroups: '活跃群组',
  todayMessages: '今日消息',
  todayNewUsers: '今日新增',
}

// Friend graph ECharts option
const friendGraphOption = shallowRef<any>({})
const groupGraphOption = shallowRef<any>({})
const messageChartOption = shallowRef<any>({})
const userChartOption = shallowRef<any>({})

function buildFriendGraphOption() {
  const nodes = friendGraph.value.nodes || []
  const links = friendGraph.value.links || []
  if (nodes.length === 0) return

  friendGraphOption.value = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(15, 15, 25, 0.9)',
      borderColor: 'rgba(0, 240, 255, 0.3)',
      textStyle: { color: '#e0e0e0', fontSize: 12 },
    },
    series: [
      {
        type: 'graph',
        layout: 'force',
        roam: true,
        draggable: true,
        force: {
          repulsion: 200,
          gravity: 0.1,
          edgeLength: [80, 200],
          friction: 0.6,
        },
        label: {
          show: true,
          position: 'right',
          fontSize: 10,
          color: '#b0b0b0',
        },
        lineStyle: {
          color: 'rgba(0, 240, 255, 0.15)',
          curveness: 0.1,
          width: 1,
        },
        emphasis: {
          focus: 'adjacency',
          lineStyle: { width: 3, color: 'rgba(0, 240, 255, 0.6)' },
          itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 240, 255, 0.5)' },
        },
        data: nodes.map((n: any, i: number) => ({
          id: String(n.id || i),
          name: n.name || n.username || `User${n.id}`,
          symbolSize: Math.max(8, Math.min(30, (n.friendCount || 1) * 3 + 6)),
          itemStyle: {
            color: `hsl(${180 + (i * 137.5) % 80}, 80%, 55%)`,
            borderColor: 'rgba(0, 240, 255, 0.4)',
            borderWidth: 1,
          },
        })),
        links: links.map((l: any) => ({
          source: String(l.source),
          target: String(l.target),
        })),
      },
    ],
  }
}

function buildGroupGraphOption() {
  const nodes = groupGraph.value.nodes || []
  const links = groupGraph.value.links || []
  if (nodes.length === 0) return

  const categoryMap: Record<string, number> = { user: 0, group: 1 }
  const categories = [
    { name: '用户', itemStyle: { color: '#00f0ff' } },
    { name: '群组', itemStyle: { color: '#ff6600' } },
  ]

  groupGraphOption.value = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(15, 15, 25, 0.9)',
      borderColor: 'rgba(0, 240, 255, 0.3)',
      textStyle: { color: '#e0e0e0', fontSize: 12 },
    },
    legend: {
      data: ['用户', '群组'],
      textStyle: { color: '#b0b0b0', fontSize: 12 },
      top: 10,
    },
    series: [
      {
        type: 'graph',
        layout: 'force',
        roam: true,
        draggable: true,
        force: {
          repulsion: 250,
          gravity: 0.08,
          edgeLength: [100, 250],
          friction: 0.6,
        },
        categories,
        label: {
          show: true,
          position: 'right',
          fontSize: 10,
          color: '#b0b0b0',
        },
        lineStyle: {
          color: 'rgba(255, 102, 0, 0.2)',
          curveness: 0.1,
          width: 1,
        },
        emphasis: {
          focus: 'adjacency',
          lineStyle: { width: 3, color: 'rgba(255, 102, 0, 0.6)' },
        },
        data: nodes.map((n: any, i: number) => ({
          id: String(n.id || i),
          name: n.name || n.username || `${n.type || 'node'}${n.id}`,
          category: categoryMap[n.type] ?? 0,
          symbolSize: n.type === 'group' ? 20 : 10,
          itemStyle: {
            borderColor: n.type === 'group' ? 'rgba(255, 102, 0, 0.6)' : 'rgba(0, 240, 255, 0.4)',
            borderWidth: 1,
          },
        })),
        links: links.map((l: any) => ({
          source: String(l.source),
          target: String(l.target),
        })),
      },
    ],
  }
}

function buildMessageChartOption() {
  if (!messageStats.value.length) return

  messageChartOption.value = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(15, 15, 25, 0.9)',
      borderColor: 'rgba(0, 240, 255, 0.3)',
      textStyle: { color: '#e0e0e0', fontSize: 12 },
    },
    grid: { left: 50, right: 20, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: messageStats.value.map((s: any) => s.date?.slice(5) || ''),
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888', fontSize: 10, rotate: 45 },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } },
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888', fontSize: 10 },
    },
    series: [
      {
        type: 'bar',
        data: messageStats.value.map((s: any) => s.count || 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 240, 255, 0.8)' },
            { offset: 1, color: 'rgba(0, 240, 255, 0.1)' },
          ]),
          borderRadius: [3, 3, 0, 0],
        },
        barMaxWidth: 20,
      },
    ],
  }
}

function buildUserChartOption() {
  if (!userStats.value.length) return

  // Calculate cumulative user growth
  let cumulative = 0
  const cumulativeData = userStats.value.map((s: any) => {
    cumulative += s.count || 0
    return cumulative
  })

  userChartOption.value = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(15, 15, 25, 0.9)',
      borderColor: 'rgba(255, 102, 0, 0.3)',
      textStyle: { color: '#e0e0e0', fontSize: 12 },
    },
    grid: { left: 50, right: 20, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: userStats.value.map((s: any) => s.date?.slice(5) || ''),
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888', fontSize: 10, rotate: 45 },
    },
    yAxis: [
      {
        type: 'value',
        name: '新增',
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } },
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: '#888', fontSize: 10 },
      },
      {
        type: 'value',
        name: '累计',
        splitLine: { show: false },
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: '#888', fontSize: 10 },
      },
    ],
    series: [
      {
        name: '新增用户',
        type: 'bar',
        data: userStats.value.map((s: any) => s.count || 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 102, 0, 0.8)' },
            { offset: 1, color: 'rgba(255, 102, 0, 0.1)' },
          ]),
          borderRadius: [3, 3, 0, 0],
        },
        barMaxWidth: 20,
      },
      {
        name: '累计用户',
        type: 'line',
        yAxisIndex: 1,
        data: cumulativeData,
        smooth: true,
        symbol: 'none',
        lineStyle: { color: 'rgba(0, 240, 255, 0.6)', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 240, 255, 0.15)' },
            { offset: 1, color: 'rgba(0, 240, 255, 0.02)' },
          ]),
        },
      },
    ],
  }
}

onMounted(async () => {
  try {
    const [statsRes, fgRes, ggRes, msRes, usRes, aiRes] = await Promise.all([
      api.get('/api/admin/dashboard/stats'),
      api.get('/api/admin/dashboard/friend-graph'),
      api.get('/api/admin/dashboard/group-graph'),
      api.get('/api/admin/dashboard/message-stats?days=30'),
      api.get('/api/admin/dashboard/user-stats?days=30'),
      api.get('/api/admin/dashboard/ai-analysis'),
    ])
    stats.value = statsRes.data || {}
    friendGraph.value = fgRes.data || { nodes: [], links: [] }
    groupGraph.value = ggRes.data || { nodes: [], links: [] }
    messageStats.value = msRes.data || []
    userStats.value = usRes.data || []
    aiAnalysis.value = aiRes.data || {}

    // Build chart options after data loads
    buildFriendGraphOption()
    buildGroupGraphOption()
    buildMessageChartOption()
    buildUserChartOption()
  } catch (e) {
    console.error('Failed to load admin data:', e)
  } finally {
    loading.value = false
  }

  // GSAP entrance animations
  gsap.from('.admin-nav', { opacity: 0, x: -20, duration: 0.4, ease: 'power2.out' })
  gsap.from('.admin-page', { opacity: 0, y: 20, duration: 0.5, ease: 'power2.out', delay: 0.15 })
  gsap.from('.stat-card', { opacity: 0, scale: 0.9, duration: 0.4, stagger: 0.06, ease: 'back.out(1.4)', delay: 0.3 })
})

// Re-animate cards when switching pages
watch(activePage, () => {
  nextTick(() => {
    gsap.from('.admin-page', { opacity: 0, y: 15, duration: 0.35, ease: 'power2.out' })
    gsap.from('.stat-card, .chart-card, .glass-panel', {
      opacity: 0, scale: 0.95, duration: 0.3, stagger: 0.05, ease: 'back.out(1.2)',
    })
  })
})
</script>

<template>
  <div class="admin-view">
    <!-- Sidebar Navigation -->
    <nav class="admin-nav glass-panel">
      <h2 class="nav-title">管理面板</h2>
      <button
        v-for="page in pages"
        :key="page.id"
        class="nav-btn"
        :class="{ active: activePage === page.id }"
        @click="activePage = page.id"
      >
        <span class="nav-icon">{{ page.icon }}</span>
        <span class="nav-label">{{ page.label }}</span>
      </button>
    </nav>

    <!-- Main Content Area -->
    <main class="admin-content">
      <!-- Loading State -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <span>加载中...</span>
      </div>

      <!-- ===== Dashboard Page ===== -->
      <div v-else-if="activePage === 'dashboard'" class="admin-page">
        <h3>数据概览</h3>
        <p class="page-desc">平台核心指标一览</p>

        <div class="stats-grid">
          <div
            v-for="(value, key) in stats"
            :key="key"
            class="stat-card glass-panel"
          >
            <div class="stat-value">{{ typeof value === 'number' ? value.toLocaleString() : value }}</div>
            <div class="stat-label">{{ statLabels[key as string] || key }}</div>
          </div>
        </div>

        <!-- Quick summary charts row -->
        <div class="mini-charts-row" v-if="messageStats.length || userStats.length">
          <div class="mini-chart-card glass-panel" v-if="messageStats.length">
            <h4>近期消息趋势</h4>
            <VChart
              :option="messageChartOption"
              :autoresize="true"
              style="height: 200px; width: 100%;"
            />
          </div>
          <div class="mini-chart-card glass-panel" v-if="userStats.length">
            <h4>近期用户增长</h4>
            <VChart
              :option="userChartOption"
              :autoresize="true"
              style="height: 200px; width: 100%;"
            />
          </div>
        </div>
      </div>

      <!-- ===== Friend Graph Page ===== -->
      <div v-else-if="activePage === 'friend-graph'" class="admin-page">
        <h3>全站好友关系图</h3>
        <p class="page-desc">力导向图可视化展示所有用户之间的好友关系网络</p>

        <div class="graph-toolbar glass-panel">
          <span class="graph-stat">节点: <strong>{{ friendGraph.nodes?.length || 0 }}</strong> 用户</span>
          <span class="graph-stat">连线: <strong>{{ friendGraph.links?.length || 0 }}</strong> 好友关系</span>
        </div>

        <div class="graph-container glass-panel">
          <VChart
            v-if="friendGraph.nodes?.length"
            ref="friendChartRef"
            :option="friendGraphOption"
            :autoresize="true"
            style="width: 100%; height: 100%; min-height: 450px;"
          />
          <div v-else class="graph-empty">
            <span>暂无好友关系数据</span>
          </div>
        </div>
      </div>

      <!-- ===== Group Graph Page ===== -->
      <div v-else-if="activePage === 'group-graph'" class="admin-page">
        <h3>群聊关系图</h3>
        <p class="page-desc">力导向图可视化展示用户与群组之间的归属关系</p>

        <div class="graph-toolbar glass-panel">
          <span class="graph-stat">用户节点: <strong>{{ groupGraph.nodes?.filter((n: any) => n.type === 'user').length || 0 }}</strong></span>
          <span class="graph-stat">群组节点: <strong>{{ groupGraph.nodes?.filter((n: any) => n.type === 'group').length || 0 }}</strong></span>
          <span class="graph-stat">连线: <strong>{{ groupGraph.links?.length || 0 }}</strong></span>
        </div>

        <div class="graph-container glass-panel">
          <VChart
            v-if="groupGraph.nodes?.length"
            ref="groupChartRef"
            :option="groupGraphOption"
            :autoresize="true"
            style="width: 100%; height: 100%; min-height: 450px;"
          />
          <div v-else class="graph-empty">
            <span>暂无群聊关系数据</span>
          </div>
        </div>
      </div>

      <!-- ===== Data Statistics Page ===== -->
      <div v-else-if="activePage === 'statistics'" class="admin-page">
        <h3>数据统计</h3>
        <p class="page-desc">近 30 天消息和用户数据趋势</p>

        <div class="charts-grid">
          <div class="chart-card glass-panel">
            <h4>消息趋势 (近30天)</h4>
            <VChart
              v-if="messageStats.length"
              ref="messageChartRef"
              :option="messageChartOption"
              :autoresize="true"
              style="height: 300px; width: 100%;"
            />
            <div v-else class="chart-empty">暂无消息统计数据</div>
          </div>

          <div class="chart-card glass-panel">
            <h4>用户增长 (近30天)</h4>
            <VChart
              v-if="userStats.length"
              ref="userChartRef"
              :option="userChartOption"
              :autoresize="true"
              style="height: 300px; width: 100%;"
            />
            <div v-else class="chart-empty">暂无用户统计数据</div>
          </div>
        </div>

        <!-- Raw data table -->
        <div class="data-table-section glass-panel" v-if="messageStats.length || userStats.length">
          <h4>原始数据</h4>
          <div class="data-table-scroll">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>日期</th>
                  <th>消息数</th>
                  <th>新增用户</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(stat, i) in messageStats" :key="i">
                  <td>{{ stat.date }}</td>
                  <td>{{ stat.count ?? '-' }}</td>
                  <td>{{ userStats[i]?.count ?? '-' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- ===== AI Analysis Page ===== -->
      <div v-else-if="activePage === 'ai-analysis'" class="admin-page">
        <h3>AI 智能分析</h3>
        <p class="page-desc">基于平台数据的智能分析报告</p>

        <div class="ai-content">
          <!-- Health Score -->
          <div class="health-score glass-panel">
            <div class="score-ring" :class="getScoreClass(aiAnalysis.healthScore)">
              <span class="score-value">{{ aiAnalysis.healthScore || 0 }}</span>
              <span class="score-max">/ 100</span>
            </div>
            <span class="score-label">平台健康度</span>
          </div>

          <!-- Summary -->
          <div class="ai-summary glass-panel">
            <h4>平台概况</h4>
            <p>{{ aiAnalysis.summary || '暂无分析数据' }}</p>
          </div>

          <!-- Insights -->
          <div class="ai-insights glass-panel">
            <h4>数据洞察</h4>
            <ul v-if="aiAnalysis.insights?.length">
              <li v-for="(insight, i) in aiAnalysis.insights" :key="i">
                <span class="insight-marker">{{ i + 1 }}</span>
                <span>{{ insight }}</span>
              </li>
            </ul>
            <p v-else class="empty-text">暂无洞察数据</p>
          </div>

          <!-- Recommendations -->
          <div class="ai-recommendations glass-panel" v-if="aiAnalysis.recommendations?.length">
            <h4>优化建议</h4>
            <ul>
              <li v-for="(rec, i) in aiAnalysis.recommendations" :key="i">
                <span class="rec-icon">&#10148;</span>
                <span>{{ rec }}</span>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>


<style scoped>
.admin-view {
  display: flex;
  height: 100%;
  overflow: hidden;
}

/* ===== Sidebar Navigation ===== */
.admin-nav {
  width: 200px;
  padding: 20px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  border-right: 1px solid var(--border-color);
  background: var(--bg-secondary);
  flex-shrink: 0;
  overflow-y: auto;
}

.nav-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--accent-cyan);
  letter-spacing: 2px;
  margin-bottom: 20px;
  text-align: center;
  white-space: nowrap;
}

.nav-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  font-family: var(--font-family);
  transition: all 0.2s ease;
  text-align: left;
  white-space: nowrap;
}

.nav-btn:hover {
  background: var(--surface-hover);
  color: var(--text-primary);
}

.nav-btn.active {
  background: var(--surface-active, rgba(0, 240, 255, 0.1));
  color: var(--accent-cyan);
  font-weight: 600;
}

.nav-icon {
  font-size: 18px;
  flex-shrink: 0;
}

/* ===== Main Content ===== */
.admin-content {
  flex: 1;
  overflow-y: auto;
  padding: 28px 32px;
  min-width: 0;
}

.admin-page h3 {
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.page-desc {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0 0 24px 0;
}

/* ===== Loading ===== */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  gap: 16px;
  color: var(--text-muted);
  font-size: 14px;
}

.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid rgba(0, 240, 255, 0.15);
  border-top-color: var(--accent-cyan);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ===== Dashboard Stats Grid ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 28px;
}

.stat-card {
  padding: 22px 18px;
  text-align: center;
  border-radius: 10px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 240, 255, 0.08);
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: var(--accent-cyan);
  font-family: 'Orbitron', monospace;
  font-variant-numeric: tabular-nums;
}

.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 6px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* ===== Mini Charts (Dashboard) ===== */
.mini-charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-top: 8px;
}

.mini-chart-card {
  padding: 20px;
  border-radius: 10px;
}

.mini-chart-card h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

/* ===== Graph Pages ===== */
.graph-toolbar {
  display: flex;
  gap: 24px;
  padding: 12px 18px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.graph-stat {
  font-size: 13px;
  color: var(--text-secondary);
}

.graph-stat strong {
  color: var(--accent-cyan);
  font-weight: 600;
}

.graph-container {
  padding: 16px;
  border-radius: 10px;
  min-height: 480px;
  position: relative;
  overflow: hidden;
}

.graph-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: var(--text-muted);
  font-size: 14px;
}

/* ===== Statistics Charts ===== */
.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  padding: 20px;
  border-radius: 10px;
}

.chart-card h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

.chart-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 260px;
  color: var(--text-muted);
  font-size: 13px;
}

/* ===== Data Table ===== */
.data-table-section {
  padding: 20px;
  border-radius: 10px;
}

.data-table-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

.data-table-scroll {
  max-height: 300px;
  overflow-y: auto;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
}

.admin-table th {
  text-align: left;
  padding: 10px 14px;
  font-size: 11px;
  font-weight: 600;
  color: var(--text-muted);
  letter-spacing: 1px;
  text-transform: uppercase;
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  background: var(--bg-secondary);
  z-index: 1;
}

.admin-table td {
  padding: 8px 14px;
  font-size: 13px;
  color: var(--text-primary);
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
}

.admin-table tbody tr:hover {
  background: var(--surface-hover);
}

/* ===== AI Analysis ===== */
.ai-content {
  display: grid;
  grid-template-columns: 220px 1fr 1fr;
  grid-template-rows: auto auto;
  gap: 20px;
}

.health-score {
  grid-row: 1 / 3;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  padding: 32px 24px;
}

.score-ring {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 4px solid var(--accent-cyan);
  position: relative;
}

.score-ring.score-high { border-color: #00e676; }
.score-ring.score-mid { border-color: #ffab00; }
.score-ring.score-low { border-color: #ff5252; }

.score-value {
  font-size: 42px;
  font-weight: 700;
  color: var(--accent-cyan);
  font-family: 'Orbitron', monospace;
  line-height: 1;
}

.score-ring.score-high .score-value { color: #00e676; }
.score-ring.score-mid .score-value { color: #ffab00; }
.score-ring.score-low .score-value { color: #ff5252; }

.score-max {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.score-label {
  font-size: 13px;
  color: var(--text-secondary);
  margin-top: 16px;
  letter-spacing: 1px;
}

.ai-summary,
.ai-insights,
.ai-recommendations {
  padding: 20px;
  border-radius: 10px;
}

.ai-summary h4,
.ai-insights h4,
.ai-recommendations h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

.ai-summary p {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.7;
  margin: 0;
}

.ai-insights ul,
.ai-recommendations ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.ai-insights li,
.ai-recommendations li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
}

.ai-insights li:last-child,
.ai-recommendations li:last-child {
  border-bottom: none;
}

.insight-marker {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: rgba(0, 240, 255, 0.12);
  color: var(--accent-cyan);
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}

.rec-icon {
  color: var(--accent-orange, #ff6600);
  flex-shrink: 0;
  font-size: 14px;
}

.ai-recommendations {
  grid-column: 2 / 4;
}

.empty-text {
  color: var(--text-muted);
  font-size: 13px;
  margin: 0;
}

/* ===== Responsive ===== */
@media (max-width: 1024px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }

  .ai-content {
    grid-template-columns: 1fr;
  }

  .health-score {
    grid-row: auto;
  }

  .ai-recommendations {
    grid-column: auto;
  }

  .mini-charts-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .admin-nav {
    width: 56px;
    padding: 12px 4px;
  }

  .nav-title,
  .nav-label {
    display: none;
  }

  .admin-content {
    padding: 16px;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
