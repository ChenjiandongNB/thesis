import { shanghaiDate } from '../repository'
import type { Fields, Kind, Page, Plan, Plot, Query, Rows } from './types'

type DemoData = { [K in Kind]: Rows[K][] }
const storageKey = 'thesis-cooperative-production-v1'

function seed(): DemoData {
  const names = ['张三', '李明', '陈林', '罗燕', '张桂芬', '周建国', '王梅', '刘志远',
    '沈丽华', '孙晓芳', '陈建华', '许文静', '吴国平', '徐兰', '林海峰', '王秀英']
  const members = names.map((name, i) => ({
    id: i + 1, memberNo: 'M' + String(i + 1).padStart(3, '0'), name,
    age: 35 + (i * 7) % 27, phone: String(13800000001 + i),
    address: ['清河村', '东溪村', '竹溪村', '南塘村'][i % 4] + (i % 5 + 1) + '组',
    joinDate: shanghaiDate(-500 + i * 33), status: 1,
  }))
  const plots = [
    { plotName: '东区 1 号大棚', location: '清河村东侧', areaMu: 8, soilType: '壤土' },
    { plotName: '东区 3 号大棚', location: '清河村东侧', areaMu: 6.5, soilType: '沙壤土' },
    { plotName: '南区 2 号地', location: '南塘村南坡', areaMu: 12, soilType: '红壤' },
    { plotName: '西区育苗棚', location: '竹溪村西侧', areaMu: 2.5, soilType: '壤土' },
    { plotName: '南区 5 号地', location: '南塘村河畔', areaMu: 15, soilType: '沙壤土' },
    { plotName: '西区 2 号大棚', location: '竹溪村西侧', areaMu: 4, soilType: '壤土' },
    { plotName: '北区 1 号田', location: '东溪村北侧', areaMu: 5, soilType: '水稻土' },
  ].map((plot, i) => ({ ...plot, id: i + 1, plotNo: 'DK-00' + (i + 1), status: 1 }))
  function plan(id: number, plotId: number, cropName: string, plannedAreaMu: number,
                start: number, end: number, status: number): Plan {
    return { id, planNo: 'ZZ-00' + id, plotId, cropName, plannedAreaMu,
      startDate: shanghaiDate(start), endDate: shanghaiDate(end), status }
  }
  const plans = [
    plan(1, 3, '红薯', 10, -112, -5, 2),
    plan(2, 1, '番茄', 6, -92, 8, 1),
    plan(3, 2, '青椒', 4.5, -76, 10, 1),
    plan(4, 4, '生菜', 2, -38, 6, 1),
    plan(5, 5, '玉米', 12, -22, 58, 1),
    plan(6, 6, '生菜', 3.5, -10, 26, 1),
    plan(7, 3, '马铃薯', 8, 15, 110, 0),
    plan(8, 1, '黄瓜', 6, 20, 95, 0),
  ]
  return { members, plots, plans }
}

function save(data: DemoData) {
  localStorage.setItem(storageKey, JSON.stringify(data))
}

function load(): DemoData {
  const saved = localStorage.getItem(storageKey)
  if (saved) return JSON.parse(saved) as DemoData
  const initial = seed()
  save(initial)
  return initial
}

function visible<K extends Kind>(data: DemoData, kind: K): Rows[K][] {
  const rows: Rows[K][] = data[kind]
  return rows.filter(row => kind === 'plans' || row.status === 1)
}

function find<K extends Kind>(data: DemoData, kind: K, id: number): Rows[K] {
  const row = visible(data, kind).find(item => item.id === id)
  if (!row) throw new Error('记录不存在或已删除，请刷新列表')
  return row
}

function withPlot<T extends Rows[Kind]>(data: DemoData, row: T): T {
  if ('plotId' in row) {
    const plot = data.plots.find(p => p.id === row.plotId)
    return { ...row, plotNo: plot?.plotNo, plotName: plot?.plotName }
  }
  return row
}

const fuzzyFields = new Set(['name', 'phone', 'plotName', 'location', 'cropName'])

export async function demoList<K extends Kind>(kind: K, query: Query): Promise<Page<Rows[K]>> {
  const { pageNum = 1, pageSize = 10, ...filters } = query
  const current = Number(pageNum)
  const size = Number(pageSize)
  if (!Number.isInteger(current) || current < 1) throw new Error('页码不能小于1')
  if (!Number.isInteger(size) || size < 1 || size > 100) throw new Error('每页数量必须在1到100之间')
  const data = load()
  const rows = visible(data, kind).filter(row => {
    const values: Record<string, unknown> = { ...row }
    return Object.entries(filters).every(([key, filter]) => {
      const value = String(filter ?? '').trim().toLowerCase()
      const actual = String(values[key] ?? '').toLowerCase()
      return !value || (fuzzyFields.has(key) ? actual.includes(value) : actual === value)
    })
  }).sort((a, b) => b.id - a.id)
  const records = rows.slice((current - 1) * size, current * size).map(row => withPlot(data, row))
  return { records, total: rows.length, current, size, pages: Math.ceil(rows.length / size) }
}

export async function demoGet<K extends Kind>(kind: K, id: number): Promise<Rows[K]> {
  const data = load()
  return withPlot(data, find(data, kind, id))
}

