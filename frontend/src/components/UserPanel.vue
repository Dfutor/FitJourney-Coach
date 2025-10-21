<template>
  <section class="card users">
    <header>
      <div>
        <h2>Usuarios</h2>
        <p>Selecciona un atleta o registra uno nuevo para asignar rutinas personalizadas.</p>
      </div>
      <button class="ghost" type="button" @click="showForm = !showForm">
        {{ showForm ? "Cancelar" : "Nuevo usuario" }}
      </button>
    </header>

    <form v-if="showForm" class="stack" @submit.prevent="handleSubmit">
      <label>
        Nombre completo
        <input v-model="form.fullName" type="text" placeholder="María Rodríguez" required />
      </label>
      <label>
        Correo electrónico
        <input v-model="form.email" type="email" placeholder="maria@correo.com" required />
      </label>
      <button type="submit" :disabled="submitting">
        {{ submitting ? "Guardando..." : "Registrar" }}
      </button>
    </form>

    <ul class="user-list">
      <li
        v-for="user in users"
        :key="user.id"
        :class="{ active: user.id === selectedUserId }"
        @click="() => emit('select', user)"
      >
        <div>
          <strong>{{ user.fullName }}</strong>
          <small>{{ user.email }}</small>
        </div>
        <slot name="user-actions" :user="user"></slot>
      </li>
    </ul>
  </section>
</template>

<script setup>
import { reactive, ref } from "vue";

const props = defineProps({
  users: {
    type: Array,
    default: () => []
  },
  selectedUserId: {
    type: Number,
    default: null
  }
});

const emit = defineEmits(["select", "create"]);

const form = reactive({
  fullName: "",
  email: ""
});

const submitting = ref(false);
const showForm = ref(false);

async function handleSubmit() {
  if (!form.fullName || !form.email) return;
  submitting.value = true;
  try {
    await emit("create", { ...form });
    form.fullName = "";
    form.email = "";
    showForm.value = false;
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.card.users {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.stack {
  display: grid;
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 0.75rem;
  background: rgba(37, 99, 235, 0.08);
}

label {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-weight: 600;
}

input {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 0.65rem;
  padding: 0.6rem 0.8rem;
}

button {
  align-self: flex-start;
  background: #2563eb;
  color: #fff;
  border: none;
  border-radius: 0.65rem;
  padding: 0.6rem 1.4rem;
  cursor: pointer;
  font-weight: 600;
}

button:disabled {
  opacity: 0.75;
  cursor: not-allowed;
}

button.ghost {
  background: transparent;
  color: #2563eb;
  border: 1px solid rgba(37, 99, 235, 0.4);
}

.user-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 0.75rem;
}

.user-list li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.85rem 1rem;
  border-radius: 0.75rem;
  border: 1px solid transparent;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.2s ease;
}

.user-list li:hover {
  border-color: rgba(37, 99, 235, 0.35);
  transform: translateY(-2px);
}

.user-list li.active {
  border-color: rgba(37, 99, 235, 0.9);
  box-shadow: 0 12px 35px -25px rgba(37, 99, 235, 0.95);
}

strong {
  display: block;
  font-size: 1rem;
}

small {
  color: #64748b;
}
</style>
