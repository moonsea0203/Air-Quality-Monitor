<template>
  <div id="app-container">
    <router-view />
  </div>
</template>

<script>
import axios from 'axios'

axios.defaults.baseURL = 'http://localhost:9090/api/'

export default {
  name: 'App',
  provide() {
    return {
      axios
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  font-size: 14px;
  color: #333;
  background-color: #f5f5f5;
  -webkit-font-smoothing: antialiased;
}

#app {
  height: 100%;
}

#app-container {
  height: 100%;
  max-width: 480px;
  margin: 0 auto;
  background-color: #fff;
  position: relative;
}
</style>