function area(value: number) {
  if (!/^\d{1,8}(\.\d{1,2})?$/.test(String(value)) || value <= 0) {
    throw new Error('面积须大于 0，整数部分最多 8 位，小数部分最多 2 位')
  }
  return value
}

// 按百分之一亩累加。计划包含结束日，同一天先加新占用，再释放到期面积。
function checkCapacity(plot: Plot, plans: Plan[]) {
  const events: { date: string; delta: number }[] = []
  for (const plan of plans) {
    if (plan.plotId !== plot.id || plan.status >= 2) continue
    const delta = Math.round(plan.plannedAreaMu * 100)
    events.push({ date: plan.startDate, delta }, { date: plan.endDate, delta: -delta })
  }
  events.sort((a, b) => a.date.localeCompare(b.date) || b.delta - a.delta)
  let used = 0
  for (const { date, delta } of events) {
    used += delta
    if (used > Math.round(plot.areaMu * 100)) {
      throw new Error(date + ' 的计划面积合计 ' + used / 100 + ' 亩，超过地块总面积 ' + plot.areaMu + ' 亩')
    }
  }
}

function checkDate(value: string) {
  const date = new Date(value + 'T00:00:00Z')
  if (!Number.isFinite(date.getTime()) || date.toISOString().slice(0, 10) !== value) {
    throw new Error('请填写有效的日期')
  }
  return value
}

function upsert<T extends { id: number }>(rows: T[], row: T) {
  const index = rows.findIndex(item => item.id === row.id)
  if (index === -1) rows.push(row)
  else rows[index] = row
}

export async function demoSave(kind: Kind, id: number | null, fields: Fields): Promise<void> {
  const data = load()
  const old = id === null ? undefined : find(data, kind, id)
  const values: Record<string, unknown> = { ...old, ...fields }
  const text = (key: string) => String(values[key] ?? '').trim()
  function required(key: string, label: string, max: number) {
    const value = text(key)
    if (!value || value.length > max) throw new Error(label + '不能为空且不能超过' + max + '个字符')
    return value
  }
  function unique(key: string, label: string, max: number) {
    const code = required(key, label, max)
    for (const record of data[kind]) {
      const item: Record<string, unknown> = { ...record }
      if (record.id === id && code !== item[key]) throw new Error(label + '不可修改')
      if (record.id !== id && code.toLowerCase() === String(item[key]).toLowerCase()) {
        throw new Error(label + '已存在')
      }
    }
    return code
  }
  const nextId = id ?? data[kind].reduce((max, row) => Math.max(max, row.id), 0) + 1
  const now = new Date(Date.now() + 8 * 3600000).toISOString().slice(0, 19)
  const base = { id: nextId, createTime: old?.createTime ?? now, updateTime: now }
  if (kind === 'members') {
    const age = text('age') ? Number(values.age) : null
    if (age !== null && (!Number.isInteger(age) || age < 0 || age > 2147483647)) throw new Error('请填写非负整数年龄')
    if (text('phone') && !/^[0-9]{11}$/.test(text('phone'))) throw new Error('手机号必须为11位数字')
    if (text('address').length > 50) throw new Error('地址不能超过50个字符')
    upsert(data.members, {
      ...base, memberNo: unique('memberNo', '社员编号', 30), name: required('name', '姓名', 50),
      age, phone: text('phone') || null, address: text('address') || null,
      joinDate: text('joinDate') ? checkDate(text('joinDate')) : null, status: 1,
    })
  } else if (kind === 'plots') {
    const plot: Plot = {
      ...base, plotNo: unique('plotNo', '地块编号', 30), plotName: required('plotName', '地块名称', 50),
      location: required('location', '地块位置', 225), areaMu: area(Number(values.areaMu)),
      soilType: text('soilType'), remark: text('remark'), status: 1,
    }
    checkCapacity(plot, data.plans)
    upsert(data.plots, plot)
  } else {
    if (old && old.status >= 2) throw new Error('已完成或已取消的计划不可修改')
    const plot = find(data, 'plots', Number(values.plotId))
    const plan: Plan = {
      ...base, planNo: unique('planNo', '计划编号', 50), plotId: plot.id,
      cropName: required('cropName', '作物名称', 50), plannedAreaMu: area(Number(values.plannedAreaMu)),
      startDate: checkDate(text('startDate')), endDate: checkDate(text('endDate')),
      remark: text('remark'), status: Number(values.status ?? 0),
    }
    if (plan.endDate < plan.startDate) throw new Error('结束日期不能早于开始日期')
    if (plan.plannedAreaMu > plot.areaMu) throw new Error('计划面积不能超过地块总面积 ' + plot.areaMu + ' 亩')
    upsert(data.plans, plan)
    checkCapacity(plot, data.plans)
  }
  save(data)
}

export async function demoDelete(kind: Kind, id: number): Promise<void> {
  const data = load()
  const row = find(data, kind, id)
  if (kind === 'plots' && data.plans.some(plan => plan.plotId === id)) {
    throw new Error('该地块已关联种植计划，不能删除')
  }
  if (kind === 'plans' && row.status >= 2) throw new Error('已完成或已取消的计划不可取消')
  row.status = kind === 'plans' ? 3 : 0
  save(data)
}
