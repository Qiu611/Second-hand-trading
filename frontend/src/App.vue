<template>
    <div id="app">
        <router-view></router-view>
        <CustomerService />
    </div>
</template>

<script>
import CustomerService from './components/common/CustomerService.vue';

export default {
  name: 'App',
  components: {
    CustomerService
  }
};
</script>

<style>
    html, body, #app{
        overflow: visible;
        background-color: #f6f6f6;
    }
</style>
