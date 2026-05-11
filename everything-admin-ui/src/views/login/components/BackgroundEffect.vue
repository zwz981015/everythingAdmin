<template>
  <div class="background-effect">
    <div class="bg-gradient"></div>
    <div class="bg-gradient bg-gradient-2"></div>
    <div class="bg-gradient bg-gradient-3"></div>
    <div class="particles">
      <div v-for="i in 6" :key="i" class="particle" :style="getParticleStyle(i)"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
const getParticleStyle = (i: number) => {
  const styles = [
    { left: '10%', top: '20%', animationDelay: '0s', size: '100px' },
    { left: '80%', top: '10%', animationDelay: '2s', size: '150px' },
    { left: '60%', top: '70%', animationDelay: '4s', size: '120px' },
    { left: '20%', top: '80%', animationDelay: '1s', size: '80px' },
    { left: '90%', top: '50%', animationDelay: '3s', size: '100px' },
    { left: '40%', top: '40%', animationDelay: '5s', size: '130px' }
  ]
  return styles[i - 1]
}
</script>

<style scoped>
.background-effect {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  filter: blur(80px);
  opacity: 0.15;
  animation: float 20s ease-in-out infinite;
}

.bg-gradient-2 {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  opacity: 0.1;
  animation: float 25s ease-in-out infinite reverse;
  animation-delay: -5s;
}

.bg-gradient-3 {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  opacity: 0.08;
  animation: float 30s ease-in-out infinite;
  animation-delay: -10s;
}

.particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.particle {
  position: absolute;
  border-radius: 50%;
  background: rgba(64, 158, 255, 0.1);
  animation: float-particle 15s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
  }
  25% {
    transform: translate(50px, 50px) rotate(90deg);
  }
  50% {
    transform: translate(0, 100px) rotate(180deg);
  }
  75% {
    transform: translate(-50px, 50px) rotate(270deg);
  }
}

@keyframes float-particle {
  0%, 100% {
    transform: translateY(0) scale(1);
    opacity: 0.5;
  }
  50% {
    transform: translateY(-30px) scale(1.1);
    opacity: 0.8;
  }
}
</style>
