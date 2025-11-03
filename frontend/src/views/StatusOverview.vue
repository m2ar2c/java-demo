<template>
  <div class="status-overview">
    <el-card shadow="never">
      <div slot="header" class="status-overview__header">
        <span>按纳税人状态统计分析</span>
      </div>
      <div class="status-overview__toolbar">
        <el-input
          v-model="keyword"
          placeholder="输入状态关键字筛选"
          clearable
          prefix-icon="el-icon-search"
          style="width: 260px;"
        />
      </div>

      <el-alert
        type="success"
        :closable="false"
        class="status-overview__summary"
        :title="`共 ${list.length} 类纳税人状态，累计欠税金额 ${formatCurrency(totalArrearage)} 元`"
      />

      <el-table
        :data="filteredList"
        v-loading="loading"
        stripe
        border
        style="width: 100%;"
      >
        <el-table-column type="index" width="60" label="#" align="center" />
        <el-table-column prop="taxpayerStatus" label="纳税人状态" min-width="200" />
        <el-table-column prop="taxpayerCount" label="纳税人数量" width="160" align="center" />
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
  name: 'StatusOverview',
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
        (item.taxpayerStatus || '未知')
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
        const { data } = await this.$http.get('/dashboard/status');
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
.status-overview__header {
  font-size: 18px;
  font-weight: 600;
}

.status-overview__toolbar {
  margin-bottom: 12px;
  display: flex;
  justify-content: flex-start;
}

.status-overview__summary {
  margin-bottom: 12px;
}
</style>
