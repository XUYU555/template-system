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
        <!-- 模板分类 -->
        <el-cascader
          v-model="selectedCategory"
          :props="categorys"
          :show-all-levels="false"
          placeholder="请选择算法分类"
          clearable
        ></el-cascader>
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
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:template:add']"
          >新增</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          size="mini"
          icon="el-icon-delete"
          @click="removeSelectTemplate"
          v-hasPermi="['system:template:remove']"
          >删除</el-button
        >
      </el-col>
    </el-row>

    <!-- 添加活修改对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="60%" append-to-body>
      <!-- 【改造】：添加el-row包裹el-col，修复栅格布局错乱，form加ref用于验证 -->
      <el-form
        ref="templateForm"
        :rules="insertFormRules"
        :model="insertForm"
        label-width="110px"
      >
        <el-row :gutter="15">
          <!-- 算法模板名称：占22列，留边距 -->
          <el-col :span="12">
            <el-form-item label="算法模板名称" prop="templateName">
              <el-input
                v-model="insertForm.templateName"
                controls-position="right"
                placeholder="请输入算法模板名称"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="算法语言" prop="languageType">
              <el-select
                v-model="insertForm.languageType"
                clearable
                placeholder="请选择代码语言"
                style="width: 70%"
              >
                <el-option
                  v-for="item in languageTypes"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="22">
            <el-form-item label="算法代码" prop="codeContent">
              <!-- Monaco编辑器 【改造】：1.加key确保对话框打开后重新渲染 2.微调height适配对话框 -->
              <MonacoEditor
                key="dialog-editor"
                v-model="insertForm.codeContent"
                title="算法代码"
                init-theme="dark"
                :initLanguage.sync="insertForm.languageType"
                height="380px"
                :read-only="false"
                :auto-format="true"
              ></MonacoEditor>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="代码备注" prop="codeRemark">
              <el-input
                v-model="insertForm.codeRemark"
                type="textarea"
                controls-position="right"
                placeholder="请输入代码备注"
                style="width: 100%"
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="运行环境描述" pror="runDesc">
              <el-input
                v-model="insertForm.runDesc"
                type="textarea"
                controls-position="right"
                placeholder="请输入运行环境"
                style="width: 100%"
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="模板分类" prop="categoryId">
              <el-cascader
                v-model="insertForm.categoryId"
                :props="categorys"
                :show-all-levels="false"
                placeholder="请选择算法分类"
                clearable
                style="width: 100%"
              ></el-cascader>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="是否公开" prop="permissionType">
              <el-switch
                v-model="insertForm.permissionType"
                active-color="#13ce66"
                inactive-color="#ff4949"
              >
              </el-switch>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="是否收藏" prop="isCollect">
              <el-switch
                v-model="insertForm.isCollect"
                active-color="#13ce66"
                inactive-color="#ff4949"
              >
              </el-switch>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="添加模板标签" prop="tags">
              <el-tag
                :key="tag"
                v-for="tag in insertForm.tags"
                closable
                :disable-transitions="false"
                @close="handleClose(tag)"
              >
                {{ tag }}
              </el-tag>
              <el-input
                class="input-new-tag"
                v-if="inputVisible"
                v-model="inputValue"
                ref="saveTagInput"
                size="small"
                @keyup.enter.native="handleInputConfirm"
                @blur="handleInputConfirm"
              >
              </el-input>
              <el-button
                v-else
                class="button-new-tag"
                size="small"
                @click="showInput"
                >+ 新标签</el-button
              >
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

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

      <!-- 长文本字段：使用tooltip显示完整内容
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
      </el-table-column> -->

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
      <el-table-column prop="tags" label="标签" width="200" align="center">
        <!-- 1. 作用域插槽获取当前行的tags数据 -->
        <template slot-scope="scope">
          <!-- 2. 处理空值 + 拆分逗号分隔的字符串为数组，遍历渲染el-tag -->
          <el-tag
            v-for="(tag, index) in (scope.row.tags || '').split(',')"
            :key="index"
            size="small"
            style="margin-right: 4px"
          >
            {{ tag }}
          </el-tag>
          <!-- 3. 无标签时的兜底显示 -->
          <span v-if="!scope.row.tags || scope.row.tags === ''">无</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="permissionType"
        label="权限类型"
        width="120"
        align="center"
      >
        <template slot-scope="scope">
          {{ scope.row.permissionType === "private" ? "私人" : "公开" }}
        </template>
      </el-table-column>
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
import MonacoEditor from "@/components/AlgorithmEditor";

