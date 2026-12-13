<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppIcon from '@/components/icons/AppIcon.vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const user = useUserStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const error = ref('')

const features = [
  { icon: 'emp', title: '人员档案', desc: '员工、部门、工作经历一体化维护' },
  { icon: 'clazz', title: '班级运营', desc: '开班、结课与状态实时可视' },
  { icon: 'chart', title: '数据洞察', desc: '职位、性别、学历、班级人数多维统计' },
]

async function submit() {
  error.value = ''
  if (!form.username.trim() || !form.password) {
    error.value = '请输入账号和密码'
    return
  }
  loading.value = true
  try {
    await user.login({ username: form.username.trim(), password: form.password })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.replace(redirect)
  } catch (e) {
    error.value = e?.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="flex min-h-screen flex-col lg:flex-row">
    <!-- 左侧品牌面板 -->
    <section class="relative hidden flex-1 overflow-hidden bg-[#080c17] lg:block">
      <div class="aurora absolute inset-0 opacity-90" />
      <div class="grid-overlay absolute inset-0 opacity-60" />
      <div
        class="absolute inset-0"
        style="background: radial-gradient(120% 90% at 20% 0%, transparent 30%, rgba(8, 12, 23, 0.85) 78%)"
      />

      <div class="relative flex h-full flex-col justify-between px-14 py-12 text-white">
        <div class="flex items-center gap-3">
          <span
            class="flex h-11 w-11 items-center justify-center rounded-2xl text-[19px] font-bold"
            style="background: linear-gradient(135deg, #6366f1, #22d3ee); box-shadow: 0 12px 30px -10px rgba(99, 102, 241, 0.8)"
          >
            T
          </span>
          <span class="leading-tight">
            <strong class="block text-[16px] tracking-wide">TLIAS</strong>
            <span class="block text-[11.5px] text-white/55">智能学习辅助系统</span>
          </span>
        </div>

        <div class="max-w-[420px]">
          <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/5 px-3 py-1 text-[11.5px] text-white/70">
            <span class="h-1.5 w-1.5 rounded-full bg-cyan-400" />
            Teaching &amp; Learning Intelligence
          </p>
          <h1 class="text-[40px] font-semibold leading-[1.18] tracking-tight">
            教学运营<br />
            <span class="bg-gradient-to-r from-indigo-300 to-cyan-300 bg-clip-text text-transparent">一屏掌控</span>
          </h1>
          <p class="mt-5 text-[14px] leading-relaxed text-white/60">
            员工、班级与学员数据在同一处流转，实时统计与预警让每一次决策都有据可依。
          </p>

          <ul class="mt-10 space-y-3.5">
            <li v-for="item in features" :key="item.title" class="flex items-start gap-3">
              <span class="mt-0.5 flex h-8 w-8 items-center justify-center rounded-lg border border-white/10 bg-white/5">
                <AppIcon :name="item.icon" :size="16" class="text-cyan-300" :stroke-width="1.5" />
              </span>
              <span>
                <span class="block text-[13px] font-medium text-white/90">{{ item.title }}</span>
                <span class="block text-[12px] text-white/45">{{ item.desc }}</span>
              </span>
            </li>
          </ul>
        </div>

        <p class="text-[11px] text-white/30">© 2026 Tlias · 教学管理平台</p>
      </div>
    </section>

    <!-- 右侧登录表单 -->
    <section class="relative flex flex-1 items-center justify-center bg-canvas px-6 py-14">
      <div class="w-full max-w-[420px]">
        <div class="mb-8 lg:hidden">
          <span class="flex h-10 w-10 items-center justify-center rounded-xl text-[17px] font-bold text-white" style="background: linear-gradient(135deg, #6366f1, #22d3ee)">
            T
          </span>
        </div>

        <div class="card p-7 sm:p-8">
          <h2 class="text-[24px] font-semibold tracking-tight">欢迎回来</h2>
          <p class="mt-2 text-[13px] text-ink-2">使用员工账号登录 Tlias 智能学习辅助系统</p>

        <form class="mt-8 space-y-4" @submit.prevent="submit">
          <label class="block">
            <span class="mb-1.5 block text-[12.5px] font-medium text-ink-2">账号</span>
            <n-input
              v-model:value="form.username"
              size="large"
              placeholder="请输入用户名"
              :input-props="{ autocomplete: 'username' }"
            >
              <template #prefix><AppIcon name="user" :size="16" class="text-ink-3" /></template>
            </n-input>
          </label>

          <label class="block">
            <span class="mb-1.5 block text-[12.5px] font-medium text-ink-2">密码</span>
            <n-input
              v-model:value="form.password"
              type="password"
              size="large"
              show-password-on="click"
              placeholder="请输入密码"
              :input-props="{ autocomplete: 'current-password' }"
              @keyup.enter="submit"
            >
              <template #prefix><AppIcon name="shield" :size="16" class="text-ink-3" /></template>
            </n-input>
          </label>

          <transition name="hint">
            <p
              v-if="error"
              class="flex items-center gap-2 rounded-xl px-3 py-2.5 text-[12.5px]"
              style="background: rgba(244, 63, 94, 0.1); color: #e11d48"
            >
              <span class="h-1.5 w-1.5 rounded-full bg-rose-500" />
              {{ error }}
            </p>
          </transition>

          <n-button
            type="primary"
            size="large"
            block
            attr-type="submit"
            :loading="loading"
            class="!mt-6"
            style="
              background: linear-gradient(120deg, #6366f1, #22d3ee);
              box-shadow: 0 14px 28px -14px rgba(99, 102, 241, 0.75);
            "
          >
            登录系统
          </n-button>
        </form>

        <div class="mt-6 flex items-center gap-2 text-[11.5px] text-ink-3">
          <span class="h-1 w-1 rounded-full bg-[var(--text-3)]" />
          登录状态有效期 12 小时，过期后需重新登录
        </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.hint-enter-active,
.hint-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}
.hint-enter-from,
.hint-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
