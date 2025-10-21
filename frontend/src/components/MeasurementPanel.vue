<template>
  <section class="card measurements">
    <header>
      <div>
        <h2>Seguimiento físico</h2>
        <p v-if="routine">Registra peso, grasa corporal y notas para {{ routine.name }}.</p>
        <p v-else>Selecciona una rutina para comenzar a registrar progresos.</p>
      </div>
      <button
        v-if="routine && measurements.length"
        type="button"
        class="ghost"
        @click="emit('clear-history')"
      >
        Limpiar historial
      </button>
    </header>

    <form v-if="routine" class="grid" @submit.prevent="handleSubmit">
      <label>
        Fecha
        <input v-model="form.date" type="date" required />
      </label>
      <label>
        Peso (kg)
        <input v-model.number="form.weightKg" type="number" min="0" step="0.1" />
      </label>
      <label>
        % Grasa corporal
        <input v-model.number="form.bodyFat" type="number" min="0" step="0.1" />
      </label>
      <label class="notes">
        Notas
        <textarea v-model="form.notes" rows="2" placeholder="Semana 4, sentirse con energía"></textarea>
      </label>
      <button type="submit" :disabled="submitting">{{ submitting ? "Guardando" : "Registrar" }}</button>
    </form>

    <ul v-if="routine" class="history">
      <li v-for="measurement in measurements" :key="measurement.id">
        <div>
          <strong>{{ formatDate(measurement.date) }}</strong>
          <small v-if="measurement.weightKg">Peso: {{ measurement.weightKg }} kg</small>
          <small v-if="measurement.bodyFat">Grasa: {{ measurement.bodyFat }} %</small>
          <p v-if="measurement.notes">{{ measurement.notes }}</p>
        </div>
        <button type="button" class="ghost" @click="emit('delete', measurement.id)">Eliminar</button>
      </li>
      <li v-if="!measurements.length" class="empty">Aún no hay registros. Añade la primera medición.</li>
    </ul>
  </section>
</template>

<script setup>
import { reactive, ref, watch } from "vue";

const props = defineProps({
  routine: {
    type: Object,
    default: null
  },
  measurements: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(["create", "delete", "clear-history"]);

const form = reactive({
  date: new Date().toISOString().substring(0, 10),
  weightKg: null,
  bodyFat: null,
  notes: ""
});

const submitting = ref(false);

watch(
  () => props.routine,
  () => {
    form.date = new Date().toISOString().substring(0, 10);
    form.weightKg = null;
    form.bodyFat = null;
    form.notes = "";
  }
);

async function handleSubmit() {
  submitting.value = true;
  try {
    await emit("create", { ...form });
    form.notes = "";
  } finally {
    submitting.value = false;
  }
}

function formatDate(date) {
  if (!date) return "";
  return new Date(date).toLocaleDateString();
}
</script>

<style scoped>
.measurements {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
}

.grid {
  display: grid;
  gap: 1rem;
}

@media (min-width: 960px) {
  .grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
  .notes {
    grid-column: 1 / -1;
  }
}

label {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  font-weight: 600;
}

input,
textarea {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 0.65rem;
  padding: 0.6rem 0.8rem;
}

button {
  align-self: flex-start;
  background: #0f172a;
  color: #fff;
  border: none;
  border-radius: 0.65rem;
  padding: 0.6rem 1.4rem;
  cursor: pointer;
  font-weight: 600;
}

button.ghost {
  background: transparent;
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.35);
}

button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.history {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 0.75rem;
}

.history li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  padding: 0.85rem 1rem;
  border-radius: 0.75rem;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.08);
}

.history li.empty {
  justify-content: center;
  color: #475569;
}

small {
  display: block;
  color: #64748b;
}
</style>
