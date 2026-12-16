<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { CircleAlert, X } from 'lucide-vue-next'
import { repository } from './repository'
import type { DialogKind } from './workspace'
import { errorText, formatMoney, formatQuantity, notify, refreshWorkspace, today, workspace } from './workspace'

const props = defineProps<{ kind: DialogKind; batchId?: number }>()
const emit = defineEmits<{ close: [] }>()

const titles = {
  batch: { title: '新建生产批次', detail: '登记农产品、地块和预计采收计划。', submit: '创建批次', success: '生产批次已创建' },
  receipt: { title: '登记采收入库', detail: '本次采收数量将加入所选批次的可用库存。', submit: '确认入库', success: '采收已登记，库存已更新' },
  sale: { title: '登记销售出库', detail: '保存后将从所选批次扣减本次出库数量。', submit: '确认出库', success: '销售出库已登记，库存已更新' },
  complete: { title: '完成生产批次', detail: '确认此批次已结束采收。', submit: '确认完成', success: '生产批次已完成' },
} satisfies Record<DialogKind, { title: string; detail: string; submit: string; success: string }>

const modal = ref<HTMLDialogElement | null>(null)
const saving = ref(false)
const error = ref('')
const eligibleBatches = computed(() => workspace.batches.filter(batch => batch.status !== 'COMPLETED'))
const eligibleStock = computed(() => workspace.inventory.filter(lot => lot.availableQuantity > 0))
const form = reactive({
  productId: '' as number | '',
  batchId: (props.batchId ?? '') as number | '',
  plot: '',
  plantedOn: today(),
  expectedHarvestOn: '',
  entryDate: today(),
  quantity: '' as number | '',
  unitPrice: '' as number | '',
  operator: '',
  customer: '',
  note: '',
})

const copy = computed(() => titles[props.kind])
const batch = computed(() => workspace.batches.find(entry => entry.id === form.batchId))
const lot = computed(() => eligibleStock.value.find(entry => entry.batchId === form.batchId))
const unit = computed(() => {
  if (props.kind === 'batch') return workspace.products.find(product => product.id === form.productId)?.unit || 'kg'
  return lot.value?.unit || batch.value?.unit || 'kg'
})
const saleTotal = computed(() => {
  if (typeof form.quantity !== 'number' || typeof form.unitPrice !== 'number') return null
  if (form.quantity <= 0 || form.unitPrice <= 0) return null
  const quantityHundredths = Math.round(form.quantity * 100)
  const priceHundredths = Math.round(form.unitPrice * 100)
  return Math.round(quantityHundredths * priceHundredths / 100) / 100
})
const missingOptions = computed(() => {
  if (props.kind === 'batch' && !workspace.products.length) return '暂无可选农产品，请先确认农产品基础数据。'
  if (props.kind === 'receipt' && !eligibleBatches.value.length) return '没有可采收的批次，请先新建生产批次。'
  if (props.kind === 'sale' && !eligibleStock.value.length) return '当前没有可用库存，请先登记采收入库。'
  return ''
})

onMounted(() => modal.value?.showModal())
onBeforeUnmount(() => modal.value?.close())

function requestClose() {
  if (!saving.value) emit('close')
}

function requiredId(value: number | '') {
  if (typeof value !== 'number') throw new Error('请先选择农产品或批次。')
  return value
}

function requiredPositive(value: number | '', label: string) {
  if (typeof value !== 'number' || !Number.isFinite(value) || value <= 0) {
    throw new Error(label + '必须大于 0。')
  }
  const hundredths = value * 100
  if (Math.abs(hundredths - Math.round(hundredths)) > 1e-7) {
    throw new Error(label + '最多保留两位小数。')
  }
  return value
}

function requiredText(value: string, label: string) {
  if (!value.trim()) throw new Error('请输入' + label + '。')
  return value.trim()
}

async function saveRecord() {
  const note = form.note.trim()
  switch (props.kind) {
    case 'batch':
      if (form.expectedHarvestOn < form.plantedOn) throw new Error('预计采收日期不能早于种植日期。')
      await repository.createBatch({
        productId: requiredId(form.productId),
        plot: requiredText(form.plot, '地块'),
        plantedOn: form.plantedOn,
        expectedHarvestOn: form.expectedHarvestOn,
        plannedQuantity: requiredPositive(form.quantity, '计划产量'),
        note,
      })
      return
    case 'receipt':
      if (!batch.value) throw new Error('请先选择生产批次。')
      if (form.entryDate < batch.value.plantedOn) throw new Error('入库日期不能早于批次种植日期。')
      await repository.createReceipt({
        batchId: batch.value.id,
        quantity: requiredPositive(form.quantity, '入库数量'),
        receivedOn: form.entryDate,
        operator: requiredText(form.operator, '经办人'),
        note,
      })
      return
    case 'sale': {
      if (!lot.value) throw new Error('请先选择有可用库存的批次。')
      const quantity = requiredPositive(form.quantity, '出库数量')
      if (quantity > lot.value.availableQuantity) {
        throw new Error('库存不足，当前可用 ' + formatQuantity(lot.value.availableQuantity, lot.value.unit) + '。')
      }
      await repository.createSale({
        batchId: lot.value.batchId,
        quantity,
        unitPrice: requiredPositive(form.unitPrice, '成交单价'),
        soldOn: form.entryDate,
        customer: requiredText(form.customer, '客户名称'),
        note,
      })
      return
    }
    case 'complete':
      await repository.completeBatch(requiredId(form.batchId))
  }
}

