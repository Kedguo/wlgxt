    const getSettlementList = async () => {
      // 防止重复请求
      if (loading.value) return
      
      loading.value = true
      try {
        // 准备请求参数，包含分页信息和搜索条件
        const params = {
          pageNum: pagination.currentPage,
          pageSize: pagination.pageSize,
          settlementNo: searchForm.settlementNo,
          companyId: searchForm.companyId,
          settlementType: searchForm.settlementType,
          status: searchForm.status
        }
        
        // 添加日期范围查询条件（如果有）
        if (searchForm.settlementDate && searchForm.settlementDate.length === 2) {
          params.startDate = searchForm.settlementDate[0]
          params.endDate = searchForm.settlementDate[1]
        }
        
        // 调用真实API
        const response = await getSettlementListApi(params)
        
        // 处理响应数据
        if (response.code === 200 && response.data) {
          settlementList.value = response.data.list || []
          pagination.total = response.data.total || 0
        } else {
          throw new Error(response.message || '获取数据失败')
        }
      } catch (error) {
        console.error('获取结算单列表失败:', error)
        ElMessage.error('获取数据失败，请稍后重试')
        // 失败时设置空数组，避免渲染错误
        settlementList.value = []
        pagination.total = 0
      } finally {
        loading.value = false
      }
    }