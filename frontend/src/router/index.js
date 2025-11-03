import Vue from 'vue';
import VueRouter from 'vue-router';
import Overview from '@/views/Overview.vue';
import HighRisk from '@/views/HighRisk.vue';
import StatusOverview from '@/views/StatusOverview.vue';
import ProjectOverview from '@/views/ProjectOverview.vue';

Vue.use(VueRouter);

const routes = [
  {
    path: '/',
    name: 'Overview',
    component: Overview
  },
  {
    path: '/high-risk',
    name: 'HighRisk',
    component: HighRisk
  },
  {
    path: '/status',
    name: 'StatusOverview',
    component: StatusOverview
  },
  {
    path: '/projects',
    name: 'ProjectOverview',
    component: ProjectOverview
  }
];

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
});

export default router;