import {
  getListTemplate,
  getAlgorthmCateGory,
  deleteAlgorthmTemplate,
  addAlgorithmTemplate,
  updateAlgorithmTemplate,
} from "@/api/template/manage";

export default {
  name: "TemplateList",
  components: { Pagination, MonacoEditor },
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
      // 控制插入或者修改模板 fals为修改 true为插入
      editOrInsert: false,
      // 控制添加或修改对话框显示
      open: false,
      // 对话框标题
      title: undefined,
      // 加载状态
      loading: false,
      // 选中的行
      ids: [],
      // 表格数据
      tableData: [],
      // 总条数
      total: 0,
      // 动态标签
      inputVisible: false,
      inputValue: "",
      dynamicTags: [],
      // 分类数据
      // 查询参数（符合若依分页规范）
      queryParams: {
        userId: undefined,
        pageNum: 1, // 当前页
        pageSize: 10, // 每页条数
        templateName: undefined, // 模板名称
        isCollect: undefined, // 是否收藏
        categoryId: undefined, // 选择的分类id
      },
      languageTypes: [
        {
          value: "Javascript",
          label: "JavaScript(JS)",
        },
        {
          value: "Java",
          label: "Java",
        },
        {
          value: "C",
          label: "C",
        },
        {
          value: "C++",
          label: "C++",
        },
        {
          value: "Python",
          label: "Python",
        },
        {
          value: "Sql",
          label: "SQL",
        },
      ],
      selectedCategory: [],
      categorys: {
        lazy: true,
        checkStrictly: true,
        lazyLoad: async (node, resolve) => {
          const parentId = node.value ?? 0;
          try {
            // 1. 同步查询子分类数据（去掉setTimeout也可，仅为体验）
            const response = await getAlgorthmCateGory(parentId);
            const resData = response.data || [];
            // 2. 生成节点：核心是设置leaf属性
            const nodes = resData.map((item) => {
              // 预判断该子节点是否有下一级（关键！）
              // 方式：提前查询该子节点的子分类，判断是否为空
              // 简化：如果是二级节点（node.level+1 >=2），直接标记为叶子节点
              // 精准：调用接口查询item.id的子分类，判断长度
              const isLeaf = node.level >= 1; // 可根据业务调整，或调用接口判断
              return {
                value: item.id,
                label: item.category_name,
                leaf: isLeaf, // 标记是否为叶子节点（无下级）
              };
            });

            // 3. 核心：无子分类则resolve空数组，子选择列直接为空
            resolve(resData.length > 0 ? nodes : []);
          } catch (error) {
            console.error("分类加载失败：", error);
            resolve([]);
          }
        },
      },
      // 插入或修改表单
      insertForm: {
        templateId: undefined,
        templateName: undefined,
        codeContent: undefined,
        codeRemark: undefined,
        runDesc: undefined,
        categoryId: undefined,
        languageType: undefined,
        tags: [],
        permissionType: false,
        isCollect: false,
      },
      insertFormRules: {
        templateName: [
          {
            required: true,
            message: "请输入模板名称",
            trigger: "blur",
          },
        ],
        codeContent: [
          {
            required: true,
            message: "请输入代码",
          },
        ],
        categoryId: [
          {
            required: true,
            message: "请选择分类",
          },
        ],
      },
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
      this.queryParams.categoryId =
        this.selectedCategory.length > 0
          ? this.selectedCategory[this.selectedCategory.length - 1]
          : undefined;
      console.log(this.queryParams);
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
        categoryId: "",
      };
      this.selectedCategory = [];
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
        .confirm("是否确认删除模板： " + row.templateName + "")
        .then(async () => {
          // 改为async，方便await处理异步
          try {
            // 核心：即使是单个ID，也封装成数组（适配后端批量删除逻辑）
            const res = await deleteAlgorthmTemplate([row.id]);
            // 处理接口返回结果（若依规范：code=200为成功）
            if (res.code === 200) {
              this.$modal.msgSuccess("删除成功！");
              this.getList(); // 删除后刷新列表
            } else {
              this.$modal.msgError(res.msg || "删除失败！");
            }
          } catch (error) {
            // 捕获网络/参数异常，避免控制台报错
            this.$modal.msgError("删除失败：网络异常或参数错误！");
            console.error("删除模板失败：", error);
          }
        })
        .catch(() => {
          // 用户取消删除时的提示（可选）
          this.$modal.msgInfo("已取消删除操作");
        });
    },
    removeSelectTemplate() {
      this.$modal
        .confirm("是否删除选中模板")
        .then(async () => {
          try {
            const result = await deleteAlgorthmTemplate(this.ids);
            if (result.code == 200) {
              this.$modal.msgSuccess("删除成功！");
              this.getList(); // 删除后刷新列表
            } else {
              this.$modal.msgError(res.msg || "删除失败！");
            }
          } catch (error) {
            // 捕获网络/参数异常，避免控制台报错
            this.$modal.msgError("删除失败：网络异常或参数错误！");
            console.error("删除模板失败：", error);
          }
        })
        .catch(() => {
          // 用户取消删除时的提示（可选）
          this.$modal.msgInfo("已取消删除操作");
        });
    },
    // 插入
    handleAdd() {
      this.title = "添加模板";
      this.open = true;
      this.editOrInsert = true;
    },
    // 动态标签方法
    handleClose(tag) {
      this.insertForm.tags.splice(this.insertForm.tags.indexOf(tag), 1);
    },

    showInput() {
      this.inputVisible = true;
      this.$nextTick((_) => {
        this.$refs.saveTagInput.$refs.input.focus();
      });
    },

    handleInputConfirm() {
      let inputValue = this.inputValue;
      if (inputValue) {
        this.insertForm.tags.push(inputValue);
      }
      this.inputVisible = false;
      this.inputValue = "";
    },

    // 添加表单插入或修改
    async submitForm() {
      if (this.editOrInsert) {
        try {
          // 原有接口调用逻辑不变
          const result = await addAlgorithmTemplate(this.insertForm);
          if (result.code == 200) {
            this.$modal.msgSuccess("插入成功");
            this.open = false;
            this.getList();
          } else {
            // 接口返回正常，但code≠200（后端业务校验失败）
            this.$modal.msgError(
              "插入失败：" + (result.msg || "参数错误或业务校验失败！")
            );
          }
        } catch (error) {
          // 捕获所有异常：网络错误、后端500、接口抛异常、请求超时等
          console.error("模板添加请求异常：", error); // 控制台打印错误，方便调试
          // 用若依的modal提示错误，贴合项目规范（不要混用$message）
          this.$modal.msgError(
            error.message || "插入失败：系统未知错误，请反馈给管理员"
          );
        }
      } else {
        try {
          const result = await updateAlgorithmTemplate(this.insertForm);
          if (result.code == 200) {
            this.$modal.msgSuccess("修改成功");
            this.open = false;
            this.getList();
          } else {
            this.$modal.msgError(
              "插入失败：" + (result.msg || "参数错误或业务校验失败！")
            );
          }
        } catch (error) {
          console.error("模板修改请求异常：", error); // 控制台打印错误，方便调试
          // 用若依的modal提示错误，贴合项目规范（不要混用$message）
          this.$modal.msgError(
            error.message || "修改失败：系统未知错误，请反馈给管理员"
          );
        }
      }
      this.cancel();
    },
    cancel() {
      this.insertForm = {
        templateName: undefined,
        codeContent: undefined,
        codeRemark: undefined,
        runDesc: undefined,
        categoryId: undefined,
        languageType: undefined,
        tags: [],
        permissionType: false,
        isCollect: false,
      };
      this.open = false;
    },
    handleEdit(row) {
      this.insertForm = {
        templateId: row.id,
        templateName: row.templateName,
        codeContent: row.codeContent,
        codeRemark: row.codeRemark,
        runDesc: row.runDesc,
        categoryId: row.categoryId,
        languageType: row.languageType,
        tags: row.tags.split(","),
        permissionType: row.permissionType == "private" ? false : true,
        isCollect: row.isCollect == 1 ? true : false,
      };
      console.log(this.insertForm);
      this.open = true;
      this.editOrInsert = false;
    },
  },
};
</script>

<style scoped>
.el-tag + .el-tag {
  margin-left: 5px;
  margin-top: 2px;
}
.input-new-tag {
  width: 90px;
  margin-left: 10px;
  vertical-align: bottom;
}
.button-new-tag {
  margin-left: 10px;
  height: 32px;
  line-height: 30px;
  padding-top: 0;
  padding-bottom: 0;
}
</style>
