import { useSession } from './session'

interface Result<T> {
  code: number
  message: string
  data: T
}

const baseUrl = (import.meta.env.VITE_API_BASE_URL?.trim() || '/api').replace(/\/+$/, '')

// 各个接口都经过这里，把 Java 的 Result<T> 拆成页面要用的 data 和操作提示。
export async function request<T>(path: string, method = 'GET', body?: object, allowLegacyCode = false): Promise<T> {
  const session = useSession()
  const url = baseUrl + path
  const json = body === undefined ? undefined : JSON.stringify(body)
  const start = performance.now()
  const time = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  let status = 0
  let response: unknown
  try {
    const res = await fetch(url, {
      method,
      headers: { Accept: 'application/json', ...(json && { 'Content-Type': 'application/json' }) },
      body: json,
      signal: AbortSignal.timeout(15000),
    })
    status = res.status
    response = await res.json().catch(() => null)
    const result = response as Result<T> | null
    if (!res.ok || !result || !(result.code === 200 || (allowLegacyCode && result.code === 0))) {
      if (result?.message) throw new Error(result.message)
      if (!result && status >= 500) throw new Error('后端未响应，请检查 Spring Boot 是否启动、代理端口是否正确。')
      if (status === 404) throw new Error('找不到接口或记录，请核对后端路径。')
      throw new Error('未收到预期的 Result 响应（HTTP ' + status + '）')
    }
    if (result.data === undefined && method === 'GET') throw new Error('查询结果缺少 data 字段')
    return result.data
  } catch (error) {
    if (!status || error instanceof DOMException) {
      const detail = method === 'GET' ? '请检查后端服务后重试。' : '请先刷新列表确认结果，避免重复提交。'
      response = '连接失败或请求超时。' + detail
      throw new Error(String(response))
    }
    throw error
  } finally {
    session.record({ method, url, status, body: json, time, duration: Math.round(performance.now() - start), response })
  }
}
