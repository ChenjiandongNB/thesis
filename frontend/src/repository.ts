import { request as send } from './http'
import type {
  BatchCreateInput,
  InventoryLot,
  Product,
  ProductionBatch,
  Receipt,
  ReceiptCreateInput,
  Sale,
  SaleCreateInput,
} from './domain'

interface Repository {
  listProducts(): Promise<Product[]>
  listBatches(): Promise<ProductionBatch[]>
  createBatch(input: BatchCreateInput): Promise<ProductionBatch>
  completeBatch(id: number): Promise<ProductionBatch>
  listReceipts(): Promise<Receipt[]>
  createReceipt(input: ReceiptCreateInput): Promise<Receipt>
  listInventory(): Promise<InventoryLot[]>
  listSales(): Promise<Sale[]>
  createSale(input: SaleCreateInput): Promise<Sale>
}

interface DemoData {
  batches: ProductionBatch[]
  receipts: Receipt[]
  sales: Sale[]
}

const storageKey = 'thesis-cooperative-demo-v1'
const products: Product[] = [
  { id: 1, name: '番茄', unit: 'kg' },
  { id: 2, name: '青椒', unit: 'kg' },
  { id: 3, name: '生菜', unit: 'kg' },
  { id: 4, name: '红薯', unit: 'kg' },
  { id: 5, name: '玉米', unit: 'kg' },
]
const shanghaiDateFormat = new Intl.DateTimeFormat('sv-SE', {
  timeZone: 'Asia/Shanghai',
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
})

export function shanghaiDate(offset = 0): string {
  const today = shanghaiDateFormat.format(new Date())
  const utcMidnight = Date.parse(today + 'T00:00:00Z')
  return new Date(utcMidnight + offset * 86_400_000).toISOString().slice(0, 10)
}

function checkDate(value: string, label: string) {
  const time = Date.parse(value + 'T00:00:00Z')
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value) || !Number.isFinite(time) ||
      new Date(time).toISOString().slice(0, 10) !== value) {
    throw new Error('请输入有效的' + label)
  }
}

function requiredText(value: string, label: string): string {
  const text = value.trim()
  if (!text) throw new Error('请输入' + label)
  return text
}

function toHundredths(value: number): number {
  return Math.round(value * 100)
}

function positiveHundredths(value: number, label: string): number {
  const scaled = toHundredths(value)
  if (!/^\d+(\.\d{1,2})?$/.test(String(value)) || !Number.isSafeInteger(scaled) || scaled <= 0) {
    throw new Error(label + '须大于 0，且最多保留两位小数')
  }
  return scaled
}

function serial(prefix: string, date: string, id: number): string {
  return prefix + date.replaceAll('-', '') + '-' + String(id).padStart(3, '0')
}

function nextId(records: readonly { id: number }[]): number {
  return records.reduce((maxId, record) => Math.max(maxId, record.id), 0) + 1
}

function requireBatch(data: DemoData, id: number): ProductionBatch {
  const batch = data.batches.find((item) => item.id === id)
  if (!batch) throw new Error('生产批次不存在')
  return batch
}

function batchReference(batch: ProductionBatch) {
  return {
    batchId: batch.id,
    batchNo: batch.batchNo,
    productId: batch.productId,
    productName: batch.productName,
    unit: batch.unit,
  }
}

function salesQuantity(data: DemoData, batchId: number): number {
  return data.sales
    .filter((sale) => sale.batchId === batchId)
    .reduce((sum, sale) => sum + toHundredths(sale.quantity), 0)
}

function addBatch(data: DemoData, input: BatchCreateInput): ProductionBatch {
  const product = products.find((item) => item.id === input.productId)
  if (!product) throw new Error('请选择农产品')
  const plot = requiredText(input.plot, '种植地块')
  positiveHundredths(input.plannedQuantity, '计划产量')
  checkDate(input.plantedOn, '种植日期')
  checkDate(input.expectedHarvestOn, '预计采收日期')
  if (input.expectedHarvestOn < input.plantedOn) throw new Error('预计采收日期不能早于种植日期')
  const id = nextId(data.batches)
  const batch: ProductionBatch = {
    ...input,
    id,
    batchNo: serial('PC', input.plantedOn, id),
    productName: product.name,
    unit: product.unit,
    plot,
    receivedQuantity: 0,
    status: 'GROWING',
    note: input.note.trim(),
  }
  data.batches.push(batch)
  return batch
}

