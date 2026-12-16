import { request } from '../http'
import { demoDelete, demoGet, demoList, demoSave } from './demo'
import type { Fields, Kind, Mode, Page, Query, Rows } from './types'

export const paths = { members: '/members', plots: '/plots', plans: '/planting-plans' }

// GET 的筛选条件放在 URL 后面，保留 age=0、status=0 这样的有效值。
export async function listPage<K extends Kind>(kind: K, mode: Mode, query: Query): Promise<Page<Rows[K]>> {
  if (mode === 'mock') return demoList(kind, query)
  const params = new URLSearchParams()
  for (const [key, value] of Object.entries(query)) {
    if (value != null && value !== '') params.set(key, String(value))
  }
  const page = await request<Page<Rows[K]>>(paths[kind] + '?' + params)
  if (!Array.isArray(page?.records) || !Number.isSafeInteger(page.total) || page.total < 0) {
    throw new Error('分页结果格式不正确，请检查 data.records 和 data.total。')
  }
  return page
}

export async function getRecord<K extends Kind>(kind: K, mode: Mode, id: number): Promise<Rows[K]> {
  if (mode === 'mock') return demoGet(kind, id)
  const row = await request<Rows[K]>(paths[kind] + '/' + id)
  if (row?.id !== id) throw new Error('返回的详情与所选记录不符，请刷新后重试。')
  return row
}

export function saveRecord(kind: Kind, mode: Mode, id: number | null, fields: Fields) {
  if (mode === 'mock') return demoSave(kind, id, fields)
  if (id === null) return request<void>(paths[kind], 'POST', fields)
  return request<void>(paths[kind] + '/' + id, 'PUT', fields)
}

export function deleteRecord(kind: Kind, mode: Mode, id: number) {
  if (mode === 'mock') return demoDelete(kind, id)
  return request<void>(paths[kind] + '/' + id, 'DELETE')
}
