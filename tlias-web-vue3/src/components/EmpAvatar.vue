<script setup>
import { computed, ref, watch } from 'vue'
import { initials } from '@/utils/format'

const props = defineProps({
  name: { type: String, default: '' },
  image: { type: String, default: '' },
  size: { type: Number, default: 36 },
})

const failed = ref(false)
watch(
  () => props.image,
  () => {
    failed.value = false
  },
)

const canShow = computed(() => Boolean(props.image) && !failed.value)
</script>

<template>
  <img
    v-if="canShow"
    :src="image"
    :style="{ width: `${size}px`, height: `${size}px` }"
    class="rounded-full object-cover ring-1 ring-[var(--line)]"
    alt=""
    @error="failed = true"
  />
  <span
    v-else
    class="avatar-chip"
    :style="{ width: `${size}px`, height: `${size}px`, fontSize: `${Math.max(11, size / 3)}px` }"
  >
    {{ initials(name) }}
  </span>
</template>
