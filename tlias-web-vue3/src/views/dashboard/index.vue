<script setup>
import { computed } from 'vue'
import dayjs from 'dayjs'
import { useQuery, useQueryClient } from '@tanstack/vue-query'
import VChart from 'vue-echarts'
import { graphic } from 'echarts/core'
import { PALETTE } from '@/charts/echarts'
import AppIcon from '@/components/icons/AppIcon.vue'
import { clazzApi } from '@/api/clazz'
import { reportApi } from '@/api/report'
import { clazzStatus } from '@/constants/dict'
import { useTheme } from '@/composables/useTheme'
import { useUserStore } from '@/stores/user'

const queryClient = useQueryClient()
const { isDark } = useTheme()
const user = useUserStore()

const empJob = useQuery({ queryKey: ['report', 'empJob'], queryFn: reportApi.empJobData })
const empGender = useQuery({ queryKey: ['report', 'empGender'], queryFn: reportApi.empGenderData })
const studentCount = useQuery({
  queryKey: ['report', 'studentCount'],
  queryFn: reportApi.studentCountData,
})
const studentDegree = useQuery({
  queryKey: ['report', 'studentDegree'],
  queryFn: reportApi.studentDegreeData,
})
const clazzAll = useQuery({ queryKey: ['clazzs', 'all'], queryFn: clazzApi.all })

const ink = computed(() => ({
  strong: isDark.value ? '#E6EBF5' : '#0F172A',
  mid: isDark.value ? '#A3B0C2' : '#475569',
  soft: isDark.value ? '#6B7A90' : '#8B95A7',
  line: isDark.value ? 'rgba(255,255,255,0.08)' : 'rgba(15,23,42,0.08)',
  surface: isDark.value ? '#141D2D' : '#FFFFFF',
}))

const sum = (list) => (list || []).reduce((acc, item) => acc + Number(item.value ?? 0), 0)

const kpis = computed(() => {
  const gender = empGender.data.value || []
  const degree = studentDegree.data.value || []
  const clazzList = clazzAll.data.value || []
  const active = clazzList.filter(
    (item) => clazzStatus(item.beginDate, item.endDate) === '在读中',
  ).length

  return [
    { label: '员工总数', value: sum(gender), unit: '人', icon: 'emp', hint: '覆盖全部部门岗位' },
    { label: '学员总数', value: sum(degree), unit: '人', icon: 'student', hint: '在读与非在读合计' },
    { label: '班级总数', value: clazzList.length, unit: '个', icon: 'clazz', hint: '含未开班与已结课' },
    { label: '在读班级', value: active, unit: '个', icon: 'chart', hint: '按开课/结课日期计算' },
  ]
})

const genderTotal = computed(() => sum(empGender.data.value))
const degreeTotal = computed(() => sum(studentDegree.data.value))

const jobOption = computed(() => {
  const jobList = empJob.data.value?.jobList || []
  const dataList = empJob.data.value?.dataList || []
  return {
    grid: { left: 4, right: 12, top: 18, bottom: 4, containLabel: true },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow', shadowStyle: { color: 'rgba(99,102,241,0.08)' } },
      backgroundColor: ink.value.surface,
      borderColor: ink.value.line,
      borderWidth: 1,
      textStyle: { color: ink.value.strong, fontSize: 12 },
      extraCssText: 'border-radius:10px;box-shadow:0 12px 30px -12px rgba(15,23,42,.35);padding:8px 12px',
    },
    xAxis: {
      type: 'category',
      data: jobList,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: ink.value.mid, fontSize: 11.5, margin: 12 },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: ink.value.line, type: 'dashed' } },
      axisLabel: { color: ink.value.soft, fontSize: 11 },
    },
    series: [
      {
        name: '人数',
        type: 'bar',
        data: dataList,
        barWidth: 18,
        itemStyle: {
          borderRadius: [8, 8, 0, 0],
          color: new graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#818CF8' },
            { offset: 1, color: '#22D3EE' },
          ]),
        },
        emphasis: { itemStyle: { shadowBlur: 12, shadowColor: 'rgba(99,102,241,0.35)' } },
      },
    ],
  }
})

const clazzOption = computed(() => {
  const list = studentCount.data.value?.clazzList || []
  const data = studentCount.data.value?.dataList || []
  return {
    grid: { left: 4, right: 16, top: 8, bottom: 4, containLabel: true },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow', shadowStyle: { color: 'rgba(99,102,241,0.08)' } },
      backgroundColor: ink.value.surface,
      borderColor: ink.value.line,
      borderWidth: 1,
      textStyle: { color: ink.value.strong, fontSize: 12 },
      extraCssText: 'border-radius:10px;box-shadow:0 12px 30px -12px rgba(15,23,42,.35);padding:8px 12px',
    },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: ink.value.line, type: 'dashed' } },
      axisLabel: { color: ink.value.soft, fontSize: 11 },
    },
    yAxis: {
      type: 'category',
      data: list,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: ink.value.mid, fontSize: 11.5, margin: 10 },
    },
    series: [
      {
        name: '学员数',
        type: 'bar',
        data,
        barWidth: 14,
        itemStyle: {
          borderRadius: [0, 8, 8, 0],
          color: new graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#22D3EE' },
            { offset: 1, color: '#6366F1' },
          ]),
        },
      },
    ],
  }
})

