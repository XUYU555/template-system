<template>
  <div class="monaco-code-editor" :class="{ 'editor-fullscreen': fullScreen }">
    <!-- 编辑器工具栏 -->
    <div class="editor-toolbar" :style="toolbarStyle">
      <div class="toolbar-left">
        <span class="editor-title">{{ title }}</span>
        <el-tag size="mini" type="info" v-if="readOnly">只读</el-tag>
      </div>
      <div class="toolbar-right">
        <!-- 语言切换 -->
        <el-select
          v-model="language"
          size="mini"
          placeholder="选择语言"
          style="width: 100px; margin-right: 8px"
          @change="handleLanguageChange"
        >
          <el-option
            v-for="item in languageList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <!-- 功能按钮 -->
        <el-button
          icon="el-icon-refresh-left"
          size="mini"
          @click="handleReset"
          title="重置代码"
        ></el-button>
        <el-button
          icon="el-icon-copy-document"
          size="mini"
          @click="handleCopy"
          title="复制代码"
        ></el-button>
        <el-button
          icon="el-icon-download"
          size="mini"
          @click="handleDownload"
          title="下载代码"
        ></el-button>
        <el-button
          icon="el-icon-s-tools"
          size="mini"
          @click="handleFormat"
          title="格式化代码"
        ></el-button>
        <el-button
          icon="el-icon-sunny"
          size="mini"
          @click="handleThemeChange"
          title="切换主题"
        ></el-button>
        <el-button
          icon="el-icon-full-screen"
          size="mini"
          @click="handleFullScreen"
          title="全屏/退出全屏"
        ></el-button>
        <el-button
          :icon="readOnly ? 'el-icon-edit' : 'el-icon-lock'"
          size="mini"
          @click="handleReadonlyChange"
          :title="readOnly ? '开启编辑' : '设置只读'"
        ></el-button>
      </div>
    </div>
    <!-- 编辑器容器 -->
    <div
      ref="editorContainer"
      class="editor-container"
      :style="containerStyle"
    ></div>
  </div>
</template>

<script>
// 第一步：汉化（顺序不变，保留）
import { setLocaleData } from "monaco-editor-nls";
import zh_CN from "monaco-editor-nls/locale/zh-hans";
setLocaleData(zh_CN);

// 第二步：统一引入（仅这一行，删除所有其他monaco引入/require！！！）
import * as monaco from "monaco-editor";

