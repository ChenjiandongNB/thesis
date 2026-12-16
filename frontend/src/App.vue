<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { BookOpen, Boxes, ChevronRight, CircleCheck, ClipboardList, History, LayoutDashboard,
  MapPinned, Menu, PanelLeft, ShoppingCart, Sprout, UsersRound, Warehouse, Wheat, X } from 'lucide-vue-next'
import { ElDialog } from 'element-plus'
import RequestDrawer from './RequestDrawer.vue'
import RecordDialog from './RecordDialog.vue'
import { dataMode } from './repository'
import { dialog, notice, pageLabels, refreshWorkspace, workspace } from './workspace'
import { useSession } from './session'
import { labels } from './production/fields'
import type { Kind, Mode } from './production/types'

const session = useSession()
const route = useRoute()
const collapsed = ref(false)
const mobileOpen = ref(false)
const guide = ref(false)
const groups = [
  { title: '工作台', links: [{ name: 'dashboard', path: '/', icon: LayoutDashboard }] },
  { title: '基础管理', links: [
    { name: 'members', path: '/members', icon: UsersRound },
    { name: 'plots', path: '/plots', icon: MapPinned },
  ] },
  { title: '生产管理', links: [
    { name: 'plans', path: '/plans', icon: ClipboardList },
    { name: 'batches', path: '/batches', icon: Sprout },
    { name: 'receipts', path: '/receipts', icon: Wheat },
  ] },
  { title: '仓储销售', links: [
    { name: 'inventory', path: '/inventory', icon: Warehouse },
    { name: 'sales', path: '/sales', icon: ShoppingCart },
  ] },
] as const
const names = { ...labels, ...pageLabels }
const group = computed(() => groups.find(item => item.links.some(link => link.name === route.name)))
const currentLabel = computed(() => names[route.name as keyof typeof names] || pageLabels.dashboard)
const kind = computed(() => Object.hasOwn(labels, String(route.name)) ? route.name as Kind : null)
const mode = computed(() => kind.value ? session.modes[kind.value] : dataMode)
function changeSource(value: Mode) {
  if (kind.value) session.switchMode(kind.value, value)
}
watch(() => route.name, (name) => {
  mobileOpen.value = false
  document.title = currentLabel.value + ' · 禾田合作社'
  if (name && !kind.value && !workspace.ready) void refreshWorkspace()
}, { immediate: true })
</script>

<template>
  <div class="app-shell" :class="{ compact: collapsed, 'mobile-open': mobileOpen }" @keydown.esc="mobileOpen = false">
    <button v-if="mobileOpen" class="shade" aria-label="关闭导航" @click="mobileOpen = false"></button>
    <aside class="sidebar">
      <RouterLink class="brand" to="/" aria-label="禾田合作社首页" @click="mobileOpen = false">
        <img src="./assets/mark.svg" alt="" width="40" height="40" />
        <span class="brand-copy"><strong>禾田合作社</strong><span>产供销一体化管理</span></span>
      </RouterLink>
      <nav aria-label="主导航">
        <template v-for="section in groups" :key="section.title">
          <p class="nav-label">{{ section.title }}</p>
          <ul class="nav-list">
            <li v-for="link in section.links" :key="link.name">
              <RouterLink class="nav-link" :to="link.path" :title="names[link.name]" :aria-label="names[link.name]" @click="mobileOpen = false">
                <component :is="link.icon" :size="19" /><span>{{ names[link.name] }}</span>
              </RouterLink>
            </li>
          </ul>
        </template>
      </nav>
      <div class="sidebar-footer">
        <button class="nav-link" title="使用指南" aria-label="使用指南" @click="mobileOpen = false; guide = true"><BookOpen /><span>使用指南</span></button>
      </div>
    </aside>
    <div class="workspace">
      <header class="topbar">
        <div class="breadcrumbs">
          <button aria-label="收起或展开导航" class="plain-icon desktop-toggle" @click="collapsed = !collapsed"><PanelLeft /></button>
          <button aria-label="展开导航" class="plain-icon mobile-toggle" @click="mobileOpen = true"><Menu /></button>
          <span>{{ group?.title }}</span><ChevronRight /><strong>{{ currentLabel }}</strong>
        </div>
        <div class="topbar-meta">
          <div v-if="kind" class="mode-choice" role="group" aria-label="当前页面的数据来源">
            <button :aria-pressed="mode === 'mock'" @click="changeSource('mock')">本地演示</button>
            <button :aria-pressed="mode === 'api'" @click="changeSource('api')">后端接口</button>
          </div>
          <span v-else class="source-label"><i></i>{{ mode === 'mock' ? '本地演示' : '后端接口' }}</span>
          <button class="plain-icon show-requests" aria-label="请求记录" title="请求记录" @click="session.traceOpen = true"><History /><span>请求记录</span></button>
          <div class="profile"><span class="avatar"><Boxes /></span><span>管理工作台</span></div>
        </div>
      </header>
      <main class="content">
        <RouterView v-if="kind" :key="kind + mode" :kind="kind" :mode="mode" @demo="changeSource('mock')" />
        <template v-else>
          <div v-if="workspace.error" class="feedback error-box" role="alert">
            <div><strong>产销数据加载失败</strong><p>{{ workspace.error }}</p></div>
            <button class="button secondary small" type="button" :disabled="workspace.loading" @click="refreshWorkspace">重试</button>
          </div>
          <RouterView v-if="workspace.ready" />
          <div v-else-if="!workspace.error" class="panel empty-state" role="status">正在加载业务数据…</div>
        </template>
      </main>
    </div>
  </div>

  <RecordDialog v-if="dialog" :kind="dialog.kind" :batch-id="dialog.batchId" @close="dialog = null" />
  <RequestDrawer :can-test="kind === 'members' && mode === 'api'" />
  <ElDialog v-model="guide" title="使用指南" class="coop-editor guide" width="500px" align-center>
    <h3>从社员管理开始</h3><p>在 IDEA 启动 BackendApplication 后，切到“后端接口”。按姓名搜索，打开右上角的“请求记录”，就能对照查看查询地址和返回数据。</p>
    <h3>试排一块地的种植计划</h3><p>地块和种植计划默认使用本地演示。选北区 1 号田，试种 3 亩，再为相同日期安排 3 亩，观察 5 亩的面积限制。</p>
    <h3>数据会保存在哪里？</h3><p>本地演示保存在当前浏览器。后端接口会读写你配置的数据库。社员、地块和计划分别记住选择，计划只读取同来源地块。经营概览和产销台账单独使用{{ dataMode === 'mock' ? '本地演示' : '后端接口' }}。</p>
  </ElDialog>
  <Transition>
    <div v-if="notice" class="toast" role="status"><CircleCheck :size="20" /><span>{{ notice }}</span>
      <button class="icon-button" type="button" aria-label="关闭通知" @click="notice = ''"><X :size="17" /></button>
    </div>
  </Transition>
</template>
