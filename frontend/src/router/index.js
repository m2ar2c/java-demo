import Vue from 'vue';
import VueRouter from 'vue-router';

const Overview = () => import(/* webpackChunkName: "overview" */ '../views/Overview.vue');
const OverMillionDetail = () => import(/* webpackChunkName: "over-million" */ '../views/OverMillionDetail.vue');
const StatusAnalysis = () => import(/* webpackChunkName: "status" */ '../views/StatusAnalysis.vue');
const ProjectAnalysis = () => import(/* webpackChunkName: "project" */ '../views/ProjectAnalysis.vue');

Vue.use(VueRouter);

const router = new VueRouter({
  mode: 'history',
  routes: [
    {
      path: '/',
      name: 'Overview',
      component: Overview
    },
    {
      path: '/over-million',
      name: 'OverMillionDetail',
      component: OverMillionDetail
    },
    {
      path: '/status',
      name: 'StatusAnalysis',
      component: StatusAnalysis
    },
    {
      path: '/project',
      name: 'ProjectAnalysis',
      component: ProjectAnalysis
    },
    {
      path: '*',
      redirect: '/'
    }
  ]
});

export default router;
