<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="header-inner">
        <div class="brand-group">
          <div class="brand-icon">
            <el-icon><Tickets /></el-icon>
          </div>
          <div>
            <h1 class="brand-title">企业 IT 运维工单流转系统</h1>
            <p class="brand-subtitle">
              极简联调工作台 · 工单列表筛选 / 新建提交 / 详情指派与流转历史
            </p>
          </div>
          <div class="stack-badges">
            <span class="stack-badge">Spring Boot 3</span>
            <span class="stack-badge">MyBatis-Plus</span>
            <span class="stack-badge">Redis 7</span>
            <span class="stack-badge">Vue 3</span>
          </div>
        </div>

        <el-button type="primary" icon="Plus" size="default" @click="createVisible = true">
          新建工单
        </el-button>
      </div>
    </header>

    <main class="main-container">
      <!-- 状态快捷筛选统计卡 -->
      <section class="summary-row">
        <div
          class="stat-card"
          :class="{ active: query.status === '' }"
          @click="quickFilterStatus('')"
        >
          <div class="stat-label">
            <span>全部工单</span>
            <el-icon><DataBoard /></el-icon>
          </div>
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-hint">全局总数 · 点击查看全部</div>
        </div>

        <div
          v-for="item in STATUS_LIST"
          :key="item.value"
          class="stat-card"
          :class="{ active: query.status === item.value }"
          @click="quickFilterStatus(item.value)"
        >
          <div class="stat-label">
            <span>{{ item.label }}</span>
            <el-tag :type="item.type" :effect="item.effect" size="small">
              {{ item.value }}
            </el-tag>
          </div>
          <div class="stat-value" :style="{ color: item.color }">
            {{ stats.counts[item.value] || 0 }}
          </div>
          <div class="stat-hint">全局数量 · 点击筛选</div>
        </div>
      </section>

      <!-- 筛选栏 -->
      <section class="panel-card">
        <div class="filter-bar">
          <div class="filter-inputs">
            <el-input
              v-model="query.keyword"
              placeholder="搜索工单标题或工单编号（回车查询）"
              prefix-icon="Search"
              clearable
              style="width: 280px"
              @keyup.enter="handleSearch"
              @clear="handleSearch"
            />

            <el-select
              v-model="query.status"
              placeholder="全部状态"
              clearable
              style="width: 150px"
              @change="handleSearch"
            >
              <el-option
                v-for="item in STATUS_LIST"
                :key="item.value"
                :label="`${item.label} (${item.value})`"
                :value="item.value"
              />
            </el-select>

            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="RefreshLeft" @click="handleReset">重置</el-button>
          </div>

          <div class="filter-tip">
            当前后端：<span class="mono">http://localhost:8080/api/v1</span>
          </div>
        </div>
      </section>

      <!-- 工单列表表格 -->
      <section class="panel-card">
        <el-table
          v-loading="loading"
          :data="tableData"
          stripe
          style="width: 100%"
          empty-text="暂无符合条件的工单数据"
        >
          <el-table-column label="工单编号" min-width="165">
            <template #default="{ row }">
              <a class="ticket-link mono" @click="openDetail(row)">
                {{ row.ticketNum || `#${row.id}` }}
              </a>
            </template>
          </el-table-column>

          <el-table-column prop="title" label="标题" min-width="210" show-overflow-tooltip />

          <el-table-column label="分类" width="115">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ row.category || '-' }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="108" align="center">
            <template #default="{ row }">
              <el-tag
                :type="getStatusTagType(row.status)"
                :effect="getStatusTagEffect(row.status)"
                size="small"
              >
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="创建人" width="115" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.creatorName || (row.creatorId ? `#${row.creatorId}` : '-') }}
            </template>
          </el-table-column>

          <el-table-column label="处理人" width="115" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.assigneeName">{{ row.assigneeName }}</span>
              <span v-else-if="row.assigneeId">#{{ row.assigneeId }}</span>
              <span v-else style="color: #94a3b8">未指派</span>
            </template>
          </el-table-column>

          <el-table-column label="版本" width="76" align="center">
            <template #default="{ row }">
              <span class="version-pill">v{{ row.version ?? 0 }}</span>
            </template>
          </el-table-column>

          <el-table-column label="创建时间" width="172">
            <template #default="{ row }">
              <span class="mono" style="font-size: 12px; color: #475569">
                {{ formatTime(row.createTime) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="165" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="openDetail(row)">
                详情 / 流转
              </el-button>
              <el-popconfirm
                title="确定删除该工单吗？删除后会同步清理 Redis 缓存。"
                confirm-button-text="确认删除"
                cancel-button-text="取消"
                width="260"
                @confirm="handleDelete(row)"
              >
                <template #reference>
                  <el-button type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-bar">
          <el-pagination
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            :page-sizes="[5, 10, 20]"
            layout="total, sizes, prev, pager, next, jumper"
            background
            @size-change="handleSizeChange"
            @current-change="fetchTickets"
          />
        </div>
      </section>
    </main>

    <!-- 新建工单弹窗 -->
    <CreateTicketDialog v-model:visible="createVisible" @created="handleCreated" />

    <!-- 工单详情 + 指派抢单 + 状态流转 + 流转历史抽屉 -->
    <TicketDetailDrawer
      v-model:visible="detailVisible"
      :ticket-id="activeTicketId"
      :row-preview="activeRowPreview"
      @updated="handleUpdated"
    />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CreateTicketDialog from './components/CreateTicketDialog.vue'
import TicketDetailDrawer from './components/TicketDetailDrawer.vue'
import { deleteTicket, getTicketStats, listTickets } from './api/ticket'
import {
  STATUS_LIST,
  formatTime,
  getStatusLabel,
  getStatusTagEffect,
  getStatusTagType
} from './constants/ticket'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const stats = reactive({
  total: 0,
  counts: {}
})

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  status: '',
  keyword: ''
})

