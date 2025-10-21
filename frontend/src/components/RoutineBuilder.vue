<template>
  <section class="card builder">
    <header>
      <div>
        <h2>Diseñar rutina</h2>
        <p>
          Define objetivos, nivel y estructura semanal. Agrega ejercicios por día y guarda para asignar a la persona
          seleccionada.
        </p>
      </div>
    </header>

    <div v-if="!user" class="empty">Selecciona un usuario para crear su plan de entrenamiento.</div>

    <form v-else class="form" @submit.prevent="handleSubmit">
      <div class="grid">
        <label>
          Nombre de la rutina
          <input v-model="form.name" type="text" placeholder="Hipertrofia 12 semanas" required />
        </label>
        <label>
          Objetivo
          <input v-model="form.goal" type="text" placeholder="Hipertrofia" required />
        </label>
        <label>
          Nivel
          <select v-model="form.level">
            <option value="Principiante">Principiante</option>
            <option value="Intermedio">Intermedio</option>
            <option value="Avanzado">Avanzado</option>
          </select>
        </label>
      </div>

      <label>
        Descripción breve
        <textarea v-model="form.description" rows="3" placeholder="Indicaciones generales, calentamiento, etc."></textarea>
      </label>

      <div class="day-selector">
        <label>
          Día de entrenamiento
          <select v-model="selectedDay">
            <option disabled value="">Selecciona un día</option>
            <option
              v-for="option in dayOptions"
              :key="option.value"
              :value="option.value"
              :disabled="form.days.some((day) => day.dayOfWeek === option.value)"
            >
              {{ option.label }}
            </option>
          </select>
        </label>
        <button type="button" :disabled="!selectedDay" @click="addDay">Agregar día</button>
      </div>

      <div v-if="form.days.length" class="days-container">
        <article v-for="(day, dayIndex) in form.days" :key="day.dayOfWeek" class="day-card">
          <header>
            <h3>{{ day.label }}</h3>
            <button type="button" class="ghost" @click="removeDay(dayIndex)">Eliminar día</button>
          </header>

          <ul class="exercise-list">
            <li v-for="(exercise, exerciseIndex) in day.exercises" :key="exerciseIndex">
              <div class="exercise-grid">
                <label>
                  Ejercicio
                  <input v-model="exercise.name" type="text" placeholder="Press banca" required />
                </label>
                <label>
                  Series
                  <input v-model.number="exercise.setsCount" type="number" min="1" placeholder="4" />
                </label>
                <label>
                  Repeticiones
                  <input v-model.number="exercise.repsCount" type="number" min="1" placeholder="12" />
                </label>
                <label>
                  Descanso (seg)
                  <input v-model.number="exercise.restSeconds" type="number" min="0" placeholder="90" />
                </label>
              </div>
              <label class="notes">
                Notas
                <textarea v-model="exercise.notes" rows="2" placeholder="Priorizar técnica"></textarea>
              </label>
              <button type="button" class="ghost" @click="removeExercise(dayIndex, exerciseIndex)">
                Eliminar ejercicio
              </button>
            </li>
          </ul>

          <button type="button" class="add" @click="addExercise(dayIndex)">Agregar ejercicio</button>
        </article>
      </div>

      <footer>
        <button type="submit" :disabled="submitting || !form.days.length">
          {{ submitting ? "Guardando..." : "Guardar rutina" }}
        </button>
      </footer>
    </form>
  </section>
</template>

<script setup>
import { reactive, ref, watch } from "vue";

const props = defineProps({
  user: {
    type: Object,
    default: null
  }
});

const emit = defineEmits(["submit"]);

const dayOptions = [
  { label: "Lunes", value: "LUNES" },
  { label: "Martes", value: "MARTES" },
  { label: "Miércoles", value: "MIERCOLES" },
  { label: "Jueves", value: "JUEVES" },
  { label: "Viernes", value: "VIERNES" },
  { label: "Sábado", value: "SABADO" },
  { label: "Domingo", value: "DOMINGO" }
];

const form = reactive({
  name: "",
  goal: "",
  level: "Intermedio",
  description: "",
  days: []
});

const selectedDay = ref("");
const submitting = ref(false);

watch(
  () => props.user,
  () => {
    resetForm();
  }
);

function resetForm() {
  form.name = "";
  form.goal = "";
  form.level = "Intermedio";
  form.description = "";
  form.days = [];
  selectedDay.value = "";
}

function addDay() {
  if (!selectedDay.value) return;
  const option = dayOptions.find((item) => item.value === selectedDay.value);
  form.days.push({
    dayOfWeek: option.value,
    label: option.label,
    exercises: []
  });
  selectedDay.value = "";
}

function removeDay(dayIndex) {
  form.days.splice(dayIndex, 1);
}

function addExercise(dayIndex) {
  form.days[dayIndex].exercises.push({
    name: "",
    setsCount: null,
    repsCount: null,
    restSeconds: null,
    notes: ""
  });
}

function removeExercise(dayIndex, exerciseIndex) {
  form.days[dayIndex].exercises.splice(exerciseIndex, 1);
}

async function handleSubmit() {
  submitting.value = true;
  try {
    const payload = {
      name: form.name,
      goal: form.goal,
      level: form.level,
      description: form.description,
      userId: props.user.id,
      days: form.days.map((day) => ({
        dayOfWeek: day.dayOfWeek,
        exercises: day.exercises.map((exercise) => ({
          name: exercise.name,
          setsCount: exercise.setsCount,
          repsCount: exercise.repsCount,
          restSeconds: exercise.restSeconds,
          notes: exercise.notes
        }))
      }))
    };

    await emit("submit", payload);
    resetForm();
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.card.builder {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.grid {
  display: grid;
  gap: 1rem;
}

@media (min-width: 960px) {
  .grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

label {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-weight: 600;
}

input,
select,
textarea {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 0.65rem;
  padding: 0.6rem 0.8rem;
  font-family: inherit;
}

textarea {
  resize: vertical;
}

.day-selector {
  display: flex;
  align-items: flex-end;
  gap: 1rem;
}

.days-container {
  display: grid;
  gap: 1rem;
}

@media (min-width: 960px) {
  .days-container {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

.day-card {
  border: 1px solid rgba(37, 99, 235, 0.16);
  border-radius: 0.75rem;
  padding: 1rem;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.day-card header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exercise-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.exercise-grid {
  display: grid;
  gap: 0.75rem;
}

@media (min-width: 640px) {
  .exercise-grid {
    grid-template-columns: 2fr repeat(3, 1fr);
  }
}

.notes {
  font-weight: 600;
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
  opacity: 0.7;
  cursor: not-allowed;
}

button.ghost {
  background: transparent;
  color: #2563eb;
  border: 1px solid rgba(37, 99, 235, 0.4);
}

button.add {
  background: transparent;
  color: #0f172a;
  border: 1px dashed rgba(15, 23, 42, 0.25);
}

footer {
  display: flex;
  justify-content: flex-end;
}

.empty {
  padding: 1.5rem;
  border-radius: 0.75rem;
  background: rgba(15, 23, 42, 0.06);
  color: #475569;
}
</style>
