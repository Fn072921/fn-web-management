<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useDialog } from 'naive-ui'
import AppIcon from '@/components/icons/AppIcon.vue'
import CommandPalette from '@/components/CommandPalette.vue'
import { useUserStore } from '@/stores/user'
import { useTheme } from '@/composables/useTheme'
import { initials } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const dialog = useDialog()
const user = useUserStore()
const { isDark, toggleTheme } = useTheme()

const navItems = [
  { path: '/dashboard', title: '工作台', icon: 'dashboard', desc: '数据总览' },
  { path: '/depts', title: '部门管理', icon: 'dept', desc: '组织架构' },
  { path: '/emps', title: '员工管理', icon: 'emp', desc: '人员档案' },
  { path: '/clazzs', title: '班级管理', icon: 'clazz', desc: '开班计划' },
  { path: '/students', title: '学生管理', icon: 'student', desc: '学员档案' },
]

const paletteOpen = ref(false)

const current = computed(() => navItems.find((item) => item.path === route.path) || navItems[0])

const userOptions = [{ label: '退出登录', key: 'logout' }]

function handleUserSelect(key) {
  if (key !== 'logout') return
  dialog.warning({
    title: '退出登录',
    content: '确认退出当前账号？',
    positiveText: '退出',
    negativeText: '取消',
    onPositiveClick: () => {
      user.logout()
      router.push('/login')
    },
  })
}

function handleShortcut(event) {
  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    paletteOpen.value = true
  }
}

onMounted(() => window.addEventListener('keydown', handleShortcut))
onUnmounted(() => window.removeEventListener('keydown', handleShortcut))
</script>

<template>
  <div class="min-h-screen bg-canvas">
    <!-- 顶部环境光，弱化“纯色后台”的呆板感 -->
    <div class="pointer-events-none fixed right-0 top-0 h-[380px] w-[620px] opacity-70">
      <div
        class="h-full w-full"
        style="background: radial-gradient(420px 240px at 78% 0%, rgba(99, 102, 241, 0.16), transparent 70%)"
      />
    </div>

    <!-- 左侧图标导航：hover 展开 -->
    <aside class="rail">
      <a class="brand" href="/dashboard" @click.prevent="router.push('/dashboard')">
        <span class="brand-mark">T</span>
        <span class="nav-label brand-text">
          <strong class="block text-[15px] leading-tight">TLIAS</strong>
          <span class="block text-[11px] text-ink-3">智能学习辅助系统</span>
        </span>
      </a>

      <nav class="mt-4 flex flex-col gap-1.5 px-3">
        <a
          v-for="item in navItems"
          :key="item.path"
          class="nav-item"
          :class="{ 'is-active': item.path === route.path }"
          @click="router.push(item.path)"
        >
          <span class="nav-icon"><AppIcon :name="item.icon" :size="19" /></span>
          <span class="nav-label">{{ item.title }}</span>
        </a>
      </nav>

      <div class="mt-auto mb-5 flex flex-col gap-2 px-3">
        <span class="nav-label px-3 text-[11px] text-ink-3">v1.0 · Vue 3</span>
      </div>
    </aside>

    <!-- 顶栏 -->
    <header class="topbar">
      <div class="flex min-w-0 items-center gap-2.5">
        <span class="flex h-7 w-7 items-center justify-center rounded-lg" :style="{ background: 'var(--brand-soft)' }">
          <AppIcon :name="current.icon" :size="15" class="text-[var(--brand)]" />
        </span>
        <span class="text-[12.5px] text-ink-3">控制台</span>
        <AppIcon name="chevronRight" :size="14" class="text-ink-3" />
        <span class="truncate text-[14px] font-semibold">{{ current.title }}</span>
        <span class="hidden truncate text-[12px] text-ink-3 md:inline">{{ current.desc }}</span>
      </div>

      <div class="ml-auto flex items-center gap-2">
        <button type="button" class="search-pill" @click="paletteOpen = true">
          <AppIcon name="search" :size="15" class="text-ink-3" />
          <span class="hidden text-[12.5px] text-ink-3 sm:inline">快速跳转</span>
          <kbd class="kbd">⌘K</kbd>
        </button>

        <button type="button" class="icon-btn" :title="isDark ? '切换亮色' : '切换暗色'" @click="toggleTheme">
          <AppIcon :name="isDark ? 'sun' : 'moon'" :size="17" />
        </button>

        <n-dropdown :options="userOptions" trigger="click" placement="bottom-end" @select="handleUserSelect">
          <button type="button" class="user-chip">
            <span class="avatar-mini">{{ initials(user.displayName) }}</span>
            <span class="hidden text-left leading-tight sm:block">
              <span class="block text-[13px] font-medium">{{ user.displayName }}</span>
              <span class="block text-[11px] text-ink-3">管理员</span>
            </span>
            <AppIcon name="chevronDown" :size="14" class="text-ink-3" />
          </button>
        </n-dropdown>
      </div>
    </header>

    <main class="pb-14 pl-[92px] pr-6 pt-[86px] lg:pr-8">
      <div class="mx-auto w-full max-w-[1360px]">
        <router-view />
      </div>
    </main>

    <CommandPalette v-model:show="paletteOpen" :items="navItems" @select="(item) => router.push(item.path)" />
  </div>
