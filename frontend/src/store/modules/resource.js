import { defineStore } from 'pinia'

export const useResourceStore = defineStore('resource', {
  state: () => ({
    resources: [],
    total: 0,
    currentPage: 1,
    pageSize: 10,
    filters: {
      categoryId: null,
      tagId: null,
      keyword: '',
      sortBy: 'createTime',
      order: 'desc'
    },
    currentResource: null
  }),
  
  getters: {
    getResources: (state) => state.resources,
    getTotal: (state) => state.total,
    getCurrentPage: (state) => state.currentPage,
    getPageSize: (state) => state.pageSize,
    getFilters: (state) => state.filters,
    getCurrentResource: (state) => state.currentResource
  },
  
  actions: {
    setResources(resources, total) {
      this.resources = resources
      this.total = total
    },
    
    setCurrentPage(page) {
      this.currentPage = page
    },
    
    setPageSize(size) {
      this.pageSize = size
    },
    
    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
    },
    
    setCurrentResource(resource) {
      this.currentResource = resource
    },
    
    resetFilters() {
      this.filters = {
        categoryId: null,
        tagId: null,
        keyword: '',
        sortBy: 'createTime',
        order: 'desc'
      }
    }
  }
})