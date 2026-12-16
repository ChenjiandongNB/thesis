<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElDrawer } from 'element-plus'
import { History } from 'lucide-vue-next'
import { useSession } from './session'
import { request } from './http'
import { paths } from './production/api'
import { errorText } from './workspace'

defineProps<{ canTest: boolean }>()
const session = useSession()
const pageNum = ref('1')
const pageSize = ref('10')
const busy = ref(false)
const failed = ref(false)
const message = ref('')
watch([pageNum, pageSize], () => { message.value = '' })

function parameters(url: string) {
  const params = new URL(url, location.href).searchParams
  return JSON.stringify(Object.fromEntries(params), null, 2)
}

// 仅开放固定的只读查询。保留空串和原始文本，让后端决定如何处理。
async function checkPage() {
  if (busy.value) return
  const params = new URLSearchParams({ pageNum: pageNum.value, pageSize: pageSize.value })
  busy.value = true
  message.value = ''
  try {
    await request(paths.members + '?' + params)
    failed.value = false
    message.value = '查询成功，完整响应见下方记录。'
  } catch (e) {
    failed.value = true
    message.value = errorText(e, '请求失败')
  } finally { busy.value = false }
}
</script>

<template>
  <ElDrawer v-model="session.traceOpen" title="请求记录" size="min(530px, 100vw)" class="trace-drawer" destroy-on-close>
    <form v-if="canTest" class="query-lab" @submit.prevent="checkPage">
      <h3>社员分页测试</h3>
      <p>直接发送 GET 请求，查看后端校验结果。试试把每页条数改成 101。</p>
      <div>
        <label>页码<input v-model="pageNum" aria-label="测试页码" placeholder="pageNum" /></label>
        <label>每页条数<input v-model="pageSize" aria-label="测试每页条数" placeholder="pageSize" /></label>
        <button class="button primary" type="submit" :disabled="busy">{{ busy ? '查询中…' : '发送查询' }}</button>
      </div>
      <p v-if="message" role="status" :class="{ bad: failed }">{{ message }}</p>
    </form>
    <div class="trace-tip"><span>最近 15 次后端请求 · 刷新页面后清空</span>
      <button v-if="session.history.length" class="button small" @click="session.history = []">清空记录</button>
    </div>
    <div v-if="!session.history.length" class="empty-state"><History /><strong>还没有请求记录</strong>
      <p>进入社员管理，选择“后端接口”，点击查询后可在这里查看请求和返回值。本地演示不发送网络请求。</p>
    </div>
    <details v-for="(trace, i) in session.history" :key="trace.time + trace.method + trace.url + i" :open="i === 0" class="trace-entry">
      <summary><b>{{ trace.method }}</b> <span>{{ trace.url }}</span>
        <em :class="{ bad: trace.status < 200 || trace.status >= 300 }">{{ trace.status || '未连接' }}</em>
      </summary>
      <small>{{ trace.time }} · {{ trace.duration }} ms</small>
      <template v-if="trace.url.includes('?')">
        <h3>查询参数</h3><pre>{{ parameters(trace.url) }}</pre>
      </template>
      <h3 v-if="trace.body">发送的 JSON</h3><pre v-if="trace.body">{{ JSON.stringify(JSON.parse(trace.body), null, 2) }}</pre>
      <h3>后端响应</h3><pre>{{ JSON.stringify(trace.response, null, 2) }}</pre>
    </details>
  </ElDrawer>
</template>

<style scoped>
.query-lab { border: 1px solid var(--stroke); padding: 16px; border-radius: 10px; margin-bottom: 20px; background: #f5faf7; }
.query-lab h3 { font-size: 15px; }
.query-lab p { color: var(--muted); margin-top: 8px; font-size: 12px; }
.query-lab .bad { color: #b53e32; }
.query-lab > div { display: flex; align-items: end; gap: 12px; margin-top: 14px; }
.query-lab label { display: grid; gap: 6px; min-width: 0; font-size: 12px; }
.query-lab input { width: 100%; }
</style>
