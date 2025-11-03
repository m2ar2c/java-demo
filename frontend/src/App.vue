<template>
  <el-container style="min-height: 100vh;">
    <el-header class="app-header">
      <div class="header-left">
        <span class="logo">税费欠缴分析看板</span>
        <el-menu :default-active="activeMenu" mode="horizontal" router background-color="transparent" text-color="#fff" active-text-color="#ffd04b">
          <el-menu-item index="/">总览</el-menu-item>
          <el-menu-item index="/over-million">超100万欠税</el-menu-item>
          <el-menu-item index="/status">纳税人状态分析</el-menu-item>
          <el-menu-item index="/project">征收项目分析</el-menu-item>
        </el-menu>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script>
export default {
  name: 'App',
  computed: {
    activeMenu() {
      return this.$route.path;
    }
  }
};
</script>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  padding: 0 24px;
  background: linear-gradient(90deg, #1f6feb 0%, #1d4ed8 100%);
  color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  width: 100%;
}

.logo {
  font-size: 20px;
  font-weight: 600;
  margin-right: 32px;
}

.el-menu {
  background-color: transparent;
  border-bottom: none;
  flex: 1;
}
</style>
