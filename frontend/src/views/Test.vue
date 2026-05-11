<template>
  <div class="test">
    <h1>测试页面</h1>
    <p>如果您能看到这个页面，说明路由工作正常！</p>
    <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
  </div>
</template>

<style scoped>
.test {
  padding: 50px;
  text-align: center;
}
</style>
