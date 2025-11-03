<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="8" :lg="6">
        <stats-card
          title="纳税人总数"
          :value="formatNumber(overview.totalTaxpayers)"
          @click="gotoDetail('/')"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :md="8" :lg="6">
        <stats-card
          title="累计欠税金额"
          :value="formatAmount(overview.totalArrearageAmount)"
          sub-value="单位：元"
          @click="gotoDetail('/')"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :md="8" :lg="6">
        <stats-card
          title="欠税超100万纳税人"
          :value="formatNumber(overview.overMillionTaxpayers)"
          :sub-value="`总欠税金额：${formatAmount(overview.overMillionArrearageAmount)}`"
          @click="gotoDetail('/over-million')"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :md="8" :lg="6">
        <stats-card
          title="高风险纳税人状态"
          :value="statusSummary"
          sub-value="点击查看详情"
          @click="gotoDetail('/status')"
        />
      </el-col>
    </el-row>

    <div class="section-title">统计图表</div>
    <el-row :gutter="20">
      <el-col :xs="24" :md="12">
        <div class="chart-card" ref="statusChart">
          <div class="chart-title">纳税人状态分布</div>
          <div class="chart-container" />
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="chart-card" ref="projectChart">
          <div class="chart-title">征收项目欠税金额Top10</div>
          <div class="chart-container" />
        </div>
      </el-col>
    </el-row>

    <div class="section-title flex-between">
      <span>欠税金额Top10纳税人</span>
      <el-button type="text" @click="gotoDetail('/over-million')">查看更多</el-button>
    </div>
    <el-table :data="overview.topTaxpayers" border style="width: 100%;" height="400">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="taxpayerName" label="纳税人名称" min-width="200" />
      <el-table-column prop="taxpayerStatus" label="纳税人状态" min-width="140" />
      <el-table-column prop="payableTaxAmount" label="欠税金额" min-width="160">
        <template slot-scope="scope">
          {{ formatAmount(scope.row.payableTaxAmount) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import * as echarts from 'echarts/core';
import { PieChart, BarChart } from 'echarts/charts';
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import StatsCard from '@/components/StatsCard.vue';
import { fetchOverview } from '@/api';

echarts.use([PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer]);

export default {
  name: 'Overview',
  components: { StatsCard },
  data() {
    return {
      overview: {
        totalTaxpayers: 0,
        totalArrearageAmount: 0,
        overMillionTaxpayers: 0,
        overMillionArrearageAmount: 0,
        statusStatistics: [],
        projectStatistics: [],
        topTaxpayers: []
      },
      statusChartInstance: null,
      projectChartInstance: null
    };
  },
  computed: {
    statusSummary() {
      if (!this.overview.statusStatistics.length) {
        return '-';
      }
      const top = this.overview.statusStatistics[0];
      return `${top.key}：${this.formatNumber(top.count)}人`;
    }
  },
  mounted() {
    this.loadOverview();
    window.addEventListener('resize', this.resizeCharts);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts);
    if (this.statusChartInstance) {
      this.statusChartInstance.dispose();
    }
    if (this.projectChartInstance) {
      this.projectChartInstance.dispose();
    }
  },
  methods: {
    async loadOverview() {
      try {
        const response = await fetchOverview();
        if (response.success) {
          this.overview = response.data || this.overview;
          this.$nextTick(() => {
            this.renderStatusChart();
            this.renderProjectChart();
          });
        } else {
          this.$message.error(response.message || '获取统计信息失败');
        }
      } catch (error) {
        this.$message.error(error.message || '请求失败');
      }
    },
    renderStatusChart() {
      const container = this.$refs.statusChart && this.$refs.statusChart.querySelector('.chart-container');
      if (!container) return;
      if (!this.statusChartInstance) {
        this.statusChartInstance = echarts.init(container);
      }
      const data = (this.overview.statusStatistics || []).map(item => ({
        name: item.key || '未知',
        value: item.totalAmount
      }));
      this.statusChartInstance.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{b}<br/>金额：{c} 元<br/>占比：{d}%'
        },
        legend: {
          type: 'scroll',
          orient: 'vertical',
          right: 20,
          top: 20,
          bottom: 20
        },
        series: [
          {
            name: '状态分布',
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['40%', '50%'],
            data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      });
    },
    renderProjectChart() {
      const container = this.$refs.projectChart && this.$refs.projectChart.querySelector('.chart-container');
      if (!container) return;
      if (!this.projectChartInstance) {
        this.projectChartInstance = echarts.init(container);
      }
      const stats = this.overview.projectStatistics || [];
      const categories = stats.map(item => item.key || '未知').reverse();
      const values = stats.map(item => Number(item.totalAmount || 0)).reverse();
      this.projectChartInstance.setOption({
        grid: {
          left: 20,
          right: 20,
          top: 30,
          bottom: 20,
          containLabel: true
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
              color: '#1f6feb'
            }
          }
        ]
      });
    },
    resizeCharts() {
      if (this.statusChartInstance) {
        this.statusChartInstance.resize();
      }
      if (this.projectChartInstance) {
        this.projectChartInstance.resize();
      }
    },
    formatAmount(value) {
      if (value === null || value === undefined) {
        return '-';
      }
      const number = Number(value);
      if (Number.isNaN(number)) {
        return value;
      }
      return number.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    },
    formatNumber(value) {
      if (value === null || value === undefined) {
        return '-';
      }
      const number = Number(value);
      if (Number.isNaN(number)) {
        return value;
      }
      return number.toLocaleString();
    },
    gotoDetail(path) {
      this.$router.push(path);
    }
  }
};
</script>

<style scoped>
.chart-card {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.chart-container {
  flex: 1;
  width: 100%;
  min-height: 320px;
}
</style>
