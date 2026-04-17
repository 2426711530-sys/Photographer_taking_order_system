<template>
  <div class="pagination-container">
    <el-pagination
      background
      layout="prev, pager, next, sizes, total"
      :current-page="page"
      :page-size="limit"
      :total="total"
      :page-sizes="pageSizes"
      @current-change="onPageChange"
      @size-change="onSizeChange"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  limit: { type: Number, default: 10 },
  total: { type: Number, required: true },
  pageSizes: { type: Array, default: () => [10, 20, 50, 100] }
})

const emit = defineEmits(['update:page', 'update:limit', 'pagination'])

const onPageChange = (newPage) => {
  emit('update:page', newPage)
  emit('pagination')
}

const onSizeChange = (newSize) => {
  emit('update:limit', newSize)
  emit('pagination')
}
</script>

<style scoped>
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>