</template>

<style scoped>
.rail {
  position: fixed;
  top: 0;
  bottom: 0;
  left: 0;
  z-index: 40;
  display: flex;
  width: 76px;
  flex-direction: column;
  overflow: hidden;
  padding-top: 18px;
  border-right: 1px solid var(--line);
  background: color-mix(in srgb, var(--surface) 82%, transparent);
  backdrop-filter: blur(18px);
  transition: width 0.32s cubic-bezier(0.32, 0.72, 0, 1);
}
.rail:hover {
  width: 212px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px 14px;
  border-bottom: 1px solid var(--line);
  text-decoration: none;
  color: var(--text);
}
.brand-mark {
  display: flex;
  height: 40px;
  width: 40px;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #6366f1, #22d3ee);
  box-shadow: 0 8px 20px -8px rgba(99, 102, 241, 0.7);
}
.brand-text {
  white-space: nowrap;
}

.nav-item {
  position: relative;
  display: flex;
  height: 44px;
  align-items: center;
  gap: 14px;
  border-radius: 12px;
  padding: 0 14px;
  color: var(--text-2);
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease;
}
.nav-item:hover {
  background: var(--brand-soft);
  color: var(--text);
}
.nav-item.is-active {
  background: var(--brand-soft);
  color: var(--brand);
}
.nav-item.is-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  height: 22px;
  width: 3px;
  transform: translateY(-50%);
  border-radius: 0 3px 3px 0;
  background: linear-gradient(180deg, var(--brand), var(--accent));
}
.nav-icon {
  display: flex;
  width: 20px;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
}
.nav-label {
  white-space: nowrap;
  font-size: 13px;
  opacity: 0;
  transform: translateX(-6px);
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.rail:hover .nav-label {
  opacity: 1;
  transform: translateX(0);
}
.nav-item .nav-label {
  font-weight: 500;
}
.nav-item.is-active .nav-label {
  font-weight: 600;
}

.topbar {
  position: fixed;
  top: 0;
  right: 0;
  left: 0;
  z-index: 30;
  display: flex;
  height: 64px;
  align-items: center;
  gap: 16px;
  padding: 0 24px 0 92px;
  border-bottom: 1px solid var(--line);
  background: color-mix(in srgb, var(--surface) 80%, transparent);
  backdrop-filter: blur(18px);
}

.search-pill {
  display: flex;
  height: 34px;
  align-items: center;
  gap: 8px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--surface-2);
  padding: 0 8px 0 10px;
  color: var(--text-2);
  transition: border-color 0.18s ease, background 0.18s ease;
}
.search-pill:hover {
  border-color: var(--line-strong);
  background: var(--surface);
}
.kbd {
  display: inline-flex;
  height: 20px;
  align-items: center;
  border-radius: 5px;
  border: 1px solid var(--line);
  background: var(--surface);
  padding: 0 5px;
  font-size: 10.5px;
  color: var(--text-3);
}

.icon-btn {
  display: flex;
  height: 34px;
  width: 34px;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  color: var(--text-2);
  transition: background 0.18s ease, color 0.18s ease;
}
.icon-btn:hover {
  background: var(--brand-soft);
  color: var(--brand);
}

.user-chip {
  display: flex;
  height: 36px;
  align-items: center;
  gap: 9px;
  border-radius: 10px;
  padding: 0 8px;
  transition: background 0.18s ease;
}
.user-chip:hover {
  background: var(--brand-soft);
}
.avatar-mini {
  display: flex;
  height: 28px;
  width: 28px;
  align-items: center;
  justify-content: center;
  border-radius: 9px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #6366f1, #22d3ee);
}
</style>
