<template>
    <div class="flex justify-center items-center">
      <div :class="`${bg} p-3 rounded-lg mr-4`">
        <component :is="dynamicIcon" :class="`h-6 w-6 ${color}`" />
      </div>
      <div>
        <p class="text-sm text-gray-500">{{ title }}</p>
        <p class="text-2xl font-semibold mt-1">{{ value }}</p>
      </div>
    </div>
  </template>
  
  <script setup>
  import { computed } from 'vue'
  import {
    CalendarIcon,
    ClockIcon,
    CurrencyYenIcon,
    UsersIcon
  } from '@heroicons/vue/24/outline'
  
  const props = defineProps({
    title: String,
    value: String,
    icon: String,
    color: String,
    bg: String
  })
  
  const dynamicIcon = computed(() => {
    const icons = {
      calendar: CalendarIcon,
      clock: ClockIcon,
      'currency-yen': CurrencyYenIcon,
      users: UsersIcon
    }
    return icons[props.icon] || CalendarIcon
  })
  </script>
  