function addReceipt(data: DemoData, input: ReceiptCreateInput): Receipt {
  const batch = requireBatch(data, input.batchId)
  if (batch.status === 'COMPLETED') throw new Error('已完成的批次无法登记采收')
  checkDate(input.receivedOn, '入库日期')
  if (input.receivedOn < batch.plantedOn) throw new Error('入库日期不能早于种植日期')
  const operator = requiredText(input.operator, '经办人')
  const quantity = positiveHundredths(input.quantity, '入库数量')
  const received = toHundredths(batch.receivedQuantity) + quantity
  if (!Number.isSafeInteger(received)) throw new Error('累计入库数量超出可记录范围')
  const id = nextId(data.receipts)
  const receipt: Receipt = {
    ...input,
    ...batchReference(batch),
    id,
    receiptNo: serial('RK', input.receivedOn, id),
    quantity: quantity / 100,
    operator,
    note: input.note.trim(),
  }
  batch.status = 'HARVESTING'
  batch.receivedQuantity = received / 100
  data.receipts.push(receipt)
  return receipt
}

function addSale(data: DemoData, input: SaleCreateInput): Sale {
  const batch = requireBatch(data, input.batchId)
  checkDate(input.soldOn, '销售日期')
  const customer = requiredText(input.customer, '客户名称')
  const quantity = positiveHundredths(input.quantity, '出库数量')
  const unitPrice = positiveHundredths(input.unitPrice, '销售单价')
  const available = toHundredths(batch.receivedQuantity) - salesQuantity(data, batch.id)
  if (quantity > available) throw new Error('可用库存不足，当前剩余 ' + available / 100 + ' ' + batch.unit)
  const amount = quantity * unitPrice
  if (!Number.isSafeInteger(amount)) throw new Error('销售金额超出可记录范围')
  const id = nextId(data.sales)
  const sale: Sale = {
    ...input,
    ...batchReference(batch),
    id,
    saleNo: serial('CK', input.soldOn, id),
    quantity: quantity / 100,
    unitPrice: unitPrice / 100,
    totalAmount: Math.round(amount / 100) / 100,
    customer,
    note: input.note.trim(),
  }
  data.sales.push(sale)
  return sale
}

function seedDemo(): DemoData {
  const data: DemoData = { batches: [], receipts: [], sales: [] }
  const tomato = addBatch(data, {
    productId: 1, plot: '东区 1 号大棚', plantedOn: shanghaiDate(-92),
    expectedHarvestOn: shanghaiDate(-6), plannedQuantity: 1600, note: '秋季设施番茄',
  })
  const pepper = addBatch(data, {
    productId: 2, plot: '东区 3 号大棚', plantedOn: shanghaiDate(-76),
    expectedHarvestOn: shanghaiDate(-6), plannedQuantity: 980, note: '分两轮采收',
  })
  const potato = addBatch(data, {
    productId: 4, plot: '南区 2 号地', plantedOn: shanghaiDate(-112),
    expectedHarvestOn: shanghaiDate(-5), plannedQuantity: 720, note: '',
  })
  const lettuce = addBatch(data, {
    productId: 3, plot: '西区育苗棚', plantedOn: shanghaiDate(-38),
    expectedHarvestOn: shanghaiDate(-4), plannedQuantity: 620, note: '当日采收优先出库',
  })
  addBatch(data, {
    productId: 5, plot: '南区 5 号地', plantedOn: shanghaiDate(-22),
    expectedHarvestOn: shanghaiDate(58), plannedQuantity: 1400, note: '',
  })
  addBatch(data, {
    productId: 3, plot: '西区 2 号大棚', plantedOn: shanghaiDate(-10),
    expectedHarvestOn: shanghaiDate(26), plannedQuantity: 880, note: '',
  })

  const receive = (batch: ProductionBatch, offset: number, quantity: number, operator: string) =>
    addReceipt(data, { batchId: batch.id, receivedOn: shanghaiDate(offset), quantity, operator, note: '' })
  receive(tomato, -6, 420, '李明')
  receive(pepper, -5, 320, '陈林')
  receive(potato, -5, 280, '罗燕')
  receive(lettuce, -4, 380, '罗燕')
  receive(tomato, -3, 650, '李明')
  receive(pepper, -2, 210, '陈林')
  receive(potato, -1, 360, '李明')
  receive(lettuce, 0, 160, '罗燕')
  receive(tomato, 0, 210, '陈林')
  potato.status = 'COMPLETED'

  const sell = (batch: ProductionBatch, offset: number, quantity: number, unitPrice: number, customer: string) =>
    addSale(data, { batchId: batch.id, soldOn: shanghaiDate(offset), quantity, unitPrice, customer, note: '' })
  sell(tomato, -6, 160, 5.8, '田家果蔬配送')
  sell(pepper, -5, 120, 7.2, '谷仓生鲜门店')
  sell(potato, -4, 80, 4.5, '青田农贸市场')
  sell(lettuce, -3, 234, 4.8, '松禾餐饮采购')
  sell(tomato, -2, 420, 5.6, '田家果蔬配送')
  sell(potato, -1, 560, 4.6, '青田农贸市场')
  sell(lettuce, 0, 110, 5, '谷仓生鲜门店')
  return data
}

