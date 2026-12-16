<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { ChevronLeft, ChevronRight, ClipboardList, Plus, Search } from 'lucide-vue-next'
import type { DialogKind, RecordPage } from './workspace'
import { batchLabels, formatMoney, formatQuantity, openDialog, pageLabels, workspace } from './workspace'

const props = defineProps<{ page: RecordPage }>()

const pageInfo = {
  batches: {
    description: '按地块跟踪种植、采收计划和批次进度。',
    columns: ['批次编号', '农产品 / 地块', '种植日期', '预计采收', '计划产量', '状态', '操作'],
    action: '新建批次',
    kind: 'batch',
    placeholder: '搜索批次、农产品或地块',
    empty: '暂无生产批次，请先新建批次。',
  },
  receipts: {
    description: '登记各生产批次的实际采收量，完成后计入批次库存。',
    columns: ['入库单号', '农产品 / 批次', '入库数量', '入库日期', '经办人', '备注'],
    action: '登记采收',
    kind: 'receipt',
    placeholder: '搜索入库单号、批次或经办人',
    empty: '暂无入库记录，可以为生产批次登记采收。',
  },
  inventory: {
    description: '按生产批次查看累计入库、出库和剩余可售数量。',
    columns: ['批次编号', '农产品 / 地块', '累计入库', '累计出库', '可用库存', '状态', '操作'],
    action: '销售出库',
    kind: 'sale',
    placeholder: '搜索批次、农产品或地块',
    empty: '暂无批次库存，登记采收后会在这里显示。',
  },
  sales: {
    description: '登记客户购买的产品数量和价格，完成后扣减对应批次库存。',
    columns: ['出库单号', '农产品 / 批次', '客户', '出库数量', '成交单价', '销售金额', '出库日期'],
    action: '新建出库单',
    kind: 'sale',
    placeholder: '搜索出库单号、批次或客户',
    empty: '暂无销售记录，有可用库存后可登记销售出库。',
  },
} satisfies Record<RecordPage, { description: string; columns: string[]; action: string; kind: DialogKind; placeholder: string; empty: string }>

interface Row {
  key: number
  number: string
  product: string
  secondary: string
  cells: string[]
  searchExtra?: string
  status?: { key: string; label: string; tone: string }
  actions?: { label: string; kind: DialogKind }[]
}

const info = computed(() => pageInfo[props.page])
const search = ref('')
const filter = ref('')
const pageNumber = ref(1)
const pageSize = 8
const source = computed<Row[]>(() => {
  switch (props.page) {
    case 'batches':
      return workspace.batches.map(batch => ({
        key: batch.id,
        number: batch.batchNo,
        product: batch.productName,
        secondary: batch.plot,
        cells: [batch.plantedOn, batch.expectedHarvestOn, formatQuantity(batch.plannedQuantity, batch.unit)],
        status: { key: batch.status, label: batchLabels[batch.status], tone: batch.status.toLowerCase() },
        actions: [
          ...(batch.status !== 'COMPLETED' ? [{ label: '登记采收', kind: 'receipt' as const }] : []),
          ...(batch.status === 'HARVESTING' ? [{ label: '完成批次', kind: 'complete' as const }] : []),
        ],
      }))
    case 'receipts':
      return workspace.receipts.map(receipt => ({
        key: receipt.id,
        number: receipt.receiptNo,
        product: receipt.productName,
        secondary: receipt.batchNo,
        cells: [formatQuantity(receipt.quantity, receipt.unit), receipt.receivedOn, receipt.operator, receipt.note || '—'],
        searchExtra: receipt.operator,
      }))
    case 'inventory':
      return workspace.inventory.map(entry => ({
        key: entry.batchId,
        number: entry.batchNo,
        product: entry.productName,
        secondary: entry.plot,
        cells: [entry.receivedQuantity, entry.soldQuantity, entry.availableQuantity].map(weight => formatQuantity(weight, entry.unit)),
        status: entry.availableQuantity > 0
          ? { key: 'available', label: '可出库', tone: 'harvesting' }
          : { key: 'empty', label: '已售罄', tone: 'completed' },
        actions: entry.availableQuantity > 0 ? [{ label: '销售出库', kind: 'sale' }] : [],
      }))
    case 'sales':
      return workspace.sales.map(sale => ({
        key: sale.id,
        number: sale.saleNo,
        product: sale.productName,
        secondary: sale.batchNo,
        cells: [sale.customer, formatQuantity(sale.quantity, sale.unit), formatMoney(sale.unitPrice) + ' / ' + sale.unit, formatMoney(sale.totalAmount), sale.soldOn],
        searchExtra: sale.customer,
      }))
  }
})

