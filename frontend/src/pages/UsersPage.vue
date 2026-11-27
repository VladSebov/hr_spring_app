<template>
  <q-page class="q-pa-md">
    <div class="row justify-between items-center q-mb-md">
      <div class="text-h4">Управление пользователями</div>
      <q-btn color="primary" label="Добавить пользователя" @click="openDialog()" />
    </div>

    <q-table :rows="users" :columns="columns" row-key="id" :loading="loading">
      <template v-slot:body-cell-actions="props">
        <q-td :props="props">
          <q-btn icon="edit" flat color="blue" @click="openDialog(props.row)" />
          <q-btn icon="delete" flat color="red" @click="deleteUser(props.row.id)" />
        </q-td>
      </template>
    </q-table>

    <q-dialog v-model="showDialog" @hide="resetForm">
      <q-card style="width: 450px">
        <q-card-section>
          <div class="text-h6">
            {{ isEdit ? 'Редактирование' : 'Новый пользователь' }}
          </div>
        </q-card-section>

        <!-- Общая ошибка формы (например, "Username already exists") -->
        <q-banner
          v-if="generalError"
          class="bg-red-1 text-red-9 q-mx-md q-mb-sm"
          dense
          rounded
        >
          <template #avatar>
            <q-icon name="error" />
          </template>
          {{ generalError }}
        </q-banner>

        <q-card-section class="q-gutter-md">
          <q-input
            v-model="form.username"
            label="Логин"
            outlined
            dense
            :error="!!errors.username"
            :error-message="errors.username"
            @update:model-value="clearError('username')"
          />

          <q-input
            v-model="form.password"
            label="Пароль"
            type="password"
            outlined
            dense
            :error="!!errors.password"
            :error-message="errors.password"
            :hint="isEdit ? 'Оставьте пустым, чтобы не менять' : ''"
            @update:model-value="clearError('password')"
          />

          <q-select
            v-model="form.role"
            :options="['ADMIN', 'USER']"
            label="Роль"
            outlined
            dense
            :error="!!errors.role"
            :error-message="errors.role"
            @update:model-value="clearError('role')"
          />
        </q-card-section>

        <q-card-actions align="right">
          <q-btn label="Отмена" v-close-popup flat :disable="saving" />
          <q-btn
            label="Сохранить"
            color="primary"
            :loading="saving"
            @click="saveUser"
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

const users = ref([])
const loading = ref(false)
const saving = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)

const emptyForm = () => ({ username: '', password: '', role: 'USER' })
const form = ref(emptyForm())

const errors = reactive({})        // { username: "...", password: "...", role: "..." }
const generalError = ref(null)     // общая ошибка (без fields)

const clearError = (field) => {
  if (errors[field]) delete errors[field]
  if (generalError.value) generalError.value = null
}

const clearAllErrors = () => {
  Object.keys(errors).forEach(k => delete errors[k])
  generalError.value = null
}

const columns = [
  { name: 'username', label: 'Логин', field: 'username', align: 'left' },
  { name: 'role', label: 'Роль', field: 'role', align: 'left' },
  { name: 'actions', label: 'Действия', field: 'actions' }
]

const loadUsers = async () => {
  loading.value = true
  try {
    const response = await api.get('/users')
    users.value = response.data
  } catch (error) {
    const msg = error.response?.status === 403
      ? 'Нет прав на просмотр пользователей (нужна роль ADMIN)'
      : 'Не удалось загрузить пользователей'
    $q.notify({ color: 'negative', message: msg, icon: 'error' })
  } finally {
    loading.value = false
  }
}

const openDialog = (user = null) => {
  clearAllErrors()
  isEdit.value = !!user
  form.value = user
    ? { id: user.id, username: user.username, password: '', role: user.role }
    : emptyForm()
  showDialog.value = true
}

const resetForm = () => {
  form.value = emptyForm()
  clearAllErrors()
}

const saveUser = async () => {
  clearAllErrors()
  saving.value = true

  try {
    if (isEdit.value) {
      await api.put(`/users/${form.value.id}`, {
        username: form.value.username,
        password: form.value.password || null,   // пустой пароль → null (см. примечание ниже)
        role: form.value.role
      })
      $q.notify({ color: 'positive', message: 'Пользователь обновлён', icon: 'check' })
    } else {
      await api.post('/users', {
        username: form.value.username,
        password: form.value.password,
        role: form.value.role
      })
      $q.notify({ color: 'positive', message: 'Пользователь создан', icon: 'check' })
    }

    showDialog.value = false
    await loadUsers()
  } catch (error) {
    const data = error.response?.data

    if (data?.fields) {
      Object.assign(errors, data.fields)
    }

    // 2. Общая ошибка — в баннер сверху
    if (data?.error) {
      generalError.value = data.error
      // notify только если НЕТ полевых ошибок
      if (!data.fields) {
        $q.notify({ color: 'negative', message: data.error, icon: 'error' })
      }
    } else if (error.response?.status === 403) {
      generalError.value = 'Недостаточно прав (нужна роль ADMIN)'
    } else if (error.response?.status === 401) {
      generalError.value = 'Сессия истекла, войдите заново'
    } else if (!error.response) {
      generalError.value = 'Сервер недоступен'
    } else {
      generalError.value = 'Не удалось сохранить пользователя'
    }

    console.error('SAVE USER ERROR:', error.response?.status, data)
  } finally {
    saving.value = false
  }
}

const deleteUser = async (id) => {
  $q.dialog({
    title: 'Подтверждение',
    message: 'Удалить пользователя?',
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await api.delete(`/users/${id}`)
      $q.notify({ color: 'positive', message: 'Пользователь удалён', icon: 'check' })
      await loadUsers()
    } catch (error) {
      const msg = error.response?.data?.error || 'Не удалось удалить пользователя'
      $q.notify({ color: 'negative', message: msg, icon: 'error' })
    }
  })
}

onMounted(loadUsers)
</script>
