<script setup>
import BrowseCollection from '../components/BrowseCollection.vue'
</script>
<template>
  <BrowseCollection :key="$route.params.id" :id="$route.params.id" is-shop />
</template>
