import Vue from 'vue';
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';
import axios from 'axios';
import App from './App.vue';
import router from './router';

Vue.config.productionTip = false;

Vue.use(ElementUI);

axios.defaults.baseURL = process.env.VUE_APP_API_BASE_URL || '/api';
axios.interceptors.response.use(
  response => response,
  error => {
    const message = (error.response && error.response.data && error.response.data.message) || error.message;
    Vue.prototype.$message.error(message || '请求失败');
    return Promise.reject(error);
  }
);

Vue.prototype.$http = axios;

new Vue({
  router,
  render: h => h(App)
}).$mount('#app');
