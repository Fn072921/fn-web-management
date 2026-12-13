<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useMessage } from 'naive-ui'
import { useQuery, useQueryClient } from '@tanstack/vue-query'
import AppIcon from '@/components/icons/AppIcon.vue'
import { deptApi } from '@/api/dept'
import { empApi } from '@/api/emp'
import { uploadApi } from '@/api/upload'
import { GENDER_OPTIONS, JOB_OPTIONS } from '@/constants/dict'
import { initials } from '@/utils/format'

const props = defineProps({
  show: { type: Boolean, default: false },
  empId: { type: Number, default: null },
})
const emit = defineEmits(['update:show', 'saved'])

const message = useMessage()
const queryClient = useQueryClient()

const visible = computed({
  get: () => props.show,
  set: (value) => emit('update:show', value),
})

const deptsQuery = useQuery({ queryKey: ['depts'], queryFn: deptApi.list })
const deptOptions = computed(() =>
  (deptsQuery.data.value || []).map((item) => ({ label: item.name, value: item.id })),
)

const loading = ref(false)
const saving = ref(false)
const errors = reactive({})

const form = reactive({
  id: null,
  username: '',
  password: '',
  name: '',
  gender: null,
  phone: '',
  job: null,
  salary: null,
  image: '',
  entryDate: null,
  deptId: null,
  exprList: [],
})

const isEdit = computed(() => Boolean(form.id))

function resetForm() {
  Object.keys(errors).forEach((key) => delete errors[key])
  Object.assign(form, {
    id: null,
    username: '',
    password: '',
    name: '',
    gender: null,
    phone: '',
    job: null,
    salary: null,
    image: '',
    entryDate: null,
    deptId: null,
    exprList: [],
  })
}

function fillForm(data) {
  Object.assign(form, {
    id: data.id ?? null,
    username: data.username ?? '',
    password: '',
    name: data.name ?? '',
    gender: data.gender ?? null,
    phone: data.phone ?? '',
    job: data.job ?? null,
    salary: data.salary ?? null,
    image: data.image ?? '',
    entryDate: data.entryDate ?? null,
    deptId: data.deptId ?? null,
    exprList: (data.exprList || [])
      .filter((item) => item && item.company)
      .map((item) => ({
        company: item.company || '',
        job: item.job || '',
        begin: item.begin || null,
        end: item.end || null,
      })),
  })
}

watch(
  () => props.show,
  async (open) => {
    if (!open) return
    resetForm()
    if (!props.empId) return
    loading.value = true
    try {
      const data = await empApi.detail(props.empId)
      fillForm(data || {})
    } catch {
      // 错误提示由请求层统一处理
    } finally {
      loading.value = false
    }
  },
)

function addExpr() {
  form.exprList.push({ company: '', job: '', begin: null, end: null })
}

function removeExpr(index) {
  form.exprList.splice(index, 1)
}

async function uploadAvatar({ file, onFinish, onError }) {
  try {
    const url = await uploadApi.upload(file.file)
    form.image = url
    onFinish()
    message.success('头像上传成功')
  } catch {
    onError()
  }
}

function validate() {
  Object.keys(errors).forEach((key) => delete errors[key])
  if (!form.username.trim()) errors.username = '请输入登录用户名'
  if (!form.name.trim()) errors.name = '请输入姓名'
  if (form.gender === null) errors.gender = '请选择性别'
  if (form.job === null) errors.job = '请选择职位'
  if (form.deptId === null) errors.deptId = '请选择所属部门'
  if (!form.entryDate) errors.entryDate = '请选择入职日期'
  if (form.phone && !/^1\d{10}$/.test(form.phone)) errors.phone = '手机号应为 11 位数字'
  const badExpr = form.exprList.some((item) => item.company && !item.begin)
  if (badExpr) errors.expr = '工作经历填写了公司名称时，需要同时选择开始时间'
  return Object.keys(errors).length === 0
}

