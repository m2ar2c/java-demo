<template>
  <div class="high-risk">
    <el-card shadow="never" class="high-risk__card">
      <div slot="header" class="high-risk__header">
        <span>高风险纳税人统计分析</span>
      </div>
      <el-form :inline="true" class="high-risk__filter" label-width="120px">
        <el-form-item label="欠税金额下限 (元)">
          <el-input-number
            v-model="threshold"
            :step="50000"
            :min="0"
            :max="1000000000"
            :controls-position="'right'"
            :precision="0"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="resetThreshold">重置</el-button>
        </el-form-item>
      </el-form>

      <el-alert
        class="high-risk__summary"
        type="info"
        :closable="false"
        :title="`共有 ${list.length} 位纳税人欠税金额超过 ${formatCurrency(threshold)} 元，总欠税金额 ${formatCurrency(totalArrearage)} 元`"
      />

      <el-table
        :data="list"
        v-loading="loading"
        stripe
        border
        highlight-current-row
        style="width: 100%;"
      >
        <el-table-column type="index" width="60" label="#" align="center" />
        <el-table-column prop="taxpayerName" label="纳税人名称" min-width="220" show-overflow-tooltip />
        <el-table-column prop="taxpayerId" label="纳税人识别号" min-width="200" show-overflow-tooltip />
        <el-table-column prop="taxpayerStatus" label="纳税人状态" width="150" />
        <el-table-column prop="recordCount" label="欠税记录数" width="120" align="center" />
        <el-table-column prop="totalArrearage" label="累计欠税金额" width="180">
          <template slot-scope="scope">
            {{ formatCurrency(scope.row.totalArrearage) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'HighRisk',
  data() {
    return {
      threshold: 1000000,
      loading: false,
      list: []
    };
  },
  computed: {
    totalArrearage() {
      return this.list.reduce((acc, cur) => acc + Number(cur.totalArrearage || 0), 0);
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const { data } = await this.$http.get('/dashboard/high-risk', {
          params: { threshold: this.threshold }
        });
        this.list = Array.isArray(data) ? data : [];
      } finally {
        this.loading = false;
      }
    },
    resetThreshold() {
      this.threshold = 1000000;
      this.fetchData();
    },
    formatCurrency(value) {
      const numberValue = Number(value || 0);
      return numberValue.toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      });
    }
  }
};
</script>

<style scoped>
.high-risk__card {
  background: #fff;
}

.high-risk__header {
  font-size: 18px;
  font-weight: 600;
}

.high-risk__filter {
  margin-bottom: 12px;
}

.high-risk__summary {
  margin-bottom: 12px;
}
</style>
