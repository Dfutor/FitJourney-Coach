import axios from "axios";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080",
  headers: {
    "Content-Type": "application/json"
  }
});

export const api = {
  // Users
  getUsers() {
    return apiClient.get("/api/users");
  },
  createUser(payload) {
    return apiClient.post("/api/users", payload);
  },
  deleteUser(userId) {
    return apiClient.delete(`/api/users/${userId}`);
  },

  // Routines
  getRoutines() {
    return apiClient.get("/api/routines");
  },
  getRoutinesByUser(userId) {
    return apiClient.get(`/api/routines/by-user/${userId}`);
  },
  createRoutine(payload) {
    return apiClient.post("/api/routines", payload);
  },
  updateRoutine(routineId, payload) {
    return apiClient.put(`/api/routines/${routineId}`, payload);
  },
  deleteRoutine(routineId) {
    return apiClient.delete(`/api/routines/${routineId}`);
  },

  // Measurements
  createMeasurement(payload) {
    return apiClient.post("/api/measurements", payload);
  },
  getMeasurements(routineId) {
    return apiClient.get(`/api/measurements/by-routine/${routineId}`);
  },
  deleteMeasurement(measurementId) {
    return apiClient.delete(`/api/measurements/${measurementId}`);
  },
  clearMeasurements(routineId) {
    return apiClient.delete(`/api/measurements/by-routine/${routineId}`);
  }
};

export default apiClient;
