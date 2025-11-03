<template>
  <div class="project-overview">
    <el-card shadow="never">
      <div slot="header" class="project-overview__header">
        <span>按征收项目统计分析</span>
      </div>

      <div class="project-overview__toolbar">
        <el-input
          v-model="keyword"
          placeholder="输入征收项目关键字筛选"
          clearable
          prefix-icon="el-icon-search"
          style="width: 320px;"
        />
      </div>

      <el-alert
        type="info"
        :closable="false"
        class="project-overview__summary"
        :title="`共 ${list.length} 类征收项目，累计欠税金额 ${formatCurrency(totalArrearage)} 元`"
      />

      <el-table
        :data="filteredList"
        v-loading="loading"
        border
        stripe
        style="width: 100%;"
      >
        <el-table-column type="index" width="60" label="#" align="center" />
        <el-table-column prop="budgetProject" label="征收项目" min-width="240" show-overflow-tooltip />
        <el-table-column prop="taxpayerCount" label="涉及纳税人数量" width="200" align="center" />
        <el-table-column prop="totalArrearage" label="累计欠税金额" width="200" sortable>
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
  name: 'ProjectOverview',
  data() {
    return {
      loading: false,
      list: [],
      keyword: ''
    };
  },
  computed: {
    filteredList() {
      if (!this.keyword) {
        return this.list;
      }
      return this.list.filter(item =>
        (item.budgetProject || '未知')
          .toLowerCase()
          .includes(this.keyword.trim().toLowerCase())
      );
    },
    totalArrearage() {
      return this.filteredList.reduce((acc, cur) => acc + Number(cur.totalArrearage || 0), 0);
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const { data } = await this.$http.get('/dashboard/projects');
        this.list = Array.isArray(data) ? data : [];
      } finally {
        this.loading = false;
      }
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
.project-overview__header {
  font-size: 18px;
  font-weight: 600;
}

.project-overview__toolbar {
  display: flex;
  justify-content: flex-start;
  margin-bottom: 12px;
}

.project-overview__summary {
  margin-bottom: 12px;
}
</style>
