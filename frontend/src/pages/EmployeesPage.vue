<template>
  <q-page class="q-pa-md">
    <div class="row justify-between items-center q-mb-md">
      <div class="text-h5 text-weight-bold text-secondary">Список сотрудников</div>
      <q-btn color="primary" icon="add" label="Добавить сотрудника" @click="openCreateDialog" />
    </div>

    <q-table
      :rows="employees"
      :columns="columns"
      row-key="id"
      flat
      bordered
      :loading="loading"
    >
      <template v-slot:body-cell-actions="props">
        <q-td :props="props" class="q-gutter-xs">
          <q-btn size="sm" color="info" icon="edit" round @click="openEditDialog(props.row)" />
          <q-btn size="sm" color="negative" icon="delete" round @click="deleteEmployee(props.row.id)" />
        </q-td>
      </template>
    </q-table>

    <!-- Единый диалог создания/редактирования -->
    <q-dialog v-model="showDialog" @hide="resetForm">
      <q-card style="width: 500px">
        <q-card-section>
          <div class="text-h6">
            {{ isEdit ? 'Редактирование сотрудника' : 'Новый сотрудник' }}
          </div>
        </q-card-section>

        <!-- Общая ошибка формы (например, "Validation failed") -->
        <q-banner
          v-if="generalError"
          class="bg-red-1 text-red-9 q-mx-md q-mb-sm"
          dense
          rounded
        >
          <template #avatar><q-icon name="error" /></template>
          {{ generalError }}
        </q-banner>

        <q-card-section class="q-gutter-md">
          <q-input
            v-model="form.firstName"
            label="Имя"
            outlined
            dense
            :error="!!errors.firstName"
            :error-message="errors.firstName"
            @update:model-value="clearError('firstName')"
          />

          <q-input
            v-model="form.lastName"
            label="Фамилия"
            outlined
            dense
            :error="!!errors.lastName"
            :error-message="errors.lastName"
            @update:model-value="clearError('lastName')"
          />

          <q-input
            v-model="form.middleName"
            label="Отчество"
            outlined
            dense
            :error="!!errors.middleName"
            :error-message="errors.middleName"
            @update:model-value="clearError('middleName')"
          />

          <q-input
            v-model="form.position"
            label="Должность"
            outlined
            dense
            :error="!!errors.position"
            :error-message="errors.position"
            @update:model-value="clearError('position')"
          />

          <q-input
            v-model="form.department"
            label="Отдел"
            outlined
            dense
            :error="!!errors.department"
            :error-message="errors.department"
            @update:model-value="clearError('department')"
          />
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Отмена" v-close-popup :disable="saving" />
          <q-btn
            color="primary"
            :label="isEdit ? 'Обновить' : 'Сохранить'"
            :loading="saving"
            @click="saveEmployee"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { api } from 'boot/axios'
import { useQuasar } from 'quasar'

const $q = useQuasar()

const employees = ref([])
const loading = ref(false)
const saving = ref(false)

const showDialog = ref(false)
const isEdit = ref(false)

const emptyForm = () => ({
  firstName: '',
  lastName: '',
  middleName: '',
  position: '',
  department: ''
})

const form = ref(emptyForm())

const errors = reactive({})
const generalError = ref(null)

const clearError = (field) => {
  if (errors[field]) delete errors[field]
  if (generalError.value) generalError.value = null
}

const clearAllErrors = () => {
  Object.keys(errors).forEach(k => delete errors[k])
  generalError.value = null
}

const columns = [
  { name: 'id', label: 'ID', field: 'id', align: 'left', sortable: true },
  { name: 'lastName', label: 'Фамилия', field: 'lastName', align: 'left', sortable: true },
  { name: 'firstName', label: 'Имя', field: 'firstName', align: 'left' },
  { name: 'middleName', label: 'Отчество', field: 'middleName', align: 'left' },
  { name: 'position', label: 'Должность', field: 'position', align: 'left' },
  { name: 'department', label: 'Отдел', field: 'department', align: 'left' },
  { name: 'hireDate', label: 'Дата найма', field: 'hireDate', align: 'left' },
  { name: 'actions', label: 'Действия', align: 'center' }
]

const fetchEmployees = async () => {
  loading.value = true
  try {
    const response = await api.get('/employees')
    employees.value = response.data
  } catch (error) {
    const msg = error.response?.status === 401
      ? 'Сессия истекла, войдите заново'
      : 'Ошибка загрузки данных'
    $q.notify({ color: 'negative', message: msg, icon: 'error' })
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  isEdit.value = false
  form.value = emptyForm()
  clearAllErrors()
  showDialog.value = true
}

const openEditDialog = (employee) => {
  isEdit.value = true
  form.value = { ...employee }
  clearAllErrors()
  showDialog.value = true
}

const resetForm = () => {
  form.value = emptyForm()
  clearAllErrors()
}

const saveEmployee = async () => {
  clearAllErrors()
  saving.value = true

  try {
    if (isEdit.value) {
      await api.put(`/employees/${form.value.id}`, form.value)
      $q.notify({ color: 'positive', message: 'Данные обновлены!', icon: 'check' })
    } else {
        await api.post('/employees', {
          firstName: form.value.firstName,
          lastName: form.value.lastName,
          middleName: form.value.middleName,
          position: form.value.position,
          department: form.value.department
        })
      $q.notify({ color: 'positive', message: 'Сотрудник добавлен!', icon: 'check' })
    }

    showDialog.value = false
    await fetchEmployees()
  } catch (error) {
    const data = error.response?.data

    if (data?.fields) {
      Object.assign(errors, data.fields)
    }

    if (data?.error) {
      generalError.value = data.error
      if (!data.fields) {
        $q.notify({ color: 'negative', message: data.error, icon: 'error' })
      }
    } else if (error.response?.status === 401) {
      generalError.value = 'Сессия истекла, войдите заново'
    } else if (!error.response) {
      generalError.value = 'Сервер недоступен'
    } else {
      generalError.value = 'Не удалось сохранить сотрудника'
    }

    console.error('SAVE EMPLOYEE ERROR:', error.response?.status, data)
  } finally {
    saving.value = false
  }
}

const deleteEmployee = async (id) => {
  $q.dialog({
    title: 'Подтверждение',
    message: 'Вы уверены, что хотите удалить сотрудника?',
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await api.delete(`/employees/${id}`)
      $q.notify({ color: 'positive', message: 'Сотрудник удалён', icon: 'check' })
      await fetchEmployees()
    } catch (error) {
      const msg = error.response?.data?.error || 'Ошибка удаления'
      $q.notify({ color: 'negative', message: msg, icon: 'error' })
    }
  })
}

onMounted(fetchEmployees)
</script>