function saveDemoData(data: DemoData): void {
  localStorage.setItem(storageKey, JSON.stringify(data))
}

function loadDemoData(): DemoData {
  const stored = localStorage.getItem(storageKey)
  if (stored) return JSON.parse(stored) as DemoData
  const initial = seedDemo()
  saveDemoData(initial)
  return initial
}

function updateDemo<T>(change: (data: DemoData) => T): T {
  const data = loadDemoData()
  const value = change(data)
  saveDemoData(data)
  return value
}

function descendingByDate<T extends { id: number }>(records: T[], dateOf: (record: T) => string): T[] {
  return records.sort((a, b) => dateOf(b).localeCompare(dateOf(a)) || b.id - a.id)
}

const demoRepository: Repository = {
  async listProducts() {
    return products.map((product) => ({ ...product }))
  },
  async listBatches() {
    return descendingByDate(loadDemoData().batches, (batch) => batch.plantedOn)
  },
  async createBatch(input) {
    return updateDemo((data) => addBatch(data, input))
  },
  async completeBatch(id) {
    return updateDemo((data) => {
      const batch = requireBatch(data, id)
      if (batch.status !== 'HARVESTING') throw new Error('采收中的批次才可以标记为完成')
      batch.status = 'COMPLETED'
      return batch
    })
  },
  async listReceipts() {
    return descendingByDate(loadDemoData().receipts, (receipt) => receipt.receivedOn)
  },
  async createReceipt(input) {
    return updateDemo((data) => addReceipt(data, input))
  },
  async listInventory() {
    const data = loadDemoData()
    return descendingByDate(data.batches, (batch) => batch.plantedOn)
      .filter((batch) => batch.receivedQuantity > 0)
      .map((batch) => {
        const sold = salesQuantity(data, batch.id)
        const available = toHundredths(batch.receivedQuantity) - sold
        return {
          ...batchReference(batch),
          plot: batch.plot,
          receivedQuantity: batch.receivedQuantity,
          soldQuantity: sold / 100,
          availableQuantity: available / 100,
        }
      })
  },
  async listSales() {
    return descendingByDate(loadDemoData().sales, (sale) => sale.soldOn)
  },
  async createSale(input) {
    return updateDemo((data) => addSale(data, input))
  },
}

export const dataMode = import.meta.env.VITE_DATA_MODE === 'api' ? 'api' : 'mock'

// 原有产销接口同时接受初版约定的 code=0。
function request<T>(path: string, method = 'GET', body?: object): Promise<T> {
  return send<T>(path, method, body, true)
}

const apiRepository: Repository = {
  listProducts: () => request('/products'),
  listBatches: () => request('/batches'),
  createBatch: (input) => request('/batches', 'POST', input),
  completeBatch: (id) => request('/batches/' + id + '/status', 'PATCH', { status: 'COMPLETED' }),
  listReceipts: () => request('/receipts'),
  createReceipt: (input) => request('/receipts', 'POST', input),
  listInventory: () => request('/inventory'),
  listSales: () => request('/sales'),
  createSale: (input) => request('/sales', 'POST', input),
}

export const repository = dataMode === 'api' ? apiRepository : demoRepository
