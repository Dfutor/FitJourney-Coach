<template>
  <section class="card routines">
    <header>
      <div>
        <h2>Rutinas asignadas</h2>
        <p v-if="userName">Planes creados para {{ userName }}.</p>
        <p v-else>Selecciona un usuario para visualizar sus rutinas guardadas.</p>
      </div>
    </header>

    <p v-if="!routines.length" class="empty">Aún no hay rutinas para este usuario.</p>

    <ul v-else class="routine-list">
      <li
        v-for="routine in routines"
        :key="routine.id"
        :class="{ active: routine.id === selectedRoutineId }"
        @click="emit('select', routine)"
      >
        <div class="title">
          <strong>{{ routine.name }}</strong>
          <span class="tag">{{ routine.level }}</span>
        </div>
        <p>{{ routine.goal }}</p>
        <footer>
          <span>{{ routine.routineDays?.length || 0 }} días</span>
          <span>{{ exerciseCount(routine) }} ejercicios</span>
        </footer>
      </li>
    </ul>
  </section>
</template>

<script setup>
const props = defineProps({
  userName: {
    type: String,
    default: ""
  },
  routines: {
    type: Array,
    default: () => []
  },
  selectedRoutineId: {
    type: Number,
    default: null
  }
});

const emit = defineEmits(["select"]);

function exerciseCount(routine) {
  if (!routine.routineDays) return 0;
  return routine.routineDays.reduce((acc, day) => acc + (day.exercises?.length || 0), 0);
}
</script>

<style scoped>
.routines {
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.empty {
  padding: 1.2rem;
  border-radius: 0.75rem;
  background: rgba(15, 23, 42, 0.05);
  color: #475569;
}

.routine-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 1rem;
}

.routine-list li {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 0.85rem;
  padding: 1rem;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.routine-list li:hover {
  border-color: rgba(37, 99, 235, 0.35);
  transform: translateY(-2px);
}

.routine-list li.active {
  border-color: rgba(37, 99, 235, 0.9);
  box-shadow: 0 14px 35px -25px rgba(37, 99, 235, 0.75);
  background: #fff;
}

.title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.75rem;
}

strong {
  font-size: 1.1rem;
}

.tag {
  border-radius: 999px;
  padding: 0.2rem 0.75rem;
  font-size: 0.85rem;
  background: rgba(37, 99, 235, 0.12);
  color: #1d4ed8;
  font-weight: 600;
}

footer {
  display: flex;
  gap: 1rem;
  font-size: 0.9rem;
  color: #64748b;
  font-weight: 600;
}
</style>