const filtered = computed(() => {
  const query = search.value.trim().toLocaleLowerCase()
  return source.value.filter(row => {
    const searchable = [row.number, row.product, row.secondary, row.searchExtra].join(' ').toLocaleLowerCase()
    return searchable.includes(query) && (filter.value === '' || row.status?.key === filter.value)
  })
})
const pageCount = computed(() => Math.max(1, Math.ceil(filtered.value.length / pageSize)))
const rows = computed(() => filtered.value.slice((pageNumber.value - 1) * pageSize, pageNumber.value * pageSize))

watch(() => props.page, () => {
  search.value = ''
  filter.value = ''
  pageNumber.value = 1
})
watch([search, filter], () => { pageNumber.value = 1 })
watch(pageCount, count => { pageNumber.value = Math.min(pageNumber.value, count) })
</script>

<template>
  <section class="page-heading">
    <div class="heading-copy">
      <h1>{{ pageLabels[page] }}</h1>
      <p>{{ info.description }}</p>
    </div>
    <div class="page-actions">
      <button class="button primary" type="button" @click="openDialog(info.kind)"><Plus :size="19" />{{ info.action }}</button>
    </div>
  </section>

  <section class="panel table-panel" :aria-label="pageLabels[page] + '记录'">
    <div class="table-toolbar">
      <label class="search-field">
        <Search :size="17" />
        <input v-model="search" type="search" :placeholder="info.placeholder" :aria-label="info.placeholder" />
      </label>
      <label v-if="page === 'batches' || page === 'inventory'" class="select-field">
        <select v-model="filter" aria-label="筛选状态">
          <option value="">全部状态</option>
          <template v-if="page === 'batches'">
            <option v-for="(label, state) in batchLabels" :key="state" :value="state">{{ label }}</option>
          </template>
          <template v-else>
            <option value="available">可出库</option>
            <option value="empty">已售罄</option>
          </template>
        </select>
      </label>
    </div>

    <div v-if="rows.length" class="table-wrap">
      <table class="data-table">
        <thead><tr><th v-for="column in info.columns" :key="column" scope="col">{{ column }}</th></tr></thead>
        <tbody>
          <tr v-for="row in rows" :key="row.key">
            <td><span class="row-main">{{ row.number }}</span></td>
            <td><span class="row-main">{{ row.product }}</span><span class="row-secondary">{{ row.secondary }}</span></td>
            <td v-for="(cell, index) in row.cells" :key="index">{{ cell }}</td>
            <td v-if="row.status"><span class="status-pill" :class="'status-' + row.status.tone">{{ row.status.label }}</span></td>
            <td v-if="row.actions">
              <div v-if="row.actions.length" class="row-actions">
                <button v-for="action in row.actions" :key="action.kind" class="button quiet small" type="button" @click="openDialog(action.kind, row.key)">{{ action.label }}</button>
              </div>
              <span v-else class="row-secondary">—</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="empty-state">
      <ClipboardList :size="28" />
      <p>{{ search.trim() || filter ? '没有符合条件的记录' : info.empty }}</p>
      <button v-if="search.trim() || filter" class="button quiet small" type="button" @click="search = ''; filter = ''">清空筛选</button>
    </div>

    <footer class="pager">
      <span>共 {{ filtered.length }} 条记录</span>
      <div>
        <button class="icon-button" type="button" aria-label="上一页" :disabled="pageNumber <= 1" @click="pageNumber--"><ChevronLeft :size="18" /></button>
        <span>{{ pageNumber }} / {{ pageCount }}</span>
        <button class="icon-button" type="button" aria-label="下一页" :disabled="pageNumber >= pageCount" @click="pageNumber++"><ChevronRight :size="18" /></button>
      </div>
    </footer>
  </section>
</template>