const donutOption = (list, total) => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: ink.value.surface,
    borderColor: ink.value.line,
    borderWidth: 1,
    textStyle: { color: ink.value.strong, fontSize: 12 },
    extraCssText: 'border-radius:10px;box-shadow:0 12px 30px -12px rgba(15,23,42,.35);padding:8px 12px',
  },
  color: PALETTE,
  series: [
    {
      type: 'pie',
      radius: ['62%', '86%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderWidth: 2, borderColor: ink.value.surface, borderRadius: 6 },
      label: { show: false },
      emphasis: { scale: true, scaleSize: 6 },
      data: (list || []).map((item) => ({
        name: item.name,
        value: Number(item.value ?? 0),
      })),
    },
  ],
  graphic: total
    ? []
    : [
        {
          type: 'text',
          left: 'center',
          top: 'middle',
          style: { text: '暂无数据', fill: ink.value.soft, fontSize: 12 },
        },
      ],
})

const genderOption = computed(() => donutOption(empGender.data.value, genderTotal.value))
const degreeOption = computed(() => donutOption(studentDegree.data.value, degreeTotal.value))

const genderLegend = computed(() => {
  const list = empGender.data.value || []
  return list.map((item, index) => ({
    label: item.name,
    value: Number(item.value ?? 0),
    color: PALETTE[index % PALETTE.length],
    percent: genderTotal.value ? Math.round((Number(item.value) / genderTotal.value) * 100) : 0,
  }))
})

const degreeLegend = computed(() => {
  const list = studentDegree.data.value || []
  return list.map((item, index) => ({
    label: item.name,
    value: Number(item.value ?? 0),
    color: PALETTE[index % PALETTE.length],
    percent: degreeTotal.value ? Math.round((Number(item.value) / degreeTotal.value) * 100) : 0,
  }))
})

