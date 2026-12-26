<template>
  <el-drawer
    :model-value="visible"
    size="560px"
    destroy-on-close
    @update:model-value="(val) => emit('update:visible', val)"
  >
    <template #header>
      <div class="drawer-header-wrap">
        <div class="drawer-title-group">
          <span class="mono" style="font-size: 16px; font-weight: 700">
            {{ detail?.ticketNum || rowPreview?.ticketNum || `工单 #${ticketId || ''}` }}
          </span>
          <el-tag
            v-if="displayTicket?.status"
            :type="getStatusTagType(displayTicket.status)"
            :effect="getStatusTagEffect(displayTicket.status)"
            size="small"
          >
            {{ getStatusLabel(displayTicket.status) }}
          </el-tag>
          <span v-if="displayTicket?.version !== undefined" class="version-pill">
            v{{ displayTicket.version }}
          </span>
        </div>

        <el-button
          size="small"
          icon="Refresh"
          :loading="loading"
          @click="loadDetailAndHistory"
        >
          刷新详情
        </el-button>
      </div>
    </template>

    <div v-loading="loading" style="min-height: 260px">
      <template v-if="displayTicket">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="工单标题" :span="2">
            <strong>{{ displayTicket.title }}</strong>
          </el-descriptions-item>
          <el-descriptions-item label="工单 ID">
            <span class="mono">{{ displayTicket.id }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="分类">
            <el-tag size="small" effect="plain">{{ displayTicket.category || '-' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建人">
            {{ creatorDisplay }}
          </el-descriptions-item>
          <el-descriptions-item label="当前处理人">
            {{ assigneeDisplay }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">
            <span class="mono">{{ formatTime(displayTicket.createTime) }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="drawer-section">
          <h4 class="drawer-section-title">
            <span>故障内容详情</span>
            <span style="font-size: 11px; font-weight: 400; color: #94a3b8">
              每次打开/刷新均走 Redis Cache-Aside
            </span>
          </h4>
          <div class="ticket-content-box">{{ displayTicket.content || '暂无内容描述' }}</div>
        </div>

        <div class="drawer-section">
          <h4 class="drawer-section-title">
            <span>指派 / 状态流转</span>
            <span style="font-size: 11px; font-weight: 400; color: #94a3b8">
              后端枚举状态机 + 乐观锁校验
            </span>
          </h4>

          <div class="action-box">
            <template v-if="displayTicket.status === 'OPEN'">
              <div style="font-size: 13px; color: #475569; margin-bottom: 10px">
                当前工单待分配，请输入处理人 ID 完成指派 / 抢单（状态将流转为
                <strong>已指派</strong> 并写入审计流水）：
              </div>
              <div class="assign-row">
                <el-input-number
                  v-model="assigneeInput"
                  :min="1"
                  :step="1"
                  controls-position="right"
                  style="width: 140px"
                />
                <el-button
                  type="primary"
                  icon="UserFilled"
                  :loading="actionLoading"
                  @click="handleAssign"
                >
                  立即指派 / 抢单
                </el-button>
              </div>
              <div class="form-hint">
                可填入 <code>users</code> 表存在的运维人员 ID（如 2），提交后主动删除 Redis
                缓存保持一致性。
              </div>
            </template>

            <template v-else-if="displayTicket.status === 'CLOSED'">
              <el-alert
                type="info"
                :closable="false"
                show-icon
                title="该工单已归档关闭，终态不可再修改（状态机已锁死）。"
              />
            </template>

            <template v-else>
              <div style="font-size: 13px; color: #475569; margin-bottom: 10px">
                当前状态：<strong>{{ getStatusLabel(displayTicket.status) }}</strong>（支持以下合法正向推进与业务回退）：
              </div>
              <div class="transition-buttons">
                <el-button
                  v-for="item in availableTransitions"
                  :key="item.target"
                  :type="item.type"
                  :plain="item.plain"
                  :loading="actionLoading"
                  @click="handleTransition(item.target, item.label)"
                >
                  {{ item.label }}（→ {{ getStatusLabel(item.target) }}）
                </el-button>
              </div>
            </template>
          </div>
        </div>

        <div class="drawer-section">
          <h4 class="drawer-section-title">
            <span>流转历史（ticket_history）</span>
            <span style="font-size: 12px; font-weight: 400; color: #64748b">
              共 {{ historyList.length }} 条记录
            </span>
          </h4>

          <el-timeline v-if="historyList.length > 0">
            <el-timeline-item
              v-for="record in historyList"
              :key="record.id"
              :timestamp="formatTime(record.createdTime)"
              placement="top"
              type="primary"
            >
              <div class="history-card">
                <div class="history-status-line">
                  <el-tag
                    v-if="record.oldStatus"
                    :type="getStatusTagType(record.oldStatus)"
                    size="small"
                    effect="plain"
                  >
                    {{ getStatusLabel(record.oldStatus) }}
                  </el-tag>
                  <span v-else style="color: #94a3b8; font-weight: 400">初始</span>
                  <el-icon><Right /></el-icon>
                  <el-tag
                    :type="getStatusTagType(record.newStatus)"
                    :effect="getStatusTagEffect(record.newStatus)"
                    size="small"
                  >
                    {{ getStatusLabel(record.newStatus) }}
                  </el-tag>
                </div>
                <div class="history-meta">
                  操作人 ID：<span class="mono">{{ record.operatorId ?? '-' }}</span>
                  <span v-if="record.remark"> · {{ record.remark }}</span>
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>

          <el-empty v-else :image-size="64" description="暂无流转历史记录" />
        </div>
      </template>

      <el-empty v-else-if="!loading" description="未找到工单详情" />
    </div>
  </el-drawer>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  assignTicket,
  getTicketById,
  getTicketHistory,
  updateTicketStatus
} from '../api/ticket'
import {
  STATUS_TRANSITIONS,
  formatTime,
  getStatusLabel,
  getStatusTagEffect,
  getStatusTagType
} from '../constants/ticket'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  ticketId: {
    type: Number,
    default: null
  },
  rowPreview: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'updated'])

const loading = ref(false)
const actionLoading = ref(false)
const detail = ref(null)
const historyList = ref([])
const assigneeInput = ref(2)

const displayTicket = computed(() => detail.value || props.rowPreview)

const creatorDisplay = computed(() => {
  const t = displayTicket.value
  if (!t) return '-'
  const name = t.creatorName || props.rowPreview?.creatorName
  if (name) return `${name} (#${t.creatorId})`
  return t.creatorId ? `用户 #${t.creatorId}` : '-'
})

const assigneeDisplay = computed(() => {
  const t = displayTicket.value
  if (!t) return '-'
  if (!t.assigneeId) return '暂未指派'
  const sameAsRow =
    props.rowPreview &&
    Number(props.rowPreview.assigneeId) === Number(t.assigneeId) &&
    props.rowPreview.assigneeName
  const name = t.assigneeName || (sameAsRow ? props.rowPreview.assigneeName : '')
  return name ? `${name} (#${t.assigneeId})` : `运维 #${t.assigneeId}`
})

const availableTransitions = computed(() => {
  const status = displayTicket.value?.status
  if (!status || status === 'OPEN') return []
  return STATUS_TRANSITIONS[status] || []
})

async function loadDetailAndHistory() {
  if (!props.ticketId) return
  loading.value = true
  try {
    const [ticketData, historyData] = await Promise.all([
      getTicketById(props.ticketId),
      getTicketHistory(props.ticketId)
    ])
    detail.value = ticketData
    historyList.value = Array.isArray(historyData) ? historyData : []
  } catch {
    // 错误提示已由 Axios 响应拦截器统一弹出
  } finally {
    loading.value = false
  }
}

async function handleAssign() {
  if (!props.ticketId || !assigneeInput.value) {
    ElMessage.warning('请输入有效的处理人 ID')
    return
  }
  actionLoading.value = true
  try {
    await assignTicket(props.ticketId, assigneeInput.value)
    ElMessage.success(`指派成功（处理人 ID=${assigneeInput.value}），已清理 Redis 缓存`)
    await loadDetailAndHistory()
    emit('updated')
  } finally {
    actionLoading.value = false
  }
}

async function handleTransition(targetStatus, label) {
  if (!props.ticketId) return
  actionLoading.value = true
  try {
    await updateTicketStatus(props.ticketId, targetStatus)
    ElMessage.success(`${label}成功，已写入流转历史并清理 Redis 缓存`)
    await loadDetailAndHistory()
    emit('updated')
  } finally {
    actionLoading.value = false
  }
}

watch(
  () => [props.visible, props.ticketId],
  ([visible, id]) => {
    if (visible && id) {
      detail.value = null
      historyList.value = []
      assigneeInput.value = props.rowPreview?.assigneeId || 2
      loadDetailAndHistory()
    }
  }
)
</script>
