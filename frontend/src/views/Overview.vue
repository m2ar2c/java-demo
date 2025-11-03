<template>
  <div class="overview">
    <el-row :gutter="20" class="overview__summary">
      <el-col :md="12" :sm="24" :xs="24">
        <el-card shadow="never" class="overview__summary-card">
          <div class="overview__summary-title">累计欠税金额</div>
          <div class="overview__summary-value">
            {{ formatCurrency(overviewStats.totalArrearage) }}
            <span class="overview__summary-unit">元</span>
          </div>
        </el-card>
      </el-col>
      <el-col :md="12" :sm="24" :xs="24">
        <el-card shadow="never" class="overview__summary-card">
          <div class="overview__summary-title">纳税人数量</div>
          <div class="overview__summary-value">
            {{ formatInteger(overviewStats.taxpayerCount) }}
            <span class="overview__summary-unit">家纳税人</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="overview__cards">
      <el-col :md="8" :sm="12" :xs="24" v-for="card in cards" :key="card.key">
        <el-card
          class="overview__card clickable"
          shadow="hover"
          @click.native="handleCardClick(card)"
        >
          <div class="overview__card-title">{{ card.title }}</div>
          <div class="overview__card-value">
            <span>{{ displayValue(card) }}</span>
            <span v-if="card.unit" class="overview__card-unit">{{ card.unit }}</span>
          </div>
          <div class="overview__card-extra" v-if="card.description">{{ card.description }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="overview__content">
      <el-col :lg="12" :md="24">
        <el-card shadow="never" class="overview__panel">
          <div slot="header" class="overview__panel-header">
            <span>高风险纳税人排行（TOP 5）</span>
            <el-button type="text" @click="$router.push('/high-risk')">查看更多</el-button>
          </div>
          <el-table :data="highRiskPreview" stripe border height="360">
            <el-table-column prop="taxpayerName" label="纳税人名称" min-width="220" show-overflow-tooltip />
            <el-table-column prop="taxpayerStatus" label="状态" width="120" />
            <el-table-column prop="totalArrearage" label="累计欠税金额" width="160">
              <template slot-scope="scope">
                {{ formatCurrency(scope.row.totalArrearage) }}
              </template>
            </el-table-column>
            <el-table-column prop="recordCount" label="欠税记录数" width="120" align="center" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :lg="12" :md="24">
        <el-card shadow="never" class="overview__panel">
          <div slot="header" class="overview__panel-header">
            <span>纳税人状态概览</span>
            <el-button type="text" @click="$router.push('/status')">详情</el-button>
          </div>
          <el-table :data="statusPreview" stripe border height="360">
            <el-table-column prop="taxpayerStatus" label="纳税人状态" min-width="150" />
            <el-table-column prop="taxpayerCount" label="纳税人数量" width="140" align="center" />
            <el-table-column prop="totalArrearage" label="累计欠税金额" width="160">
              <template slot-scope="scope">
                {{ formatCurrency(scope.row.totalArrearage) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="overview__content">
      <el-col :span="24">
        <el-card shadow="never" class="overview__panel">
          <div slot="header" class="overview__panel-header">
            <span>征收项目统计概览</span>
            <el-button type="text" @click="$router.push('/projects')">详情</el-button>
          </div>
          <el-table :data="projectPreview" stripe border>
            <el-table-column prop="budgetProject" label="征收项目" min-width="200" show-overflow-tooltip />
            <el-table-column prop="taxpayerCount" label="涉及纳税人数量" width="180" align="center" />
            <el-table-column prop="totalArrearage" label="累计欠税金额" width="180">
              <template slot-scope="scope">
                {{ formatCurrency(scope.row.totalArrearage) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'Overview',
  data() {
    return {
      overviewStats: {
        totalArrearage: 0,
        taxpayerCount: 0,
        highRiskTaxpayerCount: 0,
        projectCount: 0,
        statusCount: 0
      },
      highRiskPreview: [],
      statusPreview: [],
      projectPreview: []
    };
  },
  computed: {
    cards() {
      return [
        {
          key: 'highRisk',
          title: '高风险纳税人',
          value: this.overviewStats.highRiskTaxpayerCount || 0,
          unit: '家',
          description: '累计欠税金额超过100万元',
          route: '/high-risk',
          formatter: this.formatInteger
        },
        {
          key: 'status',
          title: '纳税人状态统计',
          value: this.overviewStats.statusCount || 0,
          unit: '类',
          description: '按纳税人状态划分',
          route: '/status',
          formatter: this.formatInteger
        },
        {
          key: 'project',
          title: '征收项目统计',
          value: this.overviewStats.projectCount || 0,
          unit: '类',
          description: '涉及的征收项目',
          route: '/projects',
          formatter: this.formatInteger
        }
      ];
    }
  },
  created() {
    this.loadData();
  },
  methods: {
    async loadData() {
      await Promise.all([
        this.fetchOverview(),
        this.fetchHighRisk(),
        this.fetchStatus(),
        this.fetchProjects()
      ]);
    },
    async fetchOverview() {
      const { data } = await this.$http.get('/dashboard/overview');
      this.overviewStats = data || this.overviewStats;
    },
    async fetchHighRisk() {
      const { data } = await this.$http.get('/dashboard/high-risk');
      this.highRiskPreview = Array.isArray(data) ? data.slice(0, 5) : [];
    },
    async fetchStatus() {
      const { data } = await this.$http.get('/dashboard/status');
      this.statusPreview = Array.isArray(data) ? data.slice(0, 5) : [];
    },
    async fetchProjects() {
      const { data } = await this.$http.get('/dashboard/projects');
      this.projectPreview = Array.isArray(data) ? data.slice(0, 5) : [];
    },
    handleCardClick(card) {
      if (card.route) {
        this.$router.push(card.route);
      }
    },
    formatCurrency(value) {
      const numberValue = Number(value || 0);
      return numberValue.toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      });
    },
    formatInteger(value) {
      return Number(value || 0).toLocaleString('zh-CN');
    },
    displayValue(card) {
      if (!card) {
        return 0;
      }
      if (card.formatter) {
        return card.formatter(card.value);
      }
      return card.value;
    }
  }
};
</script>

<style scoped>
.overview__summary {
  margin-bottom: 20px;
}

.overview__summary-card {
  padding: 16px 20px;
  border-radius: 12px;
}

.overview__summary-title {
  font-size: 16px;
  color: #909399;
}

.overview__summary-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.overview__summary-unit {
  margin-left: 6px;
  font-size: 14px;
  color: #909399;
}

.overview__cards {
  margin-bottom: 24px;
}

.overview__card {
  margin-bottom: 20px;
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.2s ease-in-out;
}

.overview__card:hover {
  transform: translateY(-4px);
}

.overview__card-title {
  font-size: 16px;
  color: #606266;
}

.overview__card-value {
  margin-top: 12px;
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.overview__card-unit {
  margin-left: 4px;
  font-size: 14px;
  color: #909399;
}

.overview__card-extra {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
}

.overview__panel {
  margin-bottom: 20px;
}

.overview__panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
}
</style>
