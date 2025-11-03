import axios from 'axios';

const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE || '/api',
  timeout: 15000
});

service.interceptors.response.use(
  response => response.data,
  error => {
    const message = (error.response && error.response.data && error.response.data.message) || error.message || '请求失败';
    return Promise.reject(new Error(message));
  }
);

export function fetchOverview() {
  return service.get('/dashboard/overview');
}

export function fetchOverMillionSummary() {
  return service.get('/analytics/over-million/summary');
}

export function fetchStatusStatistics() {
  return service.get('/analytics/status');
}

export function fetchProjectStatistics() {
  return service.get('/analytics/project');
}

export function fetchTaxArrearages(params) {
  return service.get('/tax-arrearages', { params });
}

export default service;
