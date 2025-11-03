<template>
  <el-card :body-style="{ padding: '20px' }" class="stats-card" shadow="hover" @click="$emit('click')">
    <div class="card-title">{{ title }}</div>
    <div class="card-value">{{ value }}</div>
    <div class="card-sub-value" v-if="subValue">{{ subValue }}</div>
    <slot />
  </el-card>
</template>

<script>
export default {
  name: 'StatsCard',
  props: {
    title: {
      type: String,
      required: true
    },
    value: {
      type: [String, Number],
      required: true
    },
    subValue: {
      type: [String, Number],
      default: ''
    }
  }
};
</script>

<style scoped>
.stats-card {
  cursor: pointer;
  border-radius: 16px;
  background: linear-gradient(180deg, rgba(31, 111, 235, 0.12) 0%, #fff 100%);
  border: 1px solid rgba(31, 111, 235, 0.2);
  transition: all 0.3s;
}

.card-title {
  font-size: 16px;
  color: #606266;
}

.card-value {
  font-size: 32px;
  font-weight: 700;
  color: #1f6feb;
  margin: 12px 0 4px;
}

.card-sub-value {
  font-size: 14px;
  color: #909399;
}
</style>
