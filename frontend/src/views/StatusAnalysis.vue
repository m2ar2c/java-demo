<template>
  <div class="dashboard-container">
    <div class="section-title">按纳税人状态统计分析</div>
    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <div class="chart-card" ref="pieChart">
          <div class="chart-title">状态占比</div>
          <div class="chart-container" />
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="never">
          <el-table :data="statusStats" border height="360">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="key" label="纳税人状态" min-width="140" />
            <el-table-column prop="count" label="纳税人数量" min-width="120">
              <template slot-scope="scope">{{ formatNumber(scope.row.count) }}</template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="欠税金额" min-width="160">
              <template slot-scope="scope">{{ formatAmount(scope.row.totalAmount) }}</template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比" min-width="120">
              <template slot-scope="scope">{{ (scope.row.percentage * 100).toFixed(2) }}%</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true">
        <el-form-item label="关键字">
          <el-input v-model="keyword" placeholder="纳税人名称/识别号" clearable />
        </el-form-item>
        <el-form-item label="纳税人状态">
          <el-select v-model="selectedStatuses" multiple collapse-tags clearable placeholder="请选择状态">
            <el-option v-for="item in statusOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="applyFilters">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="section-title">详细信息</div>
    <tax-arrearage-table :query-params="tableQuery" />
  </div>
</template>

<script>
import * as echarts from 'echarts/core';
import { PieChart } from 'echarts/charts';
import { LegendComponent, TooltipComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import TaxArrearageTable from '@/components/TaxArrearageTable.vue';
import { fetchStatusStatistics } from '@/api';

echarts.use([PieChart, LegendComponent, TooltipComponent, CanvasRenderer]);

export default {
  name: 'StatusAnalysis',
  components: { TaxArrearageTable },
  data() {
    return {
      statusStats: [],
      selectedStatuses: [],
      keyword: '',
      tableQuery: {},
      chartInstance: null
    };
  },
  computed: {
    statusOptions() {
      return this.statusStats.map(item => item.key || '未知');
    }
  },
  mounted() {
    this.loadStatusStats();
    window.addEventListener('resize', this.resizeChart);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeChart);
    if (this.chartInstance) {
      this.chartInstance.dispose();
    }
  },
  methods: {
    async loadStatusStats() {
      try {
        const response = await fetchStatusStatistics();
        if (response.success) {
          this.statusStats = response.data || [];
          this.$nextTick(this.renderChart);
        }
      } catch (error) {
        this.$message.error(error.message || '获取状态统计失败');
      }
    },
    renderChart() {
      const container = this.$refs.pieChart && this.$refs.pieChart.querySelector('.chart-container');
      if (!container) return;
      if (!this.chartInstance) {
        this.chartInstance = echarts.init(container);
      }
      const data = this.statusStats.map(item => ({
        name: item.key || '未知',
        value: Number(item.totalAmount || 0)
      }));
      this.chartInstance.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{b}<br/>欠税金额：{c} 元<br/>占比：{d}%'
        },
        legend: {
          orient: 'vertical',
          right: 10,
          top: 20,
          bottom: 20
        },
        series: [
          {
            type: 'pie',
            radius: ['45%', '70%'],
            center: ['40%', '50%'],
            data
          }
        ]
      });
    },
    resizeChart() {
      if (this.chartInstance) {
        this.chartInstance.resize();
      }
    },
    applyFilters() {
      const query = {};
      if (this.keyword) {
        query.keyword = this.keyword;
      }
      if (this.selectedStatuses.length) {
        query.taxpayerStatuses = this.selectedStatuses.join(',');
      }
      this.tableQuery = { ...query };
    },
    resetFilters() {
      this.keyword = '';
      this.selectedStatuses = [];
      this.applyFilters();
    },
    formatAmount(value) {
      const number = Number(value);
      if (Number.isNaN(number)) {
        return '-';
      }
      return number.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    },
    formatNumber(value) {
      const number = Number(value);
      if (Number.isNaN(number)) {
        return '-';
      }
      return number.toLocaleString();
    }
  }
};
</script>

<style scoped>
.filter-card {
  margin: 24px 0;
}

.chart-card {
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
}

.chart-container {
  width: 100%;
  height: 360px;
}
</style>
