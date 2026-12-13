import { ref, watchEffect } from 'vue'

const THEME_KEY = 'tlias-theme'
const stored = localStorage.getItem(THEME_KEY)
const prefersDark =
  typeof window !== 'undefined' && window.matchMedia('(prefers-color-scheme: dark)').matches

const isDark = ref(stored ? stored === 'dark' : prefersDark)

watchEffect(() => {
  document.documentElement.classList.toggle('dark', isDark.value)
  localStorage.setItem(THEME_KEY, isDark.value ? 'dark' : 'light')
})

export function useTheme() {
  return {
    isDark,
    toggleTheme: () => {
      isDark.value = !isDark.value
    },
  }
}