const greeting = computed(() => {
  const hour = dayjs().hour()
  if (hour < 6) return '凌晨好'
  if (hour < 11) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const today = computed(() => {
  const weekday = '日一二三四五六'[dayjs().day()]
  return `${dayjs().format('YYYY年M月D日')} · 周${weekday}`
})

const refreshing = computed(
  () =>
    empJob.isFetching.value ||
    empGender.isFetching.value ||
    studentCount.isFetching.value ||
    studentDegree.isFetching.value ||
    clazzAll.isFetching.value,
)

const anyPending = computed(
  () =>
    empJob.isPending.value ||
    empGender.isPending.value ||
    studentCount.isPending.value ||
    studentDegree.isPending.value ||
    clazzAll.isPending.value,
)

function refresh() {
  queryClient.invalidateQueries({ queryKey: ['report'] })
  queryClient.invalidateQueries({ queryKey: ['clazzs'] })
}
</script>

<template>
  <div>
    <header class="flex flex-wrap items-end justify-between gap-4">
      <div>
        <p class="flex items-center gap-2 text-[12px] text-ink-3">
          <span class="h-1.5 w-1.5 rounded-full bg-emerald-400" />
          {{ today }}
        </p>
        <h1 class="mt-2 text-[27px] font-semibold leading-tight tracking-tight">
          {{ greeting }}，<span class="text-gradient">{{ user.displayName }}</span>
        </h1>
        <p class="mt-2 text-[13px] text-ink-2">这是当前教学运营的整体概况，数据实时取自后端统计接口。</p>
      </div>

      <button type="button" class="icon-action" :class="{ spinning: refreshing }" @click="refresh">
        <AppIcon name="refresh" :size="15" />
        刷新数据
      </button>
    </header>

    <!-- KPI -->
    <section class="mt-6 grid grid-cols-2 gap-4 lg:grid-cols-4">
      <div v-for="(item, index) in kpis" :key="item.label" class="card kpi">
        <div class="flex items-start justify-between">
          <span class="kpi-icon">
            <AppIcon :name="item.icon" :size="17" />
          </span>
          <span class="text-[11px] text-ink-3">0{{ index + 1 }}</span>
        </div>
        <p class="mt-5 text-[12px] font-medium text-ink-2">{{ item.label }}</p>
        <div class="mt-1 flex items-baseline gap-1.5">
          <n-skeleton v-if="anyPending" text width="72px" />
          <span v-else class="num text-[30px] font-semibold leading-none tracking-tight">{{ item.value }}</span>
          <span class="text-[12px] text-ink-3">{{ item.unit }}</span>
        </div>
        <p class="mt-3 text-[11.5px] text-ink-3">{{ item.hint }}</p>
      </div>
    </section>

    <!-- 图表：bento 网格 -->
    <section class="mt-5 grid grid-cols-1 gap-5 lg:grid-cols-3">
      <div class="card p-5 lg:col-span-2">
        <div class="flex items-start justify-between">
          <div>
            <h2 class="text-[15px] font-semibold">员工职位分布</h2>
            <p class="mt-1 text-[12px] text-ink-3">按岗位统计在职员工人数</p>
          </div>
          <span class="pill pill-brand">职位</span>
        </div>
        <n-skeleton v-if="empJob.isPending.value" class="mt-6" height="260px" />
        <div v-else class="mt-4 h-[260px] w-full">
          <VChart :option="jobOption" autoresize style="height: 100%; width: 100%" />
        </div>
      </div>

      <div class="card p-5">
        <div class="flex items-start justify-between">
          <div>
            <h2 class="text-[15px] font-semibold">员工性别比例</h2>
            <p class="mt-1 text-[12px] text-ink-3">男女员工构成</p>
          </div>
        </div>
        <div class="relative mt-4 h-[200px]">
          <n-skeleton v-if="empGender.isPending.value" height="200px" />
          <template v-else>
            <VChart :option="genderOption" autoresize style="height: 100%; width: 100%" />
            <div class="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
              <span class="num text-[20px] font-semibold leading-none">{{ genderTotal }}</span>
              <span class="mt-1 text-[11px] text-ink-3">总人数</span>
            </div>
          </template>
        </div>
        <ul class="mt-4 space-y-2.5">
          <li v-for="item in genderLegend" :key="item.label" class="flex items-center gap-2 text-[12px]">
            <span class="h-2 w-2 rounded-full" :style="{ background: item.color }" />
            <span class="text-ink-2">{{ item.label }}</span>
            <span class="ml-auto num text-ink-3">{{ item.value }} 人 · {{ item.percent }}%</span>
          </li>
        </ul>
      </div>

      <div class="card p-5 lg:col-span-2">
        <div class="flex items-start justify-between">
          <div>
            <h2 class="text-[15px] font-semibold">各班学员人数</h2>
            <p class="mt-1 text-[12px] text-ink-3">按班级统计已报名学员数量</p>
          </div>
          <span class="pill pill-cyan">班级</span>
        </div>
        <n-skeleton v-if="studentCount.isPending.value" class="mt-6" height="240px" />
        <div v-else class="mt-3 h-[240px] w-full">
          <VChart :option="clazzOption" autoresize style="height: 100%; width: 100%" />
        </div>
      </div>

      <div class="card p-5">
        <div class="flex items-start justify-between">
          <div>
            <h2 class="text-[15px] font-semibold">学员学历构成</h2>
            <p class="mt-1 text-[12px] text-ink-3">最高学历分布</p>
          </div>
        </div>
        <div class="relative mt-4 h-[200px]">
          <n-skeleton v-if="studentDegree.isPending.value" height="200px" />
          <template v-else>
            <VChart :option="degreeOption" autoresize style="height: 100%; width: 100%" />
            <div class="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
              <span class="num text-[20px] font-semibold leading-none">{{ degreeTotal }}</span>
              <span class="mt-1 text-[11px] text-ink-3">学员</span>
            </div>
          </template>
        </div>
        <ul class="mt-4 space-y-2.5">
          <li v-for="item in degreeLegend" :key="item.label" class="flex items-center gap-2 text-[12px]">
            <span class="h-2 w-2 rounded-full" :style="{ background: item.color }" />
            <span class="text-ink-2">{{ item.label }}</span>
            <span class="ml-auto num text-ink-3">{{ item.value }} 人 · {{ item.percent }}%</span>
          </li>
        </ul>
      </div>
    </section>
  </div>
</template>

<style scoped>
.kpi {
  position: relative;
  overflow: hidden;
  padding: 18px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.kpi:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}
.kpi-icon {
  display: flex;
  height: 34px;
  width: 34px;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  color: var(--brand);
  background: var(--brand-soft);
}
.icon-action {
  display: inline-flex;
  height: 36px;
  align-items: center;
  gap: 7px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--surface);
  padding: 0 13px;
  font-size: 12.5px;
  color: var(--text-2);
  transition: border-color 0.18s ease, color 0.18s ease;
}
.icon-action:hover {
  border-color: var(--line-strong);
  color: var(--brand);
}
.spinning svg {
  animation: spin 0.9s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
