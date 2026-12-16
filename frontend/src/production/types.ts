export type Kind = 'members' | 'plots' | 'plans'
export type Mode = 'api' | 'mock'
export type Query = Record<string, string | number | undefined>
export type Fields = Record<string, string | number>

interface BaseRow {
  id: number
  status: number
  createTime?: string
  updateTime?: string
}

export interface Member extends BaseRow {
  memberNo: string
  name: string
  age?: number | null
  phone?: string | null
  address?: string | null
  joinDate?: string | null
}

export interface Plot extends BaseRow {
  plotNo: string
  plotName: string
  location: string
  areaMu: number
  soilType?: string | null
  remark?: string | null
}

export interface Plan extends BaseRow {
  planNo: string
  plotId: number
  plotName?: string
  plotNo?: string
  cropName: string
  plannedAreaMu: number
  startDate: string
  endDate: string
  remark?: string | null
}

export type Rows = { members: Member; plots: Plot; plans: Plan }
export type Row = Rows[Kind]

export interface Page<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}
