<script setup lang="ts">
import { computed, onMounted, ref, shallowRef } from 'vue'
import { ChevronLeft, ChevronRight, CircleAlert, Inbox, MapPinned, Plus, RefreshCw, RotateCcw, Search, Sprout } from 'lucide-vue-next'
import { errorText } from '../workspace'
import { listPage } from './api'
import { filters, labels, nouns, planStates, rowCode, rowName } from './fields'
import RecordEditor from './RecordEditor.vue'
import type { Kind, Mode, Plot, Query, Row } from './types'

const props = defineProps<{ kind: Kind; mode: Mode }>()
const emit = defineEmits<{ demo: [] }>()
const kind = props.kind
const mode = props.mode
const headers = {
  members: ['社员姓名', '社员编号', '年龄', '手机号', '家庭住址', '入社日期', '状态'],
  plots: ['地块名称', '地块编号', '位置', '面积（亩）', '土壤类型', '状态'],
  plans: ['作物名称', '计划编号', '所属地块', '面积（亩）', '种植周期', '状态'],
}
const rows = shallowRef<Row[]>([])
const plots = shallowRef<Plot[]>([])
const draft = ref<Query>({})
const applied = ref<Query>({})
const loading = ref(false)
const error = ref('')
const plotError = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))
const pageButtons = computed(() => {
  const first = Math.max(1, Math.min(pageNum.value - 2, pageCount.value - 4))
  return Array.from({ length: Math.min(5, pageCount.value) }, (_, i) => first + i)
})
type Action = 'detail' | 'edit' | 'create' | 'delete'
const editor = ref<{ action: Action; row: Row | null } | null>(null)
function open(action: Action, row: Row | null = null) {
  editor.value = { action, row }
}

// 序号保证慢请求不会覆盖后发的筛选结果。
let lastQuery = 0
async function loadPage(page = 1): Promise<void> {
  const serial = ++lastQuery
  loading.value = true
  error.value = ''
  try {
    const result = await listPage(kind, mode, { ...applied.value, pageNum: page, pageSize: pageSize.value })
    if (serial !== lastQuery) return
    const lastPage = Math.max(1, Math.ceil(result.total / pageSize.value))
    if (page > lastPage) return loadPage(lastPage)
    pageNum.value = page
    total.value = result.total
    rows.value = result.records
  } catch (e) {
    if (serial !== lastQuery) return
    error.value = errorText(e, '列表读取失败')
    rows.value = []
    total.value = 0
  } finally {
    if (serial === lastQuery) loading.value = false
  }
}

function search() {
  applied.value = {}
  for (const [key, value] of Object.entries(draft.value)) {
    const text = String(value ?? '').trim()
    if (text) applied.value[key] = key === 'age' ? Number(text) : text
  }
  void loadPage()
}
function reset() {
  draft.value = {}
  search()
}
function saved(created: boolean) {
  if (created) reset()
  else void loadPage(pageNum.value)
}

// 计划只使用同来源的地块。列表和选项分别加载，地块接口未完成也能调试计划查询。
let lastPlotQuery = 0
async function loadPlots() {
  if (kind !== 'plans') return
  const serial = ++lastPlotQuery
  plotError.value = ''
  try {
    const all: Plot[] = []
    for (let page = 1; ; page++) {
      const result = await listPage('plots', mode, { pageNum: page, pageSize: 100 })
      if (serial !== lastPlotQuery) return
      if (!result.records.length) break
      if (page > 1 && all[0].id === result.records[0].id) throw new Error('请检查地块接口的分页配置')
      all.push(...result.records)
      if (all.length >= result.total) break
    }
    plots.value = all.filter(p => p.status === 1)
  } catch (e) {
    plots.value = []
    plotError.value = errorText(e, '地块读取失败')
  }
}
function refresh() {
  void loadPlots()
  void loadPage(pageNum.value)
}
onMounted(refresh)
</script>

