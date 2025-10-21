<template>
  <section class="card overview" v-if="routine">
    <header>
      <div>
        <h2>{{ routine.name }}</h2>
        <p>
          {{ routine.goal }} · Nivel {{ routine.level }}
          <span v-if="routine.description">· {{ routine.description }}</span>
        </p>
      </div>
      <button type="button" class="ghost" @click="emit('delete', routine.id)">Eliminar rutina</button>
    </header>

    <div class="calendar" v-if="sortedDays.length">
      <article v-for="day in sortedDays" :key="day.id" class="day">
        <h3>{{ formatDay(day.dayOfWeek) }}</h3>
        <ul>
          <li v-for="exercise in day.exercises" :key="exercise.id">
            <div>
              <strong>{{ exercise.name }}</strong>
              <small v-if="exercise.setsCount || exercise.repsCount">
                {{ exercise.setsCount ? exercise.setsCount + "x" : "" }}{{ exercise.repsCount || "" }} reps
              </small>
              <small v-if="exercise.restSeconds">Descanso {{ exercise.restSeconds }}s</small>
            </div>
            <p v-if="exercise.notes">{{ exercise.notes }}</p>
          </li>
        </ul>
      </article>
    </div>
    <p v-else class="empty">Aún no se han definido ejercicios para esta rutina.</p>
  </section>
  <section v-else class="card overview empty">
    Selecciona una rutina para ver el detalle de la planificación semanal.
  </section>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  routine: {
    type: Object,
    default: null
  }
});

const emit = defineEmits(["delete"]);

const dayOrder = {
  MONDAY: 0,
  LUNES: 0,
  TUESDAY: 1,
  MARTES: 1,
  WEDNESDAY: 2,
  MIERCOLES: 2,
  THURSDAY: 3,
  JUEVES: 3,
  FRIDAY: 4,
  VIERNES: 4,
  SATURDAY: 5,
  SABADO: 5,
  SÁBADO: 5,
  SUNDAY: 6,
  DOMINGO: 6
};

const sortedDays = computed(() => {
  if (!props.routine || !props.routine.routineDays) return [];
  return [...props.routine.routineDays].sort((a, b) => {
    const indexA = dayOrder[a.dayOfWeek] ?? 7;
    const indexB = dayOrder[b.dayOfWeek] ?? 7;
    return indexA - indexB;
  });
});

function formatDay(day) {
  const map = {
    MONDAY: "Lunes",
    TUESDAY: "Martes",
    WEDNESDAY: "Miércoles",
    THURSDAY: "Jueves",
    FRIDAY: "Viernes",
    SATURDAY: "Sábado",
    SUNDAY: "Domingo",
    LUNES: "Lunes",
    MARTES: "Martes",
    MIERCOLES: "Miércoles",
    JUEVES: "Jueves",
    VIERNES: "Viernes",
    SABADO: "Sábado",
    DOMINGO: "Domingo"
  };
  return map[day] || day;
}
</script>

<style scoped>
.overview {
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

button {
  background: transparent;
  border: 1px solid rgba(239, 68, 68, 0.4);
  color: #ef4444;
  border-radius: 0.65rem;
  padding: 0.6rem 1.2rem;
  cursor: pointer;
  font-weight: 600;
}

.calendar {
  display: grid;
  gap: 1rem;
}

@media (min-width: 960px) {
  .calendar {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

.day {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 0.75rem;
  padding: 1rem;
  background: #f8fafc;
}

.day h3 {
  margin-top: 0;
  margin-bottom: 0.75rem;
  font-size: 1.1rem;
}

.day ul {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.day li {
  border-radius: 0.65rem;
  padding: 0.75rem;
  background: #fff;
  border: 1px solid rgba(37, 99, 235, 0.1);
  box-shadow: 0 10px 30px -25px rgba(37, 99, 235, 0.85);
}

strong {
  display: block;
}

small {
  display: inline-block;
  margin-right: 0.5rem;
  color: #64748b;
}

.empty {
  padding: 1.5rem;
  border-radius: 0.75rem;
  background: rgba(15, 23, 42, 0.06);
  color: #475569;
}
</style>
