<template>
  <div class="dashboard-container">
    <div class="section-title">按征收项目统计分析</div>
    <el-row :gutter="16">
      <el-col :xs="24" :md="14">
        <div class="chart-card" ref="barChart">
          <div class="chart-title">征收项目欠税金额分布</div>
          <div class="chart-container" />
        </div>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card shadow="never">
          <el-table :data="projectStats" border height="360">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="key" label="征收项目" min-width="160" />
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
        <el-form-item label="征收项目">
          <el-select v-model="selectedProjects" multiple collapse-tags filterable clearable placeholder="请选择征收项目">
            <el-option v-for="item in projectOptions" :key="item" :label="item" :value="item" />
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
import { BarChart } from 'echarts/charts';
import { GridComponent, TooltipComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import TaxArrearageTable from '@/components/TaxArrearageTable.vue';
import { fetchProjectStatistics } from '@/api';

echarts.use([BarChart, GridComponent, TooltipComponent, CanvasRenderer]);

export default {
  name: 'ProjectAnalysis',
  components: { TaxArrearageTable },
  data() {
    return {
      projectStats: [],
      selectedProjects: [],
      keyword: '',
      tableQuery: {},
      chartInstance: null
    };
  },
  computed: {
    projectOptions() {
      return this.projectStats.map(item => item.key || '未知');
    }
  },
  mounted() {
    this.loadProjectStats();
    window.addEventListener('resize', this.resizeChart);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeChart);
    if (this.chartInstance) {
      this.chartInstance.dispose();
    }
  },
  methods: {
    async loadProjectStats() {
      try {
        const response = await fetchProjectStatistics();
        if (response.success) {
          this.projectStats = response.data || [];
          this.$nextTick(this.renderChart);
        }
      } catch (error) {
        this.$message.error(error.message || '获取征收项目统计失败');
      }
    },
    renderChart() {
      const container = this.$refs.barChart && this.$refs.barChart.querySelector('.chart-container');
      if (!container) return;
      if (!this.chartInstance) {
        this.chartInstance = echarts.init(container);
      }
      const categories = this.projectStats.map(item => item.key || '未知');
      const values = this.projectStats.map(item => Number(item.totalAmount || 0));
      this.chartInstance.setOption({
        grid: {
          left: 60,
          right: 30,
          top: 20,
          bottom: 80
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: params => {
            const item = params[0];
            return `${item.name}<br/>欠税金额：${this.formatAmount(item.value)}`;
          }
        },
        xAxis: {
          type: 'category',
          axisLabel: {
            interval: 0,
            rotate: 30
          },
          data: categories
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: value => this.formatAmount(value)
          }
        },
        series: [
          {
            type: 'bar',
            data: values,
            itemStyle: {
              color: '#10b981'
            }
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
      if (this.selectedProjects.length) {
        query.budgetProjects = this.selectedProjects.join(',');
      }
      this.tableQuery = { ...query };
    },
    resetFilters() {
      this.keyword = '';
      this.selectedProjects = [];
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