<template>
  <section class="page-heading">
    <div class="heading-copy"><h1>{{ labels[kind] }}</h1></div>
    <button class="button primary" @click="open('create')"><Plus />新增{{ nouns[kind] }}</button>
  </section>
  <form class="filters panel" @submit.prevent="search">
    <label v-for="f in filters[kind]" :key="f.key">
      <span>{{ f.label.replace('全部', '') }}</span>
      <select v-if="f.type === 'status'" v-model="draft.status">
        <option :value="undefined">全部状态</option>
        <option v-for="(state, index) in planStates" :key="state" :value="index">{{ state }}</option>
      </select>
      <select v-else-if="f.type === 'plot'" v-model="draft.plotId">
        <option :value="undefined">全部地块</option>
        <option v-for="plot in plots" :key="plot.id" :value="plot.id">{{ plot.plotName }} · {{ plot.plotNo }}</option>
      </select>
      <input v-else v-model="draft[f.key]" :type="f.type || 'search'" :min="f.type === 'number' ? 0 : undefined" :placeholder="'请输入' + f.label" />
    </label>
    <div class="page-actions">
      <button type="submit" class="button primary"><Search />查询</button>
      <button type="button" class="button" @click="reset"><RotateCcw />重置</button>
    </div>
  </form>
  <div v-if="plotError && !error" class="error-box" role="alert">
    地块选项加载失败，{{ plotError }} <button class="button small" @click="loadPlots">重试</button>
  </div>
  <section class="panel table-panel" :aria-busy="loading">
    <div class="list-title">
      <h2 class="panel-title">{{ nouns[kind] }}列表 <small v-if="!error">共 {{ total }} 条</small></h2>
      <button title="刷新列表" aria-label="刷新列表" class="icon-button" :disabled="loading" @click="refresh"><RefreshCw /></button>
    </div>
    <div v-if="error" class="empty-state offline" role="alert">
      <CircleAlert /><strong>未能加载{{ nouns[kind] }}列表</strong><p>{{ error }}</p>
      <div class="page-actions">
        <button class="button" @click="refresh">重新加载</button>
        <button v-if="mode === 'api'" class="button primary" @click="emit('demo')">切换到本地演示</button>
      </div>
    </div>
    <div v-else-if="rows.length" class="table-wrap" :class="{ pending: loading }">
      <table class="data-table production-table">
        <thead><tr><th v-for="h in headers[kind]" :key="h">{{ h }}</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td><button class="row-title" title="查看详情" @click="open('detail', row)">
              <span v-if="'name' in row" class="person-icon" :class="'tint-' + row.id % 4">{{ row.name.slice(0, 1) }}</span>
              <span v-else class="person-icon"><component :is="'plotId' in row ? Sprout : MapPinned" :size="16" /></span>
              <b>{{ rowName(row) }}</b>
            </button></td>
            <td class="row-code">{{ rowCode(row) }}</td>
            <template v-if="'memberNo' in row">
              <td>{{ row.age ?? '—' }}</td><td>{{ row.phone || '—' }}</td>
              <td class="ellipsis" :title="row.address ?? ''">{{ row.address || '—' }}</td><td>{{ row.joinDate || '—' }}</td>
              <td><span class="status-pill" :class="row.status === 1 ? 'status-active' : 'status-inactive'">{{ row.status === 1 ? '在社' : '已退社' }}</span></td>
            </template>
            <template v-else-if="'plotId' in row">
              <td>{{ row.plotName || plots.find(p => p.id === row.plotId)?.plotName || '地块 ID ' + row.plotId }}</td>
              <td>{{ row.plannedAreaMu }}</td><td>{{ row.startDate }} 至 {{ row.endDate }}</td>
              <td><span class="status-pill" :class="['status-pending','status-active','status-growing','status-inactive'][row.status]">{{ planStates[row.status] }}</span></td>
            </template>
            <template v-else>
              <td class="ellipsis" :title="row.location">{{ row.location }}</td><td>{{ row.areaMu }}</td><td>{{ row.soilType || '—' }}</td>
              <td><span class="status-pill" :class="row.status === 1 ? 'status-active' : 'status-inactive'">{{ row.status === 1 ? '可用' : '停用' }}</span></td>
            </template>
            <td><div class="row-actions">
              <button type="button" @click="open('detail', row)">详情</button>
              <template v-if="kind !== 'plans' || row.status < 2">
                <button type="button" @click="open('edit', row)">编辑</button>
                <button class="warn-action" type="button" @click="open('delete', row)">{{ kind === 'plans' ? '取消计划' : kind === 'plots' ? '删除' : '退社' }}</button>
              </template>
            </div></td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="empty-state offline" role="status">
      <Inbox /><strong>{{ loading ? '正在加载…' : Object.keys(applied).length ? '没有符合条件的记录' : '暂无' + nouns[kind] + '记录' }}</strong>
      <button v-if="!loading && Object.keys(applied).length" class="button" @click="reset">清空筛选</button>
      <button v-else-if="!loading" class="button" @click="open('create')">新增{{ nouns[kind] }}</button>
    </div>
    <footer v-if="!error" class="pager">
      <span>第 {{ pageNum }} / {{ pageCount }} 页</span>
      <select v-model.number="pageSize" aria-label="每页数量" @change="loadPage()">
        <option v-for="size in [5, 10, 20, 50, 100]" :key="size" :value="size">{{ size }} 条 / 页</option>
      </select>
      <button class="icon-button" aria-label="上一页" :disabled="pageNum <= 1" @click="loadPage(pageNum - 1)"><ChevronLeft /></button>
      <button v-for="p in pageButtons" :key="p" class="icon-button page-index" :aria-current="pageNum === p ? 'page' : undefined" @click="loadPage(p)">{{ p }}</button>
      <button class="icon-button" aria-label="下一页" :disabled="pageNum >= pageCount" @click="loadPage(pageNum + 1)"><ChevronRight /></button>
    </footer>
  </section>
  <RecordEditor v-if="editor" v-bind="editor" :kind="kind" :mode="mode" :plots="plots" @close="editor = null" @saved="saved" />
</template>
