<template>
  <div class="dashboard-container">
    <div class="section-title">累计欠税超过100万元纳税人统计</div>
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :xs="24" :sm="12" :md="8">
        <stats-card title="符合条件纳税人数量" :value="formatNumber(summary.taxpayerCount)" />
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <stats-card title="欠税总金额" :value="formatAmount(summary.totalArrearageAmount)" sub-value="单位：元" />
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <stats-card title="平均欠税金额" :value="formatAmount(averageAmount)" sub-value="单位：元" />
      </el-col>
    </el-row>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters">
        <el-form-item label="关键字">
          <el-input v-model="filters.keyword" placeholder="纳税人名称/识别号" clearable />
        </el-form-item>
        <el-form-item label="最大欠税金额">
          <el-input-number v-model="filters.maxAmount" :controls="false" :min="1000000" :step="50000" placeholder="单位：元" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="section-title">欠税金额TOP10柱状图</div>
    <div class="chart-card" ref="chart">
      <div class="chart-container" />
    </div>

    <div class="section-title">详细信息</div>
    <tax-arrearage-table :query-params="tableQuery" />
  </div>
</template>

<script>
import * as echarts from 'echarts/core';
import { BarChart } from 'echarts/charts';
import { GridComponent, TooltipComponent, TitleComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import StatsCard from '@/components/StatsCard.vue';
import TaxArrearageTable from '@/components/TaxArrearageTable.vue';
import { fetchOverMillionSummary, fetchTaxArrearages } from '@/api';

echarts.use([BarChart, GridComponent, TooltipComponent, TitleComponent, CanvasRenderer]);

export default {
  name: 'OverMillionDetail',
  components: {
    StatsCard,
    TaxArrearageTable
  },
  data() {
    return {
      summary: {
        taxpayerCount: 0,
        totalArrearageAmount: 0
      },
      filters: {
        keyword: '',
        maxAmount: null
      },
      tableQuery: {
        minPayableTaxAmount: 1000000
      },
      chartInstance: null,
      chartData: []
    };
  },
  computed: {
    averageAmount() {
      if (!this.summary.taxpayerCount) {
        return 0;
      }
      return (Number(this.summary.totalArrearageAmount) || 0) / this.summary.taxpayerCount;
    }
  },
  mounted() {
    this.loadSummary();
    this.loadChartData();
    window.addEventListener('resize', this.resizeChart);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeChart);
    if (this.chartInstance) {
      this.chartInstance.dispose();
    }
  },
  methods: {
    async loadSummary() {
      try {
        const response = await fetchOverMillionSummary();
        if (response.success) {
          this.summary = response.data || this.summary;
        }
      } catch (error) {
        this.$message.error(error.message || '获取统计数据失败');
      }
    },
    async loadChartData() {
      try {
        const params = {
          page: 1,
          size: 10,
          sortField: 'payableTaxAmount',
          sortOrder: 'desc',
          minPayableTaxAmount: 1000000
        };
        if (this.filters.keyword) {
          params.keyword = this.filters.keyword;
        }
        if (this.filters.maxAmount) {
          params.maxPayableTaxAmount = this.filters.maxAmount;
        }
        const response = await fetchTaxArrearages(params);
        if (response.success) {
          const records = (response.data && response.data.records) || [];
          this.chartData = records;
          this.$nextTick(this.renderChart);
        }
      } catch (error) {
        this.$message.error(error.message || '获取图表数据失败');
      }
    },
    renderChart() {
      const container = this.$refs.chart && this.$refs.chart.querySelector('.chart-container');
      if (!container) return;
      if (!this.chartInstance) {
        this.chartInstance = echarts.init(container);
      }
      const categories = this.chartData.map(item => item.taxpayerName || '未知').reverse();
      const values = this.chartData.map(item => Number(item.payableTaxAmount || 0)).reverse();
      this.chartInstance.setOption({
        grid: {
          left: 60,
          right: 40,
          top: 20,
          bottom: 40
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
          type: 'value',
          axisLabel: {
            formatter: value => this.formatAmount(value)
          }
        },
        yAxis: {
          type: 'category',
          data: categories
        },
        series: [
          {
            type: 'bar',
            data: values,
            itemStyle: {
              color: '#f59e0b'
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
    handleSearch() {
      const query = {
        minPayableTaxAmount: 1000000
      };
      if (this.filters.keyword) {
        query.keyword = this.filters.keyword;
      }
      if (this.filters.maxAmount) {
        query.maxPayableTaxAmount = this.filters.maxAmount;
      }
      this.tableQuery = { ...query };
      this.loadChartData();
    },
    handleReset() {
      this.filters.keyword = '';
      this.filters.maxAmount = null;
      this.handleSearch();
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
  margin-bottom: 24px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 24px;
}

.chart-container {
  width: 100%;
  height: 360px;
}
</style>
