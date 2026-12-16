<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { ArrowUpRight, CalendarDays, ChevronRight, ClipboardList, PackageCheck, Plus, Sprout, Wallet, Warehouse, Wheat } from 'lucide-vue-next'
import CropIcon from './CropIcon.vue'
import { batchLabels, formatMoney, formatNumber, formatQuantity, openDialog, today, workspace } from './workspace'

const activeBatches = computed(() => workspace.batches.filter(batch => batch.status !== 'COMPLETED'))
const stock = computed(() => workspace.inventory.reduce((sum, entry) => sum + entry.availableQuantity, 0))

const metrics = computed(() => [
  { label: '生产批次', value: formatNumber(workspace.batches.length), unit: '批', detail: activeBatches.value.length + ' 个批次进行中', icon: Sprout, tone: 'tone-green' },
  { label: '累计采收入库', value: formatNumber(workspace.receipts.reduce((sum, entry) => sum + entry.quantity, 0)), unit: 'kg', detail: workspace.receipts.length + ' 笔采收入库', icon: PackageCheck, tone: 'tone-blue' },
  { label: '当前可用库存', value: formatNumber(stock.value), unit: 'kg', detail: workspace.inventory.filter(entry => entry.availableQuantity > 0).length + ' 个批次可出库', icon: Warehouse, tone: 'tone-amber' },
  { label: '累计销售额', value: formatMoney(workspace.sales.reduce((sum, entry) => sum + entry.totalAmount, 0)), unit: '', detail: workspace.sales.length + ' 笔销售出库', icon: Wallet, tone: 'tone-purple' },
])

const period = ref(7)
const hovered = ref<number | null>(null)
const dayLabel = new Intl.DateTimeFormat('zh-CN', { dateStyle: 'full', timeZone: 'Asia/Shanghai' }).format(new Date())
const trend = computed(() => {
  const date = new Date(today() + 'T00:00:00Z')
  date.setUTCDate(date.getUTCDate() - period.value + 1)
  return Array.from({ length: period.value }, () => {
    const day = date.toISOString().slice(0, 10)
    const receipt = workspace.receipts.reduce((sum, entry) => entry.receivedOn === day ? sum + entry.quantity : sum, 0)
    const sale = workspace.sales.reduce((sum, entry) => entry.soldOn === day ? sum + entry.quantity : sum, 0)
    date.setUTCDate(date.getUTCDate() + 1)
    return { day, label: day.slice(5).replace('-', '/'), receipt, sale }
  })
})

const tickStep = computed(() => Math.ceil(Math.max(100, ...trend.value.flatMap(day => [day.receipt, day.sale])) / 100) * 25)
const chartTicks = computed(() => [4, 3, 2, 1, 0].map(n => n * tickStep.value))
const series = ['receipt', 'sale'] as const
const y = (weight: number) => 200 - 200 * weight / chartTicks.value[0]
const x = (i: number) => i * 600 / (period.value - 1)
function line(key: typeof series[number]) {
  return trend.value.map((day, i, all) => {
    if (!i) return 'M0 ' + y(day[key])
    const mid = (x(i - 1) + x(i)) / 2
    return 'C' + mid + ' ' + y(all[i - 1][key]) + ' ' + mid + ' ' + y(day[key]) + ' ' + x(i) + ' ' + y(day[key])
  }).join(' ')
}
const visibleBatches = computed(() => [...activeBatches.value]
  .sort((a, b) => a.expectedHarvestOn.localeCompare(b.expectedHarvestOn))
  .slice(0, 4))
const progress = (quantity: number, target: number) => target > 0 ? Math.round(quantity / target * 100) : 0

const activity = computed(() => [
  ...workspace.receipts.map(entry => ({
    key: 'receipt-' + entry.id,
    number: entry.receiptNo,
    kind: '采收入库',
    product: entry.productName,
    batch: entry.batchNo,
    amount: '+' + formatQuantity(entry.quantity, entry.unit),
    date: entry.receivedOn,
    direction: 'inbound',
  })),
  ...workspace.sales.map(entry => ({
    key: 'sale-' + entry.id,
    number: entry.saleNo,
    kind: '销售出库',
    product: entry.productName,
    batch: entry.batchNo,
    amount: '−' + formatQuantity(entry.quantity, entry.unit),
    date: entry.soldOn,
    direction: 'outbound',
  })),
].sort((left, right) => right.date.localeCompare(left.date)).slice(0, 5))
</script>

