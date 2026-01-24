<template>
  <div class="app-container">
    <!-- 搜索栏（可选，根据需要扩展） -->
    <el-form :inline="true" :model="queryParams" class="mb-3">
      <el-form-item label="模板名称" prop="templateName">
        <el-input
          v-model="queryParams.templateName"
          placeholder="请输入模板名称"
          clearable
          style="width: 200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="模板分类" prop="categoryId">
        <el-select
          v-model="queryParams.categoryId"
          multiple
          placeholder="请选择算法分类"
          style="width: 200px"
        >
          <el-option
            v-for="item in options"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="是否收藏">
        <el-select
          v-model="queryParams.isCollect"
          placeholder="请选择"
          clearable
          style="width: 100px"
        >
          <el-option label="是" value="1" />
          <el-option label="否" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery"
          >搜索</el-button
        >
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        <el-button type="danger" icon="el-icon-delete">删除</el-button>
      </el-form-item>
    </el-form>

    <!-- 数据表格 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      border
      stripe
      highlight-current-row
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <!-- 复选框列 -->
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column
        prop="templateName"
        label="模板名称"
        min-width="120"
        align="center"
      />

      <!-- 长文本字段：使用tooltip显示完整内容 -->
      <el-table-column
        prop="codeContent"
        label="代码内容"
        min-width="200"
        align="center"
      >
        <template slot-scope="scope">
          <el-tooltip
            class="item"
            effect="dark"
            :content="scope.row.codeContent"
            placement="top-start"
            :disabled="scope.row.codeContent.length < 50"
          >
            <span>{{ scope.row.codeContent | textEllipsis(50) }}</span>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column
        prop="codeRemark"
        label="代码备注"
        min-width="200"
        align="center"
      >
        <template slot-scope="scope">
          <el-tooltip
            class="item"
            effect="dark"
            :content="scope.row.codeRemark"
            placement="top-start"
            :disabled="scope.row.codeRemark.length < 50"
          >
            <span>{{ scope.row.codeRemark | textEllipsis(50) }}</span>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column
        prop="runDesc"
        label="运行描述"
        min-width="200"
        align="center"
      >
        <template slot-scope="scope">
          <el-tooltip
            class="item"
            effect="dark"
            :content="scope.row.runDesc"
            placement="top-start"
            :disabled="scope.row.runDesc.length < 50"
          >
            <span>{{ scope.row.runDesc | textEllipsis(50) }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column
        prop="languageType"
        label="语言类型"
        width="120"
        align="center"
      />
      <el-table-column prop="tags" label="标签" width="120" align="center" />
      <el-table-column
        prop="permissionType"
        label="权限类型"
        width="120"
        align="center"
      />
      <el-table-column
        prop="visitCount"
        label="访问量"
        width="80"
        align="center"
      />

      <!-- 布尔值转换：收藏状态 -->
      <el-table-column
        prop="isCollect"
        label="是否收藏"
        width="100"
        align="center"
      >
        <template slot-scope="scope">
          <el-tag :type="scope.row.isCollect === 1 ? 'success' : 'info'">
            {{ scope.row.isCollect === 1 ? "是" : "否" }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column
        prop="updateTime"
        label="更新时间"
        width="180"
        align="center"
      />

      <!-- 操作列（可选） -->
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="primary"
            icon="el-icon-edit"
            circle
            @click="handleEdit(scope.row)"
          ></el-button>
          <el-button
            size="mini"
            type="danger"
            icon="el-icon-delete"
            circle
            @click="handleDelete(scope.row)"
          ></el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script>
// 导入若依的分页组件（框架内置）
import Pagination from "@/components/Pagination";
import { getListTemplate } from "@/api/template/manage";

export default {
  name: "TemplateList",
  components: { Pagination },
  filters: {
    // 文本省略过滤器：超过指定长度显示省略号
    textEllipsis(value, length = 30) {
      if (!value) return "";
      if (value.length <= length) return value;
      return value.substring(0, length) + "...";
    },
  },
  data() {
    return {
      // 加载状态
      loading: false,
      // 选中的行
      ids: [],
      // 表格数据
      tableData: [],
      // 总条数
      total: 0,
      // 查询参数（符合若依分页规范）
      queryParams: {
        userId: undefined,
        pageNum: 1, // 当前页
        pageSize: 10, // 每页条数
        templateName: undefined, // 模板名称
        isCollect: undefined, // 是否收藏
      },
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
        {
          value: "选项4",
          label: "龙须面",
        },
        {
          value: "选项5",
          label: "北京烤鸭",
        },
      ],
    };
  },
  created() {
    // 页面加载时获取数据
    this.getList();
  },
  methods: {
    /**
     * 获取模板列表数据
     */
    getList() {
      this.loading = true;
      const userId = this.$store.state.user.id;
      this.queryParams.userId = userId;
      console.log("当前分页参数：", this.queryParams);
      getListTemplate(this.queryParams).then((response) => {
        this.tableData = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },

    /**
     * 搜索按钮操作
     */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    /**
     * 重置搜索条件
     */
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        templateName: "",
        isCollect: "",
      };
      this.getList();
    },

    /**
     * 多选框选中数据
     */
    handleSelectionChange(val) {
      this.ids = val.map((item) => item.id);
    },

    /**
     * 编辑操作
     */
    handleEdit(row) {
      this.$modal.openEdit("编辑模板", "/template/edit/" + row.id);
      // 若依框架中openEdit是封装的弹窗方法，也可根据需求自定义
    },

    /**
     * 删除操作
     */
    handleDelete(row) {
      this.$modal
        .confirm('是否确认删除模板ID为 "' + row.id + '" 的数据项？')
        .then(() => {
          // 实际项目中调用删除接口
          // this.$http.delete("/template/delete/" + row.id).then(res => {
          //   this.$modal.msgSuccess("删除成功");
          //   this.getList();
          // });

          // 本地模拟删除
          this.mockData.rows = this.mockData.rows.filter(
            (item) => item.id !== row.id
          );
          this.mockData.total = this.mockData.rows.length;
          this.getList();
          this.$modal.msgSuccess("删除成功");
        });
    },
  },
};
</script>
