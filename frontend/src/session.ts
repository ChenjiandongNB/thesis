import { defineStore } from 'pinia'
import { reactive, ref } from 'vue'
import type { Kind, Mode } from './production/types'

export interface Trace {
  method: string
  url: string
  status: number
  time: string
  duration: number
  body?: string
  response: unknown
}

// 只持久化各模块的数据来源。联调过程中看到的请求、手机号等随刷新清除。
export const useSession = defineStore('session', () => {
  const modes = reactive<Record<Kind, Mode>>({ members: 'api', plots: 'mock', plans: 'mock' })
  const history = ref<Trace[]>([])
  const traceOpen = ref(false)
  for (const kind of Object.keys(modes) as Kind[]) {
    const stored = localStorage.getItem('coop-mode-' + kind)
    if (stored === 'api' || stored === 'mock') modes[kind] = stored
  }
  function switchMode(kind: Kind, mode: Mode) {
    modes[kind] = mode
    localStorage.setItem('coop-mode-' + kind, mode)
  }
  function record(entry: Trace) {
    history.value.unshift(entry)
    if (history.value.length > 15) history.value.pop()
  }
  return { modes, switchMode, traceOpen, history, record }
})
