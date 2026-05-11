<template>
  <div class="admin-category-list">
    <div class="page-header">
      <h2>分类管理</h2>
      <p>管理资源分类，包括添加、修改和删除操作</p>
    </div>

    <div class="action-bar">
      <el-button type="primary" @click="showAddDialog = true">添加分类</el-button>
    </div>

    <el-table :data="categories" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" width="200" />
      <el-table-column prop="level" label="级别" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.level === 1 ? 'primary' : 'success'">
            {{ scope.row.level === 1 ? '一级分类' : '二级分类' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="parentId" label="父分类" width="120">
        <template #default="scope">
          {{ scope.row.parentId === 0 ? '无' : getParentName(scope.row.parentId) }}
        </template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button 
            @click="handleEdit(scope.row)" 
            size="small" 
            type="primary">
            修改
          </el-button>
          <el-button 
            @click="handleDelete(scope.row)" 
            size="small" 
            type="danger">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑分类对话框 -->
    <el-dialog 
      :title="editCategory ? '修改分类' : '添加分类'" 
      v-model="showAddDialog" 
      width="400px">
      <el-form :model="categoryForm" :rules="categoryRules" ref="categoryFormRef" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        <el-form-item label="父分类" prop="parentId">
          <el-select v-model="categoryForm.parentId" placeholder="请选择父分类">
            <el-option :value="0" label="无（一级分类）"></el-option>
            <el-option 
              v-for="cat in parentCategories" 
              :key="cat.id" 
              :value="cat.id" 
              :label="cat.name">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input type="number" v-model="categoryForm.sort" placeholder="请输入排序号"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmSave">确认保存</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认对话框 -->
    <el-dialog title="确认删除分类" v-model="deleteDialogVisible" width="400px">
      <div class="dialog-content">
        <p>确定要删除分类 <strong>{{ currentCategory?.name }}</strong> 吗？</p>
        <p class="warning-text">此操作将删除该分类及其所有子分类，请谨慎操作！</p>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete">确认删除</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { categoryApi } from '../../api'
import { ElMessage } from 'element-plus'

const categories = ref([])
const showAddDialog = ref(false)
const deleteDialogVisible = ref(false)
const editCategory = ref(null)
const currentCategory = ref(null)
const categoryFormRef = ref(null)

const categoryForm = ref({
  name: '',
  parentId: 0,
  sort: 0
})

const categoryRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

// 获取一级分类用于选择
const parentCategories = computed(() => {
  return categories.value.filter(cat => cat.level === 1)
})

const loadCategories = async () => {
  try {
    const res = await categoryApi.getList()
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (error) {
    console.error('加载分类列表失败', error)
    ElMessage.error('加载分类列表失败')
  }
}

const getParentName = (parentId) => {
  const parent = categories.value.find(cat => cat.id === parentId)
  return parent ? parent.name : '未知'
}

const handleEdit = (category) => {
  editCategory.value = category
  categoryForm.value = {
    name: category.name,
    parentId: category.parentId || 0,
    sort: category.sort || 0
  }
  showAddDialog.value = true
}

const handleDelete = (category) => {
  currentCategory.value = category
  deleteDialogVisible.value = true
}

const confirmSave = async () => {
  if (!categoryFormRef.value) return
  
  try {
    await categoryFormRef.value.validate()
    
    if (editCategory.value) {
      // 修改分类
      const res = await categoryApi.update(editCategory.value.id, categoryForm.value)
      if (res.code === 200) {
        ElMessage.success('分类修改成功')
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      // 添加分类
      const res = await categoryApi.create(categoryForm.value)
      if (res.code === 200) {
        ElMessage.success('分类添加成功')
      } else {
        ElMessage.error(res.message || '添加失败')
      }
    }
    
    showAddDialog.value = false
    loadCategories()
  } catch (error) {
    console.error('保存分类失败', error)
    ElMessage.error('保存失败')
  }
}

const confirmDelete = async () => {
  if (!currentCategory.value) return
  
  try {
    const res = await categoryApi.delete(currentCategory.value.id)
    if (res.code === 200) {
      ElMessage.success('分类删除成功')
    } else {
      ElMessage.error(res.message || '删除失败')
    }
    
    deleteDialogVisible.value = false
    loadCategories()
  } catch (error) {
    console.error('删除分类失败', error)
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.admin-category-list {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #1f2937;
}

.page-header p {
  margin: 0;
  color: #6b7280;
}

.action-bar {
  margin-bottom: 20px;
}

.dialog-content p {
  margin: 0 0 12px 0;
  line-height: 1.6;
}

.warning-text {
  color: #f59e0b;
  font-size: 14px;
}
</style>
