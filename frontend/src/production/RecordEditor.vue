<script setup lang="ts">
import { computed, ref } from 'vue'
import { ElDialog } from 'element-plus'
import { AlertTriangle, CircleAlert, Pencil } from 'lucide-vue-next'
import { errorText, notify } from '../workspace'
import { getRecord, saveRecord, deleteRecord } from './api'
import { forms, nouns, payload, formValues, planStates, rowCode, rowName } from './fields'
import type { Kind, Mode, Plot, Row } from './types'

const props = defineProps<{
  kind: Kind; mode: Mode; action: 'create' | 'edit' | 'detail' | 'delete'
  row: Row | null; plots: Plot[]
}>()
const emit = defineEmits<{ close: []; saved: [created: boolean] }>()
const opened = ref(true)
const action = ref(props.action)
const original = ref(props.row)
const values = ref(formValues(props.kind, props.row))
const busy = ref(false)
const loading = ref(false)
const failed = ref(false)
const error = ref('')
const noun = nouns[props.kind]
const remove = { members: '退社', plots: '删除地块', plans: '取消计划' }[props.kind]
const title = computed(() => ({ create: '新增' + noun, edit: '编辑' + noun, detail: noun + '详情', delete: '确认' + remove })[action.value])
const selectedPlot = computed(() => props.plots.find(plot => plot.id === Number(values.value.plotId)))
const requiresPlot = computed(() => props.kind === 'plans' && !selectedPlot.value)

async function loadDetail() {
  if (!props.row || action.value === 'delete') return
  loading.value = true
  failed.value = false
  error.value = ''
  try {
    original.value = await getRecord(props.kind, props.mode, props.row.id)
    values.value = formValues(props.kind, original.value)
    if (action.value === 'edit' && props.kind === 'plans' && original.value.status >= 2) action.value = 'detail'
  } catch (e) {
    failed.value = true
    error.value = errorText(e, '读取详情失败')
  } finally { loading.value = false }
}
void loadDetail()

async function submit() {
  if (busy.value || failed.value || loading.value) return
  busy.value = true
  error.value = ''
  try {
    if (action.value === 'delete' && original.value) {
      await deleteRecord(props.kind, props.mode, original.value.id)
      notify(remove + '成功')
    } else {
      const body = payload(props.kind, values.value, original.value)
      if (requiresPlot.value) throw new Error('请选择有效地块')
      if (selectedPlot.value && Number(values.value.plannedAreaMu) > selectedPlot.value.areaMu) {
        throw new Error('计划面积不能超过地块总面积 ' + selectedPlot.value.areaMu + ' 亩')
      }
      await saveRecord(props.kind, props.mode, original.value?.id ?? null, body)
      notify(noun + (original.value ? '已更新' : '已添加'))
    }
    opened.value = false
    emit('saved', action.value === 'create')
  } catch (e) {
    error.value = errorText(e, '保存失败，请重试')
  } finally { busy.value = false }
}
</script>

<template>
  <ElDialog v-model="opened" :title="title" :width="action === 'delete' ? '420px' : '580px'"
    align-center append-to-body class="coop-editor" :close-on-click-modal="false"
    :show-close="!busy" :close-on-press-escape="!busy" @closed="emit('close')">
    <p class="edit-origin">{{ mode === 'api' ? '后端接口' : '本地演示' }}{{ original ? '　·　ID ' + original.id : '' }}</p>
    <div v-if="loading" class="empty-state">正在读取详情…</div>
    <div v-else-if="failed" class="empty-state">
      <p role="alert">{{ error }}</p><button class="button" @click="loadDetail">重新加载</button>
    </div>
    <template v-else-if="action === 'detail' && original">
      <dl class="detail-list">
        <div v-for="f in forms[kind]" :key="f.key" :class="{ wide: f.wide }">
          <dt>{{ f.label }}</dt>
          <dd v-if="f.type === 'plot'">{{ selectedPlot?.plotName || ('plotId' in original && original.plotName) || '地块 ID ' + values.plotId }}</dd>
          <dd v-else-if="f.type === 'status'">{{ planStates[original.status] }}</dd>
          <dd v-else>{{ values[f.key] || '—' }}</dd>
        </div>
        <div v-if="original.createTime"><dt>创建时间</dt><dd>{{ original.createTime.replace('T', ' ').slice(0, 19) }}</dd></div>
        <div v-if="original.updateTime"><dt>修改时间</dt><dd>{{ original.updateTime.replace('T', ' ').slice(0, 19) }}</dd></div>
      </dl>
      <div class="form-actions">
        <button class="button" @click="opened = false">关闭</button>
        <button v-if="kind !== 'plans' || original.status < 2" class="button primary" @click="action = 'edit'"><Pencil />编辑</button>
      </div>
    </template>
    <form v-else @submit.prevent="submit">
      <div v-if="action === 'delete' && original" class="remove-confirm">
        <AlertTriangle :size="24" />
        <div><b>{{ rowName(original) }}（{{ rowCode(original) }}）</b>
          <p v-if="kind === 'members'">退社后不再显示在社员列表，历史记录和社员编号保留。</p>
          <p v-else-if="kind === 'plots'">删除后无法再为此地块安排种植计划。</p>
          <p v-else>取消后将释放计划面积，保留历史记录。此操作无法撤销。</p>
        </div>
      </div>
      <div v-else class="form-grid">
        <template v-for="(f, index) in forms[kind]" :key="f.key">
          <label v-if="f.type !== 'status' || original" class="form-field" :class="{ wide: f.wide }">
            <span>{{ f.label }} <i v-if="f.required" aria-hidden="true">*</i></span>
            <select v-if="f.type === 'plot'" v-model="values[f.key]" required>
              <option disabled value="">请选择地块</option>
              <option v-for="plot in plots" :key="plot.id" :value="String(plot.id)">{{ plot.plotName }} · {{ plot.areaMu }} 亩 · {{ plot.plotNo }}</option>
            </select>
            <select v-else-if="f.type === 'status'" v-model="values[f.key]">
              <option v-for="(state, i) in planStates.slice(0, 3)" :key="state" :value="String(i)">{{ state }}</option>
            </select>
            <textarea v-else-if="f.type === 'textarea'" v-model="values[f.key]" :maxlength="f.max" rows="3" placeholder="选填"></textarea>
            <input v-else v-model="values[f.key]" :type="f.type || 'text'" :maxlength="f.max" :required="f.required"
              :disabled="!!original && index === 0" :step="f.key === 'age' ? 1 : f.type === 'number' ? '0.01' : undefined"
              :placeholder="f.hint || (f.required ? '请输入' + f.label : '选填')" />
          </label>
        </template>
        <div v-if="values.status === '2'" class="inline-alert">完成后该计划将释放面积，无法再次编辑。</div>
        <div v-if="kind === 'plans' && !plots.length" class="inline-alert">暂无可用地块，请先在同一数据来源下添加地块。</div>
      </div>
      <div v-if="error" class="inline-alert" role="alert"><CircleAlert :size="16" /> {{ error }}</div>
      <div class="form-actions">
        <button class="button" type="button" :disabled="busy" @click="opened = false">{{ action === 'delete' ? '返回' : '取消' }}</button>
        <button class="button" :class="action === 'delete' ? 'danger' : 'primary'" :disabled="busy" type="submit">
          {{ busy ? '提交中…' : action === 'delete' ? '确认' + remove : '保存' }}
        </button>
      </div>
    </form>
  </ElDialog>
</template>
