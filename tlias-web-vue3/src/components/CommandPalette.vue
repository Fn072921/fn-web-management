<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import AppIcon from '@/components/icons/AppIcon.vue'

const props = defineProps({
  show: { type: Boolean, default: false },
  items: { type: Array, default: () => [] },
})
const emit = defineEmits(['update:show', 'select'])

const keyword = ref('')
const activeIndex = ref(0)
const inputRef = ref(null)

const filtered = computed(() => {
  const key = keyword.value.trim().toLowerCase()
  if (!key) return props.items
  return props.items.filter(
    (item) =>
      item.title.toLowerCase().includes(key) ||
      (item.desc || '').toLowerCase().includes(key) ||
      (item.path || '').toLowerCase().includes(key),
  )
})

watch(
  () => props.show,
  async (visible) => {
    if (visible) {
      keyword.value = ''
      activeIndex.value = 0
      await nextTick()
      inputRef.value?.focus()
    }
  },
)

watch(filtered, () => {
  activeIndex.value = 0
})

const close = () => emit('update:show', false)

function choose(item) {
  if (!item) return
  emit('select', item)
  close()
}

function onKeydown(event) {
  if (event.key === 'Escape') {
    close()
    return
  }
  if (event.key === 'ArrowDown') {
    event.preventDefault()
    activeIndex.value = Math.min(activeIndex.value + 1, filtered.value.length - 1)
  }
  if (event.key === 'ArrowUp') {
    event.preventDefault()
    activeIndex.value = Math.max(activeIndex.value - 1, 0)
  }
  if (event.key === 'Enter') {
    event.preventDefault()
    choose(filtered.value[activeIndex.value])
  }
}
</script>

<template>
  <Teleport to="body">
    <transition name="fade">
      <div
        v-if="show"
        class="fixed inset-0 z-[70] flex items-start justify-center bg-slate-950/35 pt-[16vh] backdrop-blur-[3px]"
        @click.self="close"
      >
        <div class="card w-[560px] max-w-[92vw] overflow-hidden p-0 shadow-2xl" @keydown="onKeydown">
          <div class="flex items-center gap-3 border-b px-4 py-3" :style="{ borderColor: 'var(--line)' }">
            <AppIcon name="search" :size="17" class="text-ink-3" />
            <input
              ref="inputRef"
              v-model="keyword"
              placeholder="搜索页面，例如「员工」「班级」…"
              class="h-8 w-full bg-transparent text-[14px] outline-none placeholder:text-[var(--text-3)]"
            />
            <kbd class="rounded-md border px-1.5 py-0.5 text-[11px] text-ink-3" :style="{ borderColor: 'var(--line)' }">
              ESC
            </kbd>
          </div>

          <div class="max-h-[320px] overflow-auto p-2">
            <p v-if="!filtered.length" class="px-3 py-8 text-center text-[13px] text-ink-3">
              没有匹配的页面
            </p>
            <button
              v-for="(item, index) in filtered"
              :key="item.path"
              type="button"
              class="flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-left transition"
              :style="{
                background: index === activeIndex ? 'var(--brand-soft)' : 'transparent',
              }"
              @mouseenter="activeIndex = index"
              @click="choose(item)"
            >
              <span
                class="flex h-8 w-8 items-center justify-center rounded-lg"
                :style="{ background: 'var(--surface-2)', color: 'var(--brand)' }"
              >
                <AppIcon :name="item.icon" :size="16" />
              </span>
              <span class="min-w-0">
                <span class="block text-[13.5px] font-medium">{{ item.title }}</span>
                <span class="block text-[12px] text-ink-3">{{ item.desc }}</span>
              </span>
              <span class="ml-auto text-[11px] text-ink-3">{{ item.path }}</span>
            </button>
          </div>
        </div>
      </div>
    </transition>
  </Teleport>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.16s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
