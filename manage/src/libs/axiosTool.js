import Vue from 'vue'
import axios from 'axios'
// import router from '../routes';

// 上传文件方法
Vue.prototype.$uploadFile = function (url, data) {
    return axios.request({
      method: 'POST',
      url,
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }