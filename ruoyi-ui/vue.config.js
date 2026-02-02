"use strict";
const path = require("path");
// 原有依赖引入 - 保留
const CompressionPlugin = require("compression-webpack-plugin");
// 【新增1】引入monaco-editor的webpack插件（必须加，否则会报未定义错误）
const MonacoWebpackPlugin = require("monaco-editor-webpack-plugin");

function resolve(dir) {
  return path.join(__dirname, dir);
}

const name = process.env.VUE_APP_TITLE || "若依管理系统"; // 网页标题
const baseUrl = "http://localhost:8080"; // 后端接口
const port = process.env.port || process.env.npm_config_port || 80; // 端口

// vue.config.js 配置说明
//官方vue.config.js 参考文档 https://cli.vuejs.org/zh/config/#css-loaderoptions
// 这里只列一部分，具体配置参考文档
module.exports = {
  publicPath: process.env.NODE_ENV === "production" ? "/" : "/",
  outputDir: "dist",
  assetsDir: "static",
  productionSourceMap: false,
  transpileDependencies: ["quill", "monaco-editor"],
  devServer: {
    host: "0.0.0.0",
    port: port,
    open: true,
    proxy: {
      [process.env.VUE_APP_BASE_API]: {
        target: baseUrl,
        changeOrigin: true,
        pathRewrite: {
          ["^" + process.env.VUE_APP_BASE_API]: "",
        },
      },
      // springdoc proxy
      "^/v3/api-docs/(.*)": {
        target: baseUrl,
        changeOrigin: true,
      },
    },
    disableHostCheck: true,
  },
  css: {
    loaderOptions: {
      sass: {
        sassOptions: { outputStyle: "expanded" },
      },
    },
  },
  configureWebpack: {
    name: name,
    resolve: {
      alias: {
        "@": resolve("src"),
      },
    },
    plugins: [
      // 原有gzip压缩插件 - 保留
      new CompressionPlugin({
        cache: false,
        test: /\.(js|css|html|jpe?g|png|gif|svg)?$/i,
        filename: "[path][base].gz[query]",
        algorithm: "gzip",
        minRatio: 0.8,
        deleteOriginalAssets: false,
      }),
      // 【原有已加，保留】monaco插件配置，按需加载语言和主题
      new MonacoWebpackPlugin({
        languages: [
          "javascript",
          "css",
          "html",
          "json",
          "sql",
          "java",
          "python",
        ],
        themes: ["vs", "vs-dark", "hc-black"],
      }),
    ],
  },
  chainWebpack(config) {
    config.plugins.delete("preload");
    config.plugins.delete("prefetch");

    // 原有svg-sprite-loader配置 - 保留不动
    config.module.rule("svg").exclude.add(resolve("src/assets/icons")).end();
    config.module
      .rule("icons")
      .test(/\.svg$/)
      .include.add(resolve("src/assets/icons"))
      .end()
      .use("svg-sprite-loader")
      .loader("svg-sprite-loader")
      .options({
        symbolId: "icon-[name]",
      })
      .end();

    // 【完全替换这一段】修复JS规则：同时处理src目录和monaco-editor，支持JSX
    config.module
      .rule("js")
      .test(/\.m?jsx?$/) // 显式支持js、mjs、jsx文件
      .include.add(resolve("src")) // 必须包含src目录，转译项目自身代码
      .add(/node_modules\/monaco-editor/) // 包含monaco-editor，转译第三方
      .end()
      .exclude.add(/node_modules/) // 排除其他node_modules，提升打包速度
      .end()
      .use("babel-loader")
      .loader("babel-loader")
      .options({
        presets: ["@vue/cli-plugin-babel/preset"], // 显式指定Vue官方babel预设，处理ES2020+、JSX
      });

    // 原有生产环境代码分块配置 - 保留不动
    config.when(process.env.NODE_ENV !== "development", (config) => {
      config
        .plugin("ScriptExtHtmlWebpackPlugin")
        .after("html")
        .use("script-ext-html-webpack-plugin", [
          {
            inline: /runtime\..*\.js$/,
          },
        ])
        .end();

      config.optimization.splitChunks({
        chunks: "all",
        cacheGroups: {
          libs: {
            name: "chunk-libs",
            test: /[\\/]node_modules[\\/]/,
            priority: 10,
            chunks: "initial",
          },
          elementUI: {
            name: "chunk-elementUI",
            test: /[\\/]node_modules[\\/]_?element-ui(.*)/,
            priority: 20,
          },
          commons: {
            name: "chunk-commons",
            test: resolve("src/components"),
            minChunks: 3,
            priority: 5,
            reuseExistingChunk: true,
          },
        },
      });
      config.optimization.runtimeChunk("single");
    });
  },
};
