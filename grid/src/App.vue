<template>
  <div id="grid-app">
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
  width: 100%;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC',
    'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial,
    sans-serif;
  font-size: 3.7333vw;
  background: #f5f5f5;
  -webkit-font-smoothing: antialiased;
}

#grid-app {
  width: 100%;
  min-height: 100vh;
}
</style>