const createVisible = ref(false)
const detailVisible = ref(false)
const activeTicketId = ref(null)
const activeRowPreview = ref(null)

async function fetchStats() {
  try {
    const data = await getTicketStats()
    stats.total = Number(data?.total || 0)
    stats.counts = data?.counts || {}
  } catch {
    // 错误提示已由拦截器处理
  }
}

async function fetchTickets() {
  loading.value = true
  try {
    const page = await listTickets({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      status: query.status,
      keyword: query.keyword
    })
    tableData.value = Array.isArray(page?.records) ? page.records : []
    total.value = Number(page?.total || 0)
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchTickets()
}

function handleReset() {
  query.pageNum = 1
  query.status = ''
  query.keyword = ''
  fetchTickets()
}

function handleSizeChange() {
  query.pageNum = 1
  fetchTickets()
}

function quickFilterStatus(status) {
  query.status = status
  query.pageNum = 1
  fetchTickets()
}

function openDetail(row) {
  activeTicketId.value = row.id
  activeRowPreview.value = row
  detailVisible.value = true
}

function handleCreated() {
  query.pageNum = 1
  fetchTickets()
  fetchStats()
}

function handleUpdated() {
  fetchTickets()
  fetchStats()
}

async function handleDelete(row) {
  try {
    await deleteTicket(row.id)
    ElMessage.success(`工单 ${row.ticketNum || `#${row.id}`} 已删除`)
    if (tableData.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    fetchTickets()
    fetchStats()
  } catch {
    // 错误提示已由拦截器处理
  }
}

onMounted(async () => {
  await Promise.all([fetchTickets(), fetchStats()])
  const params = new URLSearchParams(window.location.search)
  const rawId = params.get('ticketId')
  const parsedId = rawId ? Number(rawId) : NaN
  if (Number.isInteger(parsedId) && parsedId > 0) {
    const matched = tableData.value.find((row) => Number(row.id) === parsedId)
    openDetail(matched || { id: parsedId })
  }
})
</script>