async function submit() {
  if (saving.value) return
  saving.value = true
  error.value = ''
  try {
    await saveRecord()
    const refreshed = await refreshWorkspace()
    notify(refreshed ? copy.value.success : '已保存。列表刷新失败，可返回列表重试。')
    emit('close')
  } catch (reason) {
    error.value = errorText(reason, '保存失败，请重试。')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Teleport to="body">
    <dialog ref="modal" class="dialog" aria-labelledby="record-dialog-title" @cancel.prevent="requestClose">
      <div class="dialog-header">
        <div>
          <h2 id="record-dialog-title">{{ copy.title }}</h2>
          <p>{{ copy.detail }}</p>
        </div>
        <button class="icon-button" type="button" aria-label="关闭弹窗" :disabled="saving" @click="requestClose"><X :size="20" /></button>
      </div>

      <form class="dialog-content" @submit.prevent="submit">
        <div class="form-grid">
          <div v-if="missingOptions" class="inline-alert"><CircleAlert :size="18" /><span>{{ missingOptions }}</span></div>

          <template v-else-if="kind === 'batch'">
            <label class="form-field">
              <span>农产品</span>
              <span class="select-field">
                <select v-model="form.productId" required autofocus>
                  <option value="" disabled>选择农产品</option>
                  <option v-for="product in workspace.products" :key="product.id" :value="product.id">{{ product.name }}</option>
                </select>
              </span>
            </label>
            <label class="form-field">
              <span>地块</span>
              <input v-model="form.plot" placeholder="如 东区 3 号棚" maxlength="80" required />
            </label>
            <label class="form-field">
              <span>种植日期</span>
              <input v-model="form.plantedOn" type="date" required />
            </label>
            <label class="form-field">
              <span>预计采收日期</span>
              <input v-model="form.expectedHarvestOn" type="date" :min="form.plantedOn" required />
            </label>
            <label class="form-field wide">
              <span>计划产量（{{ unit }}）</span>
              <input v-model.number="form.quantity" type="number" min="0.01" step="0.01" placeholder="输入计划产量" required />
            </label>
          </template>

          <template v-else-if="kind === 'receipt'">
            <label class="form-field wide">
              <span>生产批次</span>
              <span class="select-field">
                <select v-model="form.batchId" required>
                  <option value="" disabled>选择生产批次</option>
                  <option v-for="entry in eligibleBatches" :key="entry.id" :value="entry.id">{{ entry.productName }} · {{ entry.batchNo }} · {{ entry.plot }}</option>
                </select>
              </span>
            </label>
            <label class="form-field">
              <span>入库数量（{{ unit }}）</span>
              <input v-model.number="form.quantity" type="number" min="0.01" step="0.01" placeholder="输入实际采收量" required />
            </label>
            <label class="form-field">
              <span>入库日期</span>
              <input v-model="form.entryDate" type="date" :min="batch?.plantedOn" required />
            </label>
            <label class="form-field wide">
              <span>经办人</span>
              <input v-model="form.operator" placeholder="输入经办人姓名" maxlength="60" required />
            </label>
          </template>

          <template v-else-if="kind === 'sale'">
            <label class="form-field wide">
              <span>库存批次</span>
              <span class="select-field">
                <select v-model="form.batchId" required>
                  <option value="" disabled>选择库存批次</option>
                  <option v-for="entry in eligibleStock" :key="entry.batchId" :value="entry.batchId">{{ entry.productName }} · {{ entry.batchNo }}</option>
                </select>
              </span>
            </label>
            <div v-if="lot" class="stock-summary"><span>当前可用库存</span><strong>{{ formatQuantity(lot.availableQuantity, lot.unit) }}</strong></div>
            <label class="form-field">
              <span>出库数量（{{ unit }}）</span>
              <input v-model.number="form.quantity" type="number" min="0.01" step="0.01" placeholder="输入出库数量" required />
            </label>
            <label class="form-field">
              <span>成交单价（元 / {{ unit }}）</span>
              <input v-model.number="form.unitPrice" type="number" min="0.01" step="0.01" placeholder="输入成交单价" required />
            </label>
            <label class="form-field">
              <span>客户名称</span>
              <input v-model="form.customer" placeholder="输入客户名称" maxlength="80" required />
            </label>
            <label class="form-field">
              <span>出库日期</span>
              <input v-model="form.entryDate" type="date" required />
            </label>
            <div v-if="saleTotal !== null" class="stock-summary"><span>本次销售金额</span><strong>{{ formatMoney(saleTotal) }}</strong></div>
          </template>

          <template v-else>
            <div class="stock-summary"><span>{{ batch?.productName }}</span><strong>{{ batch?.batchNo }}</strong></div>
            <div class="inline-alert"><CircleAlert :size="18" /><span>完成后此批次不能再登记采收入库，已有库存可以继续销售。</span></div>
          </template>

          <label v-if="kind !== 'complete' && !missingOptions" class="form-field wide">
            <span>备注 <span class="field-hint">选填</span></span>
            <textarea v-model="form.note" rows="2" maxlength="300" placeholder="记录需要补充的情况"></textarea>
          </label>

          <div v-if="error" class="inline-alert" role="alert"><CircleAlert :size="18" /><span>{{ error }}</span></div>
        </div>

        <div class="form-actions">
          <button class="button secondary" type="button" :disabled="saving" @click="requestClose">取消</button>
          <button class="button primary" type="submit" :disabled="saving || Boolean(missingOptions)">{{ saving ? '保存中…' : copy.submit }}</button>
        </div>
      </form>
    </dialog>
  </Teleport>
</template>

<style scoped>
dialog.dialog {
  padding: 0;
  margin: auto;
  color: inherit;
}
dialog::backdrop {
  background: rgb(12 28 18 / 42%);
}
</style>