export default {
  name: "MonacoCodeEditor",
  props: {
    // 编辑器标题
    title: {
      type: String,
      default: "代码编辑器",
    },
    // 初始代码内容
    value: {
      type: String,
      default: "",
    },
    // 初始语言（需在languageList中存在）
    initLanguage: {
      type: String,
      default: "javascript",
    },
    // 初始主题：light(亮色)/dark(暗色)
    initTheme: {
      type: String,
      default: "dark",
    },
    // 编辑器高度
    height: {
      type: String,
      default: "500px",
    },
    // 是否只读
    readOnly: {
      type: Boolean,
      default: false,
    },
    // 是否自动格式化初始代码
    autoFormat: {
      type: Boolean,
      default: true,
    },
  },
  data() {
    return {
      // 编辑器实例（核心）
      editor: null,
      // 当前编辑语言
      language: this.initLanguage,
      // 当前主题
      theme: this.initTheme,
      // 是否全屏
      fullScreen: false,
      // 初始代码备份（用于重置）
      originValue: this.value,
      // 支持的语言列表（与vue.config.js中languages对应）
      languageList: [
        { label: "JavaScript", value: "javascript" },
        { label: "Java", value: "java" },
        { label: "Python", value: "python" },
        { label: "C", value: "c" },
        { label: "C++", value: "c++" },
        { label: "SQL", value: "sql" },
      ],
    };
  },
  computed: {
    // 工具栏样式（适配主题）
    toolbarStyle() {
      return this.theme === "light"
        ? {
            backgroundColor: "#fff",
            borderBottom: "1px solid #e6e6e6",
            color: "#333",
          }
        : {
            backgroundColor: "#1e1e1e",
            borderBottom: "1px solid #333",
            color: "#fff",
          };
    },
    // 编辑器容器样式
    containerStyle() {
      return {
        height: this.fullScreen ? "calc(100vh - 44px)" : this.height,
        width: "100%",
      };
    },
  },
  watch: {
    // 监听父组件传值更新代码
    value(newVal) {
      if (this.editor && newVal !== this.editor.getValue()) {
        this.editor.setValue(newVal);
        this.originValue = newVal; // 同步备份初始值
        if (this.autoFormat) this.handleFormat();
      }
    },
    // 监听只读状态变化
    readOnly(newVal) {
      if (this.editor) {
        this.editor.updateOptions({ readOnly: newVal });
      }
    },
    // 监听父组件传入的initLanguage变化，同步更新子组件语言
    initLanguage(newVal) {
      if (newVal !== this.language) {
        this.language = newVal; // 更新语言选择器的选中值
        // 如果编辑器已初始化，同步更新编辑器的语言
        if (this.editor) {
          monaco.editor.setModelLanguage(this.editor.getModel(), newVal);
          if (this.autoFormat) this.handleFormat();
        }
      }
    },
  },
  mounted() {
    // 初始化编辑器（确保DOM渲染完成）
    this.initEditor();
    // 监听全屏状态变化
    window.addEventListener("resize", this.handleWindowResize);
  },
  beforeDestroy() {
    // 销毁编辑器，防止内存泄漏
    if (this.editor) {
      this.editor.dispose();
      this.editor = null;
    }
    // 解绑全局事件
    window.removeEventListener("resize", this.handleWindowResize);
  },
  methods: {
    /**
     * 初始化Monaco编辑器
     */
    // 修正后的initEditor方法（核心：删除require，直接用全局的monaco）
    // 替换组件内原有的initEditor方法，删除多余参数，用ref获取容器
    initEditor() {
      // 用ref获取编辑器容器（表单项中无需id，ref更通用）
      const editorDom = this.$refs.editorContainer;
      if (!editorDom) return;
      // 直接使用import的monaco初始化，参数从props/data中获取
      this.editor = monaco.editor.create(editorDom, {
        value: this.value, // 绑定props的value
        language: this.language, // 绑定当前选择的语言
        automaticLayout: true,
        theme: this.theme === "light" ? "vs" : "vs-dark", // 绑定主题
        readOnly: this.readOnly, // 绑定只读状态
        wordWrap: "on",
        scrollBeyondLastLine: false,
        minimap: { enabled: true },
      });
      // 监听内容变化，派发input事件实现v-model双向绑定（原组件漏了这行核心代码）
      this.editor.onDidChangeModelContent(() => {
        const content = this.editor.getValue();
        this.$emit("input", content);
      });
    },

    /**
     * 切换编辑语言
     */
    handleLanguageChange() {
      monaco.editor.setModelLanguage(this.editor.getModel(), this.language);
      // 子组件主动切换语言时，通知父组件更新对应值
      this.$emit("update:initLanguage", this.language);
      if (this.autoFormat) this.handleFormat();
    },

    /**
     * 切换主题（亮色/暗色）
     */
    handleThemeChange() {
      this.theme = this.theme === "light" ? "dark" : "light";
      this.editor.updateOptions({
        theme: this.theme === "light" ? "vs" : "vs-dark",
      });
    },

    /**
     * 切换只读/编辑状态
     */
    handleReadonlyChange() {
      this.$emit("update:readOnly", !this.readOnly);
    },

    /**
     * 代码格式化（Monaco内置格式化，支持大部分主流语言）
     */
    handleFormat() {
      if (!this.editor) return;
      try {
        // 触发Monaco内置格式化动作
        this.editor.trigger("", "editor.action.formatDocument");
        this.$message.success("代码格式化成功！");
      } catch (e) {
        this.$message.warning("当前语言不支持格式化！");
        console.warn("代码格式化失败：", e);
      }
    },

    /**
     * 复制代码到剪贴板（使用若依内置的clipboard，也可直接用ElementUI）
     */
    handleCopy() {
      if (!this.editor || !this.editor.getValue()) {
        this.$message.warning("代码内容为空，无需复制！");
        return;
      }
      // 调用Monaco复制方法
      this.editor.trigger("", "editor.action.clipboardCopyAction");
      this.$message.success("代码复制成功！");
    },

    /**
     * 下载代码为文件
     */
    handleDownload() {
      const content = this.editor.getValue();
      if (!content) {
        this.$message.warning("代码内容为空，无需下载！");
        return;
      }
      // 根据语言设置文件后缀
      const suffix = this.getFileSuffix(this.language);
      const fileName = `${this.title}_${new Date().getTime()}.${suffix}`;
      // 创建下载链接
      const blob = new Blob([content], { type: "text/plain;charset=utf-8" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = fileName;
      a.click();
      URL.revokeObjectURL(url); // 释放URL对象
      this.$message.success("代码下载成功！");
    },

    /**
     * 重置代码到初始状态
     */
    handleReset() {
      this.editor.setValue(this.originValue);
      this.$message.success("代码已重置！");
    },

    /**
     * 全屏/退出全屏切换
     */
    handleFullScreen() {
      this.fullScreen = !this.fullScreen;
      // 全屏时强制更新编辑器布局
      if (this.editor) this.editor.layout();
    },

    /**
     * 监听窗口大小变化，适配全屏/容器大小
     */
    handleWindowResize() {
      if (this.editor) this.editor.layout();
      // 检测浏览器手动退出全屏
      if (!document.fullscreenElement && this.fullScreen) {
        this.fullScreen = false;
      }
    },

    /**
     * 根据语言获取文件后缀（辅助下载）
     */
    getFileSuffix(lang) {
      const suffixMap = {
        javascript: "js",
        vue: "vue",
        html: "html",
        css: "css",
        java: "java",
        python: "py",
        json: "json",
        sql: "sql",
      };
      return suffixMap[lang] || "txt";
    },

    /**
     * 手动获取编辑器内容（供父组件调用）
     */
    getEditorContent() {
      return this.editor ? this.editor.getValue() : "";
    },

    /**
     * 手动设置编辑器内容（供父组件调用）
     */
    setEditorContent(content) {
      if (this.editor) {
        this.editor.setValue(content);
        this.originValue = content;
      }
    },
  },
};
</script>

<style lang="less" scoped>
.monaco-code-editor {
  width: 100%;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  overflow: hidden;
  transition: all 0.3s ease;

  &.editor-fullscreen {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 9999;
    border: none;
    border-radius: 0;
    background: #fff;
  }

  .editor-toolbar {
    height: 44px;
    padding: 0 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-shrink: 0;

    .toolbar-left {
      display: flex;
      align-items: center;
      gap: 8px;
      .editor-title {
        font-size: 14px;
        font-weight: 500;
      }
    }

    .toolbar-right {
      display: flex;
      align-items: center;
    }
  }

  .editor-container {
    width: 100%;
    flex-grow: 1;
    transition: all 0.3s ease;
  }
}

// 适配暗色主题的边框样式
/deep/ .monaco-code-editor[theme="dark"] {
  border-color: #333;
}

// 修复ElementUI按钮在工具栏的样式
/deep/ .editor-toolbar .el-button {
  margin-right: 4px;
}
</style>