async function submit() {
  if (!validate()) return
  saving.value = true
  const payload = {
    id: form.id ?? undefined,
    username: form.username.trim(),
    password: form.password || undefined,
    name: form.name.trim(),
    gender: form.gender,
    phone: form.phone || undefined,
    job: form.job,
    salary: form.salary ?? undefined,
    image: form.image || undefined,
    entryDate: form.entryDate,
    deptId: form.deptId,
    exprList: form.exprList
      .filter((item) => item.company.trim())
      .map((item) => ({
        company: item.company.trim(),
        job: item.job?.trim() || undefined,
        begin: item.begin || undefined,
        end: item.end || undefined,
      })),
  }

  try {
    if (isEdit.value) await empApi.update(payload)
    else await empApi.create(payload)
    message.success(isEdit.value ? '员工信息已更新' : '员工已添加')
    queryClient.invalidateQueries({ queryKey: ['emps'] })
    emit('saved')
    visible.value = false
  } catch {
    // 请求层已提示
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <n-drawer v-model:show="visible" :width="640" placement="right" :mask-closable="false">
    <n-drawer-content :title="isEdit ? '编辑员工' : '新增员工'" closable>
      <n-spin :show="loading">
        <div class="space-y-6">
          <!-- 头像 -->
          <div class="flex items-center gap-4">
            <n-upload
              :show-file-list="false"
              accept="image/*"
              :custom-request="uploadAvatar"
              class="avatar-upload-wrap"
            >
              <div class="avatar-uploader">
                <img v-if="form.image" :src="form.image" alt="头像" />
                <span v-else class="text-[16px] font-semibold text-white">{{ initials(form.name) }}</span>
                <div class="avatar-mask"><AppIcon name="upload" :size="16" /></div>
              </div>
            </n-upload>
            <div>
              <p class="text-[13px] font-medium">{{ form.name || '员工头像' }}</p>
              <p class="mt-1 text-[11.5px] text-ink-3">支持 jpg / png，单张不超过 10MB，上传后自动回填地址</p>
            </div>
          </div>

          <section>
            <p class="section-title">基本信息</p>
            <div class="mt-3 grid grid-cols-1 gap-x-4 sm:grid-cols-2">
              <n-form-item
                label="用户名"
                :feedback="errors.username"
                :validation-status="errors.username ? 'error' : undefined"
                class="!mb-1"
              >
                <n-input v-model:value="form.username" placeholder="用于登录，建议拼音" />
              </n-form-item>

              <n-form-item
                label="姓名"
                :feedback="errors.name"
                :validation-status="errors.name ? 'error' : undefined"
                class="!mb-1"
              >
                <n-input v-model:value="form.name" placeholder="真实姓名" />
              </n-form-item>

              <n-form-item
                label="性别"
                :feedback="errors.gender"
                :validation-status="errors.gender ? 'error' : undefined"
                class="!mb-1"
              >
                <n-select v-model:value="form.gender" :options="GENDER_OPTIONS" placeholder="请选择" />
              </n-form-item>

              <n-form-item
                label="手机号"
                :feedback="errors.phone"
                :validation-status="errors.phone ? 'error' : undefined"
                class="!mb-1"
              >
                <n-input v-model:value="form.phone" placeholder="11 位手机号" maxlength="11" />
              </n-form-item>

              <n-form-item
                label="职位"
                :feedback="errors.job"
                :validation-status="errors.job ? 'error' : undefined"
                class="!mb-1"
              >
                <n-select v-model:value="form.job" :options="JOB_OPTIONS" placeholder="请选择" />
              </n-form-item>

              <n-form-item label="薪资" class="!mb-1">
                <n-input-number v-model:value="form.salary" :min="0" :step="1000" placeholder="月薪（元）" class="w-full" />
              </n-form-item>

              <n-form-item
                label="所属部门"
                :feedback="errors.deptId"
                :validation-status="errors.deptId ? 'error' : undefined"
                class="!mb-1"
              >
                <n-select v-model:value="form.deptId" :options="deptOptions" placeholder="请选择" />
              </n-form-item>

              <n-form-item
                label="入职日期"
                :feedback="errors.entryDate"
                :validation-status="errors.entryDate ? 'error' : undefined"
                class="!mb-1"
              >
                <n-date-picker
                  v-model:formatted-value="form.entryDate"
                  type="date"
                  value-format="yyyy-MM-dd"
                  placeholder="选择日期"
                  class="w-full"
                  clearable
                />
              </n-form-item>

              <n-form-item v-if="isEdit" label="登录密码" class="!mb-1">
                <n-input v-model:value="form.password" type="password" placeholder="留空则不修改" show-password-on="click" />
              </n-form-item>
            </div>
            <p class="mt-1 text-[11.5px] text-ink-3">
              提示：新增员工时后端不写入密码字段，如需登录请在编辑时补填。
            </p>
          </section>

          <section>
            <div class="flex items-center justify-between">
              <p class="section-title">工作经历</p>
              <button type="button" class="row-btn" @click="addExpr">
                <AppIcon name="plus" :size="14" /> 添加一条
              </button>
            </div>

            <p v-if="!form.exprList.length" class="mt-3 rounded-xl border border-dashed px-4 py-5 text-center text-[12.5px] text-ink-3" :style="{ borderColor: 'var(--line-strong)' }">
              暂无工作经历，可点击「添加一条」补充
            </p>

            <div
              v-for="(item, index) in form.exprList"
              :key="index"
              class="card-muted mt-3 p-3"
            >
              <div class="flex items-center justify-between">
                <span class="text-[12px] text-ink-3">经历 {{ index + 1 }}</span>
                <button type="button" class="row-btn danger" @click="removeExpr(index)">
                  <AppIcon name="trash" :size="13" /> 移除
                </button>
              </div>
              <div class="mt-2 grid grid-cols-2 gap-2">
                <n-input v-model:value="item.company" placeholder="公司名称" />
                <n-input v-model:value="item.job" placeholder="担任职位" />
                <n-date-picker
                  v-model:formatted-value="item.begin"
                  type="date"
                  value-format="yyyy-MM-dd"
                  placeholder="开始时间"
                  clearable
                />
                <n-date-picker
                  v-model:formatted-value="item.end"
                  type="date"
                  value-format="yyyy-MM-dd"
                  placeholder="结束时间"
                  clearable
                />
              </div>
            </div>
            <p v-if="errors.expr" class="field-error mt-2">{{ errors.expr }}</p>
          </section>
        </div>
      </n-spin>

      <template #footer>
        <div class="flex justify-end gap-2">
          <n-button @click="visible = false">取消</n-button>
          <n-button type="primary" :loading="saving" @click="submit">保存</n-button>
        </div>
      </template>
    </n-drawer-content>
  </n-drawer>
</template>

<style scoped>
.section-title {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-2);
  letter-spacing: 0.04em;
}
.field-error {
  font-size: 11.5px;
  color: #e11d48;
}
.avatar-uploader {
  position: relative;
  display: flex;
  height: 72px;
  width: 72px;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 999px;
  background: linear-gradient(135deg, #6366f1, #22d3ee);
  cursor: pointer;
}
.avatar-uploader img {
  height: 100%;
  width: 100%;
  object-fit: cover;
}
.avatar-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(8, 12, 23, 0.55);
  color: #fff;
  opacity: 0;
  transition: opacity 0.18s ease;
}
.avatar-uploader:hover .avatar-mask {
  opacity: 1;
}
</style>