<template>
  <section class="overview-hero">
    <div class="hero-copy">
      <p><CalendarDays :size="15" />{{ dayLabel }}</p>
      <h1>合作社经营概览</h1>
      <div class="page-actions">
        <RouterLink class="button primary" to="/members">社员管理 <ArrowUpRight /></RouterLink>
        <button class="button" @click="openDialog('receipt')"><Wheat />登记采收</button>
      </div>
    </div>
  </section>

  <section class="metrics-grid" aria-label="经营指标">
    <RouterLink v-for="(metric, i) in metrics" :key="metric.label" class="metric-card" :to="['/batches','/receipts','/inventory','/sales'][i]">
      <span class="metric-icon" :class="metric.tone"><component :is="metric.icon" /></span>
      <h2 class="metric-label">{{ metric.label }}</h2>
      <div class="metric-value">{{ metric.value }}<span v-if="metric.unit" class="metric-unit">{{ metric.unit }}</span></div>
      <p class="metric-detail">{{ metric.detail }} <ChevronRight :size="13" /></p>
    </RouterLink>
  </section>

  <div class="dashboard-grid">
    <section class="panel">
      <div class="panel-heading">
        <h2 class="panel-title">产销趋势 <small>单位 kg</small></h2>
        <select v-model.number="period" class="chart-period" aria-label="产销趋势天数" @change="hovered = null">
          <option :value="7">近 7 天</option><option :value="14">近 14 天</option><option :value="30">近 30 天</option>
        </select>
      </div>
      <div class="chart-legend">
        <span><i class="legend-dot receipt"></i>采收入库</span>
        <span><i class="legend-dot sale"></i>销售出库</span>
      </div>
      <div v-if="trend.some(day => day.receipt || day.sale)" class="trend-chart">
        <div v-for="(tick,i) in chartTicks" :key="tick" class="chart-rule" :style="{top: i * 25 + '%'}"><span>{{ formatNumber(tick) }}</span></div>
        <svg viewBox="0 0 600 200" role="img" aria-label="每日采收和销售重量变化" preserveAspectRatio="none">
          <defs>
            <linearGradient v-for="k in series" :id="k" :key="k" x1="0" x2="0" y1="0" y2="1" :class="k">
              <stop stop-color="currentColor" stop-opacity=".18"/><stop offset="1" stop-color="currentColor" stop-opacity=".01"/>
            </linearGradient>
          </defs>
          <g v-for="k in series" :key="k" :class="k">
            <path :d="line(k) + ' L600 200 L0 200Z'" :fill="'url(#'+k+')'" />
            <path :d="line(k)" fill="none" stroke="currentColor" stroke-width="2.6" vector-effect="non-scaling-stroke" />
          </g>
        </svg>
        <div v-for="(day,i) in trend" :key="day.day" class="trend-target" :class="{ hover: i === hovered }"
          :style="{ left: x(i)/6 + '%', width: 100 / (period-1) + '%' }"
          :aria-label="day.label + ' 入库 ' + day.receipt + ' kg 出库 ' + day.sale + ' kg'" tabindex="0"
          @mouseenter="hovered = i" @focus="hovered = i" @mouseleave="hovered = null" @blur="hovered = null">
          <i v-for="k in series" :key="k" :class="k" :style="{ top: y(day[k])/2 + '%' }"></i>
          <span v-if="i % Math.ceil(period / 7) === (period - 1) % Math.ceil(period / 7)" class="trend-label">{{ day.label }}</span>
          <div v-if="i === hovered" class="trend-tip" :class="{ last: i >= period/2 }">
            <b>{{ day.label }}</b><span>采收 {{ day.receipt }} kg</span><span>销售 {{ day.sale }} kg</span>
          </div>
        </div>
      </div>
      <div v-else class="empty-state">这段时间暂无采收或销售记录</div>
    </section>
    <section class="panel">
      <div class="panel-heading">
        <h2 class="panel-title">批次进度</h2>
        <RouterLink class="button quiet small" to="/batches">查看全部 <ChevronRight /></RouterLink>
      </div>
      <ul v-if="visibleBatches.length" class="progress-list">
        <li v-for="batch in visibleBatches" :key="batch.id">
          <CropIcon :crop="batch.productName" />
          <div class="crop-data">
            <div><b>{{ batch.productName }}</b><span>{{ batch.plot }}</span></div>
            <div class="progress-track" role="progressbar" :aria-label="batch.productName + '采收进度'" :aria-valuenow="Math.min(100, progress(batch.receivedQuantity, batch.plannedQuantity))"
              :title="formatNumber(batch.receivedQuantity) + ' / ' + formatQuantity(batch.plannedQuantity, batch.unit)">
              <span class="progress-fill" :style="{ width: Math.min(100, progress(batch.receivedQuantity, batch.plannedQuantity)) + '%' }"></span>
            </div>
          </div>
          <span class="crop-stats">{{ progress(batch.receivedQuantity, batch.plannedQuantity) }}%<small>{{ batchLabels[batch.status] }}</small></span>
        </li>
      </ul>
      <div v-else class="empty-state"><Sprout />暂无进行中的批次</div>
      <button class="add-batch" @click="openDialog('batch')"><Plus :size="16" />新建批次</button>
    </section>
  </div>

  <section class="panel table-panel">
    <div class="panel-heading">
      <h2 class="panel-title">最近业务记录</h2>
      <RouterLink class="button quiet small" to="/inventory">查看库存 <ChevronRight /></RouterLink>
    </div>
    <div v-if="activity.length" class="table-wrap">
      <table class="data-table">
        <thead><tr><th scope="col">业务单号</th><th scope="col">业务类型</th><th scope="col">农产品 / 批次</th><th scope="col">数量变动</th><th scope="col">业务日期</th></tr></thead>
        <tbody>
          <tr v-for="entry in activity" :key="entry.key">
            <td><span class="row-main">{{ entry.number }}</span></td>
            <td><span class="status-pill" :class="entry.direction === 'inbound' ? 'status-harvesting' : 'status-growing'">{{ entry.kind }}</span></td>
            <td><span class="row-main">{{ entry.product }}</span><span class="row-secondary">{{ entry.batch }}</span></td>
            <td><span class="row-main">{{ entry.amount }}</span></td>
            <td>{{ entry.date }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="empty-state"><ClipboardList :size="25" /><p>暂无采收或销售记录</p></div>
  </section>
</template>
