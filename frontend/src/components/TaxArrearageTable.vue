<template>
  <div>
    <el-table
      v-loading="loading"
      :data="tableData"
      border
      style="width: 100%"
      @sort-change="handleSortChange"
      height="600"
    >
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column
        v-for="column in columns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :min-width="column.minWidth"
        :sortable="column.sortable || false"
        :show-overflow-tooltip="true"
      >
        <template v-if="column.prop === 'payableTaxAmount'" slot-scope="scope">
          {{ formatAmount(scope.row[column.prop]) }}
        </template>
        <template v-else-if="column.formatter" slot-scope="scope">
          {{ column.formatter(scope.row[column.prop]) }}
        </template>
      </el-table-column>
    </el-table>
    <div class="table-pagination">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        :current-page="currentPage"
        :total="total"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<script>
import { fetchTaxArrearages } from '@/api';

const columns = [
  { label: '登记序号', prop: 'registrationNumber', minWidth: 140 },
  { label: '纳税人识别号', prop: 'taxpayerId', minWidth: 160 },
  { label: '纳税人名称', prop: 'taxpayerName', minWidth: 200 },
  { label: '应征发生日期', prop: 'paymentRegistrationDate', minWidth: 140, formatter: value => (value || '').slice(0, 10) },
  { label: '原税管员', prop: 'originalTaxOfficer', minWidth: 120 },
  { label: '应征凭证种类', prop: 'paymentCertificateType', minWidth: 140 },
  { label: '征收项目', prop: 'budgetProject', minWidth: 160 },
  { label: '征收品目', prop: 'budgetItem', minWidth: 160 },
  { label: '细目名称', prop: 'detailItem', minWidth: 160 },
  { label: '应补(退)税额', prop: 'payableTaxAmount', minWidth: 160, sortable: 'custom' },
  { label: '税款所属期起', prop: 'taxPeriodStart', minWidth: 140, formatter: value => (value || '').slice(0, 10) },
  { label: '税款所属期止', prop: 'taxPeriodEnd', minWidth: 140, formatter: value => (value || '').slice(0, 10) },
  { label: '缴款期限', prop: 'paymentDeadline', minWidth: 140, formatter: value => (value || '').slice(0, 10) },
  { label: '登记注册类型', prop: 'registrationAuthority', minWidth: 160 },
  { label: '行业', prop: 'industry', minWidth: 140 },
  { label: '应缴税款状态', prop: 'paymentStatus', minWidth: 140 },
  { label: '街道乡镇', prop: 'streetTown', minWidth: 140 },
  { label: '调账类型', prop: 'adjustmentType', minWidth: 140 },
  { label: '税款属性', prop: 'taxAttribute', minWidth: 140 },
  { label: '申报属性', prop: 'declarationAttribute', minWidth: 140 },
  { label: '操作类型', prop: 'operationType', minWidth: 140 },
  { label: '查补属性', prop: 'checkAttribute', minWidth: 140 },
  { label: '申报方式', prop: 'declarationMethod', minWidth: 140 },
  { label: '主管税务所', prop: 'taxAuthorityBranch', minWidth: 160 },
  { label: '税款所属税务机关', prop: 'taxAuthorityName', minWidth: 160 },
  { label: '录入人', prop: 'recorder', minWidth: 120 },
  { label: '即征即退标志', prop: 'immediateRefundFlag', minWidth: 140 },
  { label: '应征凭证序号', prop: 'paymentCertificateNumber', minWidth: 160 },
  { label: '联系方式', prop: 'contactMethod', minWidth: 140 },
  { label: '税款种类', prop: 'taxType', minWidth: 140 },
  { label: '纳税人状态', prop: 'taxpayerStatus', minWidth: 140 },
  { label: '税款处理类型', prop: 'taxProcessingType', minWidth: 160 },
  { label: '投资方信息', prop: 'investmentInfo', minWidth: 160 },
  { label: '主管税务机关', prop: 'taxAuthorityFullName', minWidth: 160 },
  { label: '现税管员', prop: 'currentTaxOfficer', minWidth: 140 },
  { label: '法定代表人姓名', prop: 'legalRepresentative', minWidth: 160 },
  { label: '法定代表人身份证号码', prop: 'legalRepresentativeId', minWidth: 200 },
  { label: '生产经营地址', prop: 'businessAddress', minWidth: 200 },
  { label: '注册地址', prop: 'registrationAddress', minWidth: 200 },
  { label: '创建者', prop: 'createBy', minWidth: 120 },
  { label: '创建时间', prop: 'createTime', minWidth: 160, formatter: value => (value || '').replace('T', ' ') },
  { label: '更新者', prop: 'updateBy', minWidth: 120 },
  { label: '更新时间', prop: 'updateTime', minWidth: 160, formatter: value => (value || '').replace('T', ' ') },
  { label: '备注', prop: 'remark', minWidth: 200 }
];

export default {
  name: 'TaxArrearageTable',
  props: {
    queryParams: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      sortField: '',
      sortOrder: ''
    };
  },
  computed: {
    columns() {
      return columns;
    }
  },
  watch: {
    queryParams: {
      deep: true,
      handler() {
        this.currentPage = 1;
        this.loadData();
      }
    }
  },
  mounted() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          sortField: this.sortField,
          sortOrder: this.sortOrder,
          ...this.queryParams
        };
        const response = await fetchTaxArrearages(params);
        if (response.success) {
          const result = response.data || {};
          this.tableData = result.records || [];
          this.total = result.total || 0;
        } else {
          this.$message.error(response.message || '获取数据失败');
        }
      } catch (error) {
        this.$message.error(error.message || '请求失败');
      } finally {
        this.loading = false;
      }
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.loadData();
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.currentPage = 1;
      this.loadData();
    },
    handleSortChange({ prop, order }) {
      this.sortField = prop;
      this.sortOrder = order === 'ascending' ? 'asc' : order === 'descending' ? 'desc' : '';
      this.loadData();
    },
    formatAmount(value) {
      if (value === null || value === undefined) {
        return '-';
      }
      const number = Number(value);
      return Number.isNaN(number) ? value : number.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }
  }
};
</script>

<style scoped>
.table-pagination {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
}
</style>
