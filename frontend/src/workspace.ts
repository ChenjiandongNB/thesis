import { reactive, ref } from 'vue'
import type { BatchStatus, InventoryLot, Product, ProductionBatch, Receipt, Sale } from './domain'
import { repository } from './repository'

export type RecordPage = 'batches' | 'receipts' | 'inventory' | 'sales'
export type DialogKind = 'batch' | 'receipt' | 'sale' | 'complete'

interface Workspace {
  products: Product[]
  batches: ProductionBatch[]
  receipts: Receipt[]
  inventory: InventoryLot[]
  sales: Sale[]
  ready: boolean
  loading: boolean
  error: string
}

export const workspace = reactive<Workspace>({
  products: [],
  batches: [],
  receipts: [],
  inventory: [],
  sales: [],
  ready: false,
  loading: false,
  error: '',
})

export const dialog = ref<{ kind: DialogKind; batchId?: number } | null>(null)
export const notice = ref('')
let noticeTimer: ReturnType<typeof setTimeout> | undefined

export const batchLabels: Record<BatchStatus, string> = {
  GROWING: '生长中',
  HARVESTING: '采收中',
  COMPLETED: '已完成',
}

export const pageLabels: Record<RecordPage | 'dashboard', string> = {
  dashboard: '经营概览',
  batches: '生产批次',
  receipts: '采收入库',
  inventory: '库存查询',
  sales: '销售出库',
}

const numberFormat = new Intl.NumberFormat('zh-CN', { maximumFractionDigits: 2 })
const currencyFormat = new Intl.NumberFormat('zh-CN', {
  style: 'currency',
  currency: 'CNY',
  maximumFractionDigits: 2,
})
const dateFormat = new Intl.DateTimeFormat('sv-SE', {
  timeZone: 'Asia/Shanghai',
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
})

export const formatNumber = (value: number) => numberFormat.format(value)
export const formatMoney = (value: number) => currencyFormat.format(value)
export const formatQuantity = (quantity: number, unit: string) => formatNumber(quantity) + ' ' + unit
export const today = () => dateFormat.format(new Date())

export function errorText(error: unknown, fallback: string): string {
  return error instanceof Error && error.message ? error.message : fallback
}

export function openDialog(kind: DialogKind, batchId?: number) {
  dialog.value = { kind, batchId }
}

export function notify(message: string) {
  clearTimeout(noticeTimer)
  notice.value = message
  noticeTimer = setTimeout(() => { notice.value = '' }, 5000)
}

export async function refreshWorkspace() {
  if (workspace.loading) return false

  workspace.loading = true
  workspace.error = ''
  try {
    const [products, batches, receipts, inventory, sales] = await Promise.all([
      repository.listProducts(),
      repository.listBatches(),
      repository.listReceipts(),
      repository.listInventory(),
      repository.listSales(),
    ])
    Object.assign(workspace, { products, batches, receipts, inventory, sales, ready: true })
    return true
  } catch (error) {
    workspace.error = errorText(error, '加载失败，请重试。')
    return false
  } finally {
    workspace.loading = false
  }
}
