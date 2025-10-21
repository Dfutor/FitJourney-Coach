<template>
  <div class="shell">
    <header class="hero">
      <div>
        <h1>FitJourney Coach</h1>
        <p>Planificación inteligente de entrenamiento y progreso físico 100% basada en datos.</p>
      </div>
      <div class="badge">Universidad · Proyecto Docker Full-stack</div>
    </header>
    <main class="layout">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
</script>

<style scoped>
.shell {
  display: grid;
  gap: 2.5rem;
  width: 100%;
  max-width: 1200px;
}

.hero {
  background: linear-gradient(120deg, rgba(37, 99, 235, 0.95), rgba(14, 116, 144, 0.9));
  color: #fff;
  padding: 2.5rem;
  border-radius: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  box-shadow: 0 25px 65px -35px rgba(15, 23, 42, 0.65);
}

.hero h1 {
  margin: 0;
  font-size: clamp(2.4rem, 4vw, 3.4rem);
  letter-spacing: -0.02em;
}

.hero p {
  margin: 0;
  font-size: 1.15rem;
  max-width: 620px;
  line-height: 1.6;
}

.badge {
  align-self: flex-start;
  padding: 0.4rem 1rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.2);
  font-weight: 600;
  font-size: 0.9rem;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.layout {
  display: flex;
  flex-direction: column;
}
</style>
