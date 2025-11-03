<template>
  <div id="app">
    <el-container class="layout">
      <el-header height="64px" class="layout__header">
        <div class="layout__brand">税费欠缴分析看板</div>
        <el-menu mode="horizontal" :default-active="$route.path" router>
          <el-menu-item index="/">总览</el-menu-item>
          <el-menu-item index="/high-risk">高风险纳税人</el-menu-item>
          <el-menu-item index="/status">纳税人状态</el-menu-item>
          <el-menu-item index="/projects">征收项目</el-menu-item>
        </el-menu>
      </el-header>
      <el-main class="layout__main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.layout__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #001529;
  color: #fff;
  padding: 0 24px;
}

.layout__brand {
  font-size: 20px;
  font-weight: 600;
}

.layout__header .el-menu {
  background: transparent;
  border-bottom: none;
}

.layout__header .el-menu-item {
  color: rgba(255, 255, 255, 0.85);
}

.layout__header .el-menu-item.is-active,
.layout__header .el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.layout__main {
  padding: 24px;
}
</style>
