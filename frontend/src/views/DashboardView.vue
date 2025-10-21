<template>
  <div class="dashboard">
    <section class="sidebar">
      <UserPanel
        :users="users"
        :selected-user-id="selectedUser?.id ?? null"
        @select="handleUserSelect"
        @create="handleUserCreate"
      />
      <RoutineList
        :user-name="selectedUser?.fullName ?? ''"
        :routines="routines"
        :selected-routine-id="selectedRoutine?.id ?? null"
        @select="handleRoutineSelect"
      />
    </section>

    <section class="content">
      <RoutineBuilder :user="selectedUser" @submit="handleRoutineCreate" />
      <RoutineOverview :routine="selectedRoutine" @delete="handleRoutineDelete" />
      <MeasurementPanel
        :routine="selectedRoutine"
        :measurements="measurements"
        @create="handleMeasurementCreate"
        @delete="handleMeasurementDelete"
        @clear-history="handleMeasurementClear"
      />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { api } from "../services/api";
import UserPanel from "../components/UserPanel.vue";
import RoutineBuilder from "../components/RoutineBuilder.vue";
import RoutineOverview from "../components/RoutineOverview.vue";
import RoutineList from "../components/RoutineList.vue";
import MeasurementPanel from "../components/MeasurementPanel.vue";

const users = ref([]);
const selectedUser = ref(null);
const routines = ref([]);
const selectedRoutine = ref(null);
const measurements = ref([]);

async function loadUsers() {
  try {
    const { data } = await api.getUsers();
    users.value = data;
    if (!selectedUser.value && data.length) {
      handleUserSelect(data[0]);
    }
  } catch (error) {
    console.error(error);
    window.alert("No se pudieron cargar los usuarios. Verifica el backend.");
  }
}

async function loadRoutines(userId) {
  try {
    const { data } = await api.getRoutinesByUser(userId);
    routines.value = data;
    if (selectedRoutine.value) {
      const refreshed = data.find((routine) => routine.id === selectedRoutine.value?.id);
      selectedRoutine.value = refreshed || null;
      if (refreshed) {
        await loadMeasurements(refreshed.id);
      } else {
        measurements.value = [];
      }
    } else if (data.length) {
      selectedRoutine.value = data[0];
      await loadMeasurements(data[0].id);
    } else {
      selectedRoutine.value = null;
      measurements.value = [];
    }
  } catch (error) {
    console.error(error);
    window.alert("No se pudieron cargar las rutinas para este usuario.");
  }
}

async function loadMeasurements(routineId) {
  if (!routineId) return;
  try {
    const { data } = await api.getMeasurements(routineId);
    measurements.value = data;
  } catch (error) {
    console.error(error);
    window.alert("No se pudo cargar el historial de mediciones.");
  }
}

function handleUserSelect(user) {
  selectedUser.value = user;
  selectedRoutine.value = null;
  measurements.value = [];
  if (user) {
    loadRoutines(user.id);
  }
}

async function handleUserCreate(payload) {
  try {
    const { data } = await api.createUser(payload);
    users.value = [data, ...users.value];
    handleUserSelect(data);
  } catch (error) {
    console.error(error);
    if (error.response?.status === 409) {
      window.alert("El correo electrónico ya está registrado.");
    } else {
      window.alert("No se pudo crear el usuario.");
    }
  }
}

async function handleRoutineCreate(payload) {
  if (!selectedUser.value) return;
  try {
    const { data } = await api.createRoutine(payload);
    await loadRoutines(selectedUser.value.id);
    const created = routines.value.find((routine) => routine.id === data.id) || data;
    selectedRoutine.value = created;
    await loadMeasurements(created.id);
  } catch (error) {
    console.error(error);
    window.alert("No se pudo crear la rutina. Revisa los datos ingresados.");
  }
}

async function handleRoutineSelect(routine) {
  selectedRoutine.value = routine;
  await loadMeasurements(routine.id);
}

async function handleRoutineDelete(routineId) {
  if (!window.confirm("¿Seguro que deseas eliminar esta rutina?")) return;
  try {
    await api.deleteRoutine(routineId);
    await loadRoutines(selectedUser.value.id);
    selectedRoutine.value = null;
    measurements.value = [];
  } catch (error) {
    console.error(error);
    window.alert("No se pudo eliminar la rutina.");
  }
}

async function handleMeasurementCreate(payload) {
  if (!selectedRoutine.value) return;
  try {
    await api.createMeasurement({
      routineId: selectedRoutine.value.id,
      ...payload
    });
    await loadMeasurements(selectedRoutine.value.id);
  } catch (error) {
    console.error(error);
    window.alert("No se pudo registrar la medición.");
  }
}

async function handleMeasurementDelete(measurementId) {
  if (!selectedRoutine.value) return;
  try {
    await api.deleteMeasurement(measurementId);
    await loadMeasurements(selectedRoutine.value.id);
  } catch (error) {
    console.error(error);
    window.alert("No se pudo eliminar la medición.");
  }
}

async function handleMeasurementClear() {
  if (!selectedRoutine.value) return;
  if (!window.confirm("¿Deseas eliminar todo el historial de mediciones?")) return;
  try {
    await api.clearMeasurements(selectedRoutine.value.id);
    measurements.value = [];
  } catch (error) {
    console.error(error);
    window.alert("No se pudo limpiar el historial.");
  }
}

onMounted(() => {
  loadUsers();
});
</script>

<style scoped>
.dashboard {
  display: grid;
  gap: 1.5rem;
}

@media (min-width: 1200px) {
  .dashboard {
    grid-template-columns: 350px 1fr;
    align-items: start;
  }
}

.sidebar {
  display: grid;
  gap: 1.5rem;
}

.content {
  display: grid;
  gap: 1.5rem;
}
</style>
