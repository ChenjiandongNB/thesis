<script setup lang="ts">
defineProps<{ crop: string }>()
</script>
<template>
  <svg class="crop-icon" viewBox="0 0 48 48" aria-hidden="true">
    <g v-if="crop === '番茄'">
      <path fill="#ec6045" d="M24 15C6 8 1 32 16 39Q24 42 31 39C49 33 41 9 24 15"/>
      <path fill="#d4452f" d="M9 29q16 16 31-6c1 20-27 23-31 6"/>
      <path fill="#49834c" d="M23 14l2-7 3 1-2 6 10-2-7 5 4 5-9-4-8 5 3-6-8-2z"/>
      <ellipse fill="#ffb29a" cx="14" cy="23" rx="2.4" ry="3.6" transform="rotate(25 14 23)"/>
    </g>
    <g v-else-if="crop === '青椒'">
      <path d="M31 17Q33 9 27 8" fill="none" stroke="#3f6931" stroke-width="4" stroke-linecap="round"/>
      <path d="M6 36C24 34 13 10 31 13C50 15 30 45 6 36" fill="#57913c"/>
      <path d="M6 36C23 36 27 32 33 16C18 10 21 33 6 36" fill="#84bc40"/>
      <path d="M22 25Q25 17 28 18" fill="none" stroke="#d4ed82" stroke-width="3" stroke-linecap="round"/>
      <path d="M23 13q11-5 15 5l-5-1-3 4-2-5z" fill="#33673d"/>
    </g>
    <g v-else-if="crop === '玉米'">
      <path fill="#edac24" d="M11 35Q11 25 26 9C36 0 45 12 38 22Q29 36 11 35"/>
      <path fill="none" stroke="#ffe47a" stroke-width="2" d="M20 17l12 11m-7-17 11 12m-8-7 8-9m4 7L22 32"/>
      <path fill="#69a144" d="M14 41Q3 30 13 15l4 15Q30 20 43 22Q32 25 27 34t-13 7"/>
      <path fill="#448143" d="M10 42Q16 24 39 22Q23 26 15 43"/>
    </g>
    <g v-else>
      <path fill="#569647" d="M25 39Q5 32 6 18q6-8 12-1q9-18 17-6q14 3 5 16z"/>
      <path fill="#9acb54" d="M21 39Q8 24 15 16q5-5 8 0Q30 4 35 17Q38 29 21 39"/>
      <path fill="#6bae43" d="M18 39C21 27 29 17 40 21Q40 38 18 39"/>
      <path fill="none" stroke="#daf6ae" stroke-width="2" stroke-linecap="round" d="M16 40Q23 30 26 18m-6 16-5-11m6 12 13-9"/>
    </g>
  </svg>
</template>
