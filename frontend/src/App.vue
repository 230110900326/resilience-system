<template>
  <!--
    Element Plus 按需引入后，全局 locale 需要通过 el-config-provider 提供，
    否则分页、日期选择器、空状态等组件会退回英文。
  -->
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup>
// 直接从 zh-cn.mjs 导入，不要走 'element-plus/es/locale' 的 index ——
// 那个 index 会把 200+ 个语言包全部打进产物。
import zhCn from 'element-plus/es/locale/lang/zh-cn.mjs'
</script>
