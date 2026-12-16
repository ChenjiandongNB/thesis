import type { Fields, Kind, Row } from './types'

export const labels = { members: '社员管理', plots: '地块管理', plans: '种植计划' }
export const nouns = { members: '社员', plots: '地块', plans: '计划' }
export const planStates = ['待种植', '种植中', '已完成', '已取消']

export interface FormField {
  key: string
  label: string
  type?: 'number' | 'date' | 'plot' | 'status' | 'textarea' | 'tel'
  required?: boolean
  max?: number
  hint?: string
  wide?: boolean
}

// 每组首项是不可修改的业务编号，数据库主键 id 仅用于请求路径。
export const forms: Record<Kind, FormField[]> = {
  members: [
    { key: 'memberNo', label: '社员编号', required: true, max: 30, hint: '例如 M017' },
    { key: 'name', label: '姓名', required: true, max: 50 },
    { key: 'age', label: '年龄', type: 'number' },
    { key: 'phone', label: '手机号', type: 'tel', max: 11, hint: '11 位手机号码' },
    { key: 'joinDate', label: '入社日期', type: 'date' },
    { key: 'address', label: '家庭住址', max: 50 },
  ],
  plots: [
    { key: 'plotNo', label: '地块编号', required: true, max: 30, hint: '例如 DK-008' },
    { key: 'plotName', label: '地块名称', required: true, max: 50 },
    { key: 'location', label: '地块位置', required: true, max: 225, wide: true },
    { key: 'areaMu', label: '地块面积（亩）', type: 'number', required: true, hint: '最多两位小数' },
    { key: 'soilType', label: '土壤类型', max: 50, hint: '例如 沙壤土' },
    { key: 'remark', label: '备注', type: 'textarea', max: 500, wide: true },
  ],
  plans: [
    { key: 'planNo', label: '计划编号', required: true, max: 50, hint: '例如 ZZ-009' },
    { key: 'cropName', label: '作物名称', required: true, max: 50 },
    { key: 'plotId', label: '所属地块', type: 'plot', required: true },
    { key: 'plannedAreaMu', label: '计划面积（亩）', type: 'number', required: true, hint: '最多两位小数' },
    { key: 'startDate', label: '开始日期', type: 'date', required: true },
    { key: 'endDate', label: '结束日期', type: 'date', required: true },
    { key: 'status', label: '计划状态', type: 'status' },
    { key: 'remark', label: '备注', type: 'textarea', max: 500, wide: true },
  ],
}

export const filters: Record<Kind, FormField[]> = {
  members: [
    { key: 'name', label: '姓名' }, { key: 'memberNo', label: '社员编号' },
    { key: 'phone', label: '手机号' }, { key: 'age', label: '年龄', type: 'number' },
  ],
  plots: [
    { key: 'plotName', label: '地块名称' }, { key: 'plotNo', label: '地块编号' },
    { key: 'location', label: '地块位置' },
  ],
  plans: [
    { key: 'cropName', label: '作物名称' }, { key: 'planNo', label: '计划编号' },
    { key: 'plotId', label: '全部地块', type: 'plot' }, { key: 'status', label: '全部状态', type: 'status' },
  ],
}

export function rowName(row: Row) {
  if ('name' in row) return row.name
  if ('plotId' in row) return row.cropName
  return row.plotName
}

export function rowCode(row: Row) {
  if ('memberNo' in row) return row.memberNo
  if ('plotId' in row) return row.planNo
  return row.plotNo
}

export function formValues(kind: Kind, row: Row | null): Fields {
  const source: Record<string, unknown> = { ...row }
  return Object.fromEntries(forms[kind].map(({ key }) => [key, String(source[key] ?? '')]))
}

// 后端用 null 表示不改。避免用户清空已有内容后，界面却提示修改成功。
export function payload(kind: Kind, values: Fields, original: Row | null) {
  const before = formValues(kind, original)
  const body: Fields = {}
  for (const field of forms[kind]) {
    const { key, label, type } = field
    if (original && key === forms[kind][0].key) continue
    if (!original && key === 'status') continue
    const value = String(values[key] ?? '').trim()
    if (original && value === String(before[key]).trim()) continue
    if (!value) {
      if (field.required) throw new Error('请填写' + label)
      if (original && before[key]) throw new Error('暂不支持清空' + label + '，请恢复原值或填写新值。')
      continue
    }
    if (field.max && value.length > field.max) throw new Error(label + '不能超过 ' + field.max + ' 个字符')
    if (type === 'tel' && !/^[0-9]{11}$/.test(value)) throw new Error('手机号必须为11位数字')
    if (type === 'number') {
      if (key === 'age') {
        if (!Number.isInteger(+value) || +value < 0 || +value > 2147483647) throw new Error('请填写非负整数年龄')
      } else if (!/^\d{1,8}(\.\d{1,2})?$/.test(value) || +value <= 0) {
        throw new Error('面积须大于 0，整数最多 8 位，小数最多 2 位')
      }
    }
    body[key] = type === 'number' || type === 'plot' || type === 'status' ? Number(value) : value
  }
  if (kind === 'plans' && values.startDate > values.endDate) throw new Error('结束日期不能早于开始日期')
  if (!Object.keys(body).length) throw new Error('请至少修改一个字段')
  return body
}
