<template>
	<div>
		<div class="center_view">
			<div class="list_search_view">
				<el-form :model="searchQuery" class="search_form" >
					<div class="search_view">
						<div class="search_label">
							预约编号：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.yuyuebianhao" placeholder="预约编号"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							用户账号：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.zhanghao" placeholder="用户账号"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							发送状态：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.fasongzhuangtai"
								placeholder="发送状态"
								>
								<el-option label="待发送" :value="0"></el-option>
								<el-option label="发送成功" :value="1"></el-option>
								<el-option label="发送失败" :value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							处理状态：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.chulizhuangtai"
								placeholder="处理状态"
								>
								<el-option label="未处理" :value="0"></el-option>
								<el-option label="已处理" :value="1"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('tongzhijilu','删除')">
						<i class="iconfont icon-shanchu4"></i>
						删除
					</el-button>
					<el-button class="add_btn" type="warning" @click="retryFailedClick" v-if="btnAuth('tongzhijilu','重试')">
						<i class="iconfont icon-refresh"></i>
						批量重试
					</el-button>
				</div>
			</div>
			<el-table
				v-loading="listLoading"
				border
				:stripe='false'
				@selection-change="handleSelectionChange"
				ref="table"
				v-if="btnAuth('tongzhijilu','查看')"
				:data="list"
				@row-click="listChange">
				<el-table-column :resizable='true' align="left" header-align="left" type="selection" width="55" />
				<el-table-column label="序号" width="70" :resizable='true' align="left" header-align="left">
					<template #default="scope">{{ (listQuery.page-1)*listQuery.limit+scope.$index + 1}}</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="yuyuebianhao"
					label="预约编号">
					<template #default="scope">
						{{scope.row.yuyuebianhao}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhileixingmingcheng"
					label="通知类型">
					<template #default="scope">
						<el-tag :type="getNotificationTypeTag(scope.row.tongzhileixing)">
							{{scope.row.tongzhileixingmingcheng}}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="zhanghao"
					label="用户账号">
					<template #default="scope">
						{{scope.row.zhanghao}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shouji"
					label="用户手机">
					<template #default="scope">
						{{scope.row.shouji}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="yishengzhanghao"
					label="医生账号">
					<template #default="scope">
						{{scope.row.yishengzhanghao}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jiuzhenshijian"
					label="就诊时间">
					<template #default="scope">
						{{scope.row.jiuzhenshijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhineirong"
					label="通知内容"
					show-overflow-tooltip>
					<template #default="scope">
						{{scope.row.tongzhineirong}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongzhuangtai"
					label="发送状态">
					<template #default="scope">
						<el-tag v-if="scope.row.fasongzhuangtai==0" type="info">待发送</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==1" type="success">发送成功</el-tag>
						<el-tag v-else type="danger">发送失败</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongshijian"
					label="发送时间">
					<template #default="scope">
						{{scope.row.fasongshijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chongshicishu"
					label="重试次数">
					<template #default="scope">
						{{scope.row.chongshicishu}}/{{scope.row.zuidachongshicishu}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shibaiyuanyin"
					label="失败原因"
					show-overflow-tooltip>
					<template #default="scope">
						<span style="color: red;">{{scope.row.shibaiyuanyin}}</span>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chulizhuangtai"
					label="处理状态">
					<template #default="scope">
						<el-tag v-if="scope.row.chulizhuangtai==0" type="warning">未处理</el-tag>
						<el-tag v-else type="success">已处理</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="280" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" v-if=" btnAuth('tongzhijilu','查看')" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button class="edit_btn" type="primary" @click="editClick(scope.row.id)" v-if=" btnAuth('tongzhijilu','修改')">
							<i class="iconfont icon-xiugai5"></i>
							修改
						</el-button>
						<el-button class="del_btn" type="danger" @click="delClick(scope.row.id)"  v-if="btnAuth('tongzhijilu','删除')">
							<i class="iconfont icon-shanchu4"></i>
							删除
						</el-button>
						<el-button v-if="scope.row.fasongzhuangtai==2 && btnAuth('tongzhijilu','重试')" type="warning" size="small" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-refresh"></i>
							重试
						</el-button>
						<el-button v-if="scope.row.fasongzhuangtai==2 && scope.row.chulizhuangtai==0 && btnAuth('tongzhijilu','处理')" type="success" size="small" @click="chuliClick(scope.row)">
							<i class="iconfont icon-check"></i>
							处理
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<el-pagination
				background
				:layout="layouts.join(',')"
				:total="total"
				:page-size="listQuery.limit"
                v-model:current-page="listQuery.page"
				prev-text="上一页"
				next-text="下一页"
				:hide-on-single-page="false"
				:style='{}'
				:page-sizes="[10, 20, 30, 40, 50, 100]"
				@size-change="sizeChange"
				@current-change="currentChange"  />
		</div>
		<formModel ref="formRef" @formModelChange="formModelChange"></formModel>
		<!-- 处理弹窗 -->
		<el-dialog v-model="chuliVisible" title="处理通知记录" width="50%">
			<el-form :model="chuliForm" label-width="100px">
				<el-form-item label="处理备注">
					<el-input type="textarea" v-model="chuliForm.chulibeizhu" rows="4" placeholder="请输入处理备注"></el-input>
				</el-form-item>
			</el-form>
			<template #footer>
				<span class="formModel_btn_box">
					<el-button class="cancel_btn" @click="chuliVisible=false">取消</el-button>
					<el-button class="confirm_btn" type="primary" @click="chuliSubmit">确定</el-button>
				</span>
			</template>
		</el-dialog>
	</div>
</template>
<script setup>
	import axios from 'axios'
    import moment from "moment"
	import {
		reactive,
		ref,
		getCurrentInstance,
		nextTick,
		onMounted,
		watch,
		computed,
		inject
	} from 'vue'
	import {
		useRoute,
		useRouter
	} from 'vue-router'
	import {
		ElMessageBox
	} from 'element-plus'
	import {
		useStore
	} from 'vuex';
	const store = useStore()
	const user = computed(()=>store.getters['user/session'])
	const avatar = ref(store.state.user.avatar)
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	import formModel from './formModel.vue'
	//基础信息

	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	const route = useRoute()
	//基础信息
	onMounted(()=>{
		init()
	})
	//列表数据
	const list = ref(null)
	const table = ref(null)
	const listQuery = reactive({
		page: 1,
		limit: 20,
	})
	const searchQuery = reactive({
		yuyuebianhao: '',
		zhanghao: '',
		fasongzhuangtai: null,
		chulizhuangtai: null,
	})
	//分页
	const layouts = ref(["total","prev","pager","next","sizes","jumper"])
	const total = ref(0)
	const sizeChange = (size) => {
		listQuery.limit = size
		getList()
	}
	const currentChange = (page) => {
		listQuery.page = page
		getList()
	}
	//分页
	//权限
	const btnAuth = (e,a)=>{
		return context?.$toolUtil.isAuth(e,a)
	}
	const listLoading = ref(false)
	//列表
	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery))
		params['sort'] = 'id'
		params['order'] = 'desc'
		if (searchQuery.yuyuebianhao) params['yuyuebianhao'] = `%${searchQuery.yuyuebianhao}%`
		if (searchQuery.zhanghao) params['zhanghao'] = `%${searchQuery.zhanghao}%`
		if (searchQuery.fasongzhuangtai !== null && searchQuery.fasongzhuangtai !== '') params['fasongzhuangtai'] = searchQuery.fasongzhuangtai
		if (searchQuery.chulizhuangtai !== null && searchQuery.chulizhuangtai !== '') params['chulizhuangtai'] = searchQuery.chulizhuangtai
		context?.$http({
			url: `${tableName}/page`,
			method: 'get',
			params: params
		}).then(res => {
			listLoading.value = false
			list.value = res.data.data.list
			total.value = Number(res.data.data.total)
		})
	}
	const init = () => {
		getList()
	}
	const searchClick = () => {
		listQuery.page = 1
		getList()
	}
	//表单
	const formRef = ref(null)
	const formModelChange = () => {
		searchClick()
	}
	const addClick = () => {
		nextTick(()=>{
			formRef.value.init()
		})
	}
	const editClick = (id=null) => {
		nextTick(()=>{
			formRef.value.init(id,'edit')
		})
	}
	const infoClick = (id=null) => {
		nextTick(()=>{
			formRef.value.init(id,'info')
		})
	}
	//表单
	//多选
	const selRows = ref([])
	const handleSelectionChange = (e) => {
		selRows.value = e
	}
	//多选
	//列表某一行点击
	const listChange = (row) => {
		nextTick(()=>{
			// formRef.value.init(row.id,'info')
		})
	}
	//列表某一行点击
	//删除
	const delClick = (id) => {
		let ids = ref([])
		if (id) {
			ids.value = [id]
		} else {
			if (selRows.value.length) {
				for (let x in selRows.value) {
					ids.value.push(selRows.value[x].id)
				}
			} else {
				ElMessageBox.alert('请选择要删除的数据', '提示', {
					confirmButtonText: '确定',
				})
				return false
			}
		}
		ElMessageBox.confirm(`是否删除选中数据？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning',
		}).then(() => {
			context?.$http({
				url: `${tableName}/delete`,
				method: 'post',
				data: ids.value
			}).then(res => {
				context?.$toolUtil.message('删除成功', 'success')
				init()
			})
		}).catch(() => {})
	}
	//删除

	// 获取通知类型标签样式
	const getNotificationTypeTag = (type) => {
		switch(type) {
			case 1: return 'success'
			case 2: return 'warning'
			case 3: return 'danger'
			case 4: return 'primary'
			default: return 'info'
		}
	}

	// 重试发送
	const retryClick = (id) => {
		ElMessageBox.confirm(`确定要重试发送这条通知吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning',
		}).then(() => {
			context?.$http({
				url: `${tableName}/retry/${id}`,
				method: 'post'
			}).then(res => {
				if (res.data.code === 0) {
					context?.$toolUtil.message('重试成功', 'success')
					getList()
				} else {
					context?.$toolUtil.message(res.data.msg || '重试失败', 'error')
				}
			})
		}).catch(() => {})
	}

	// 批量重试
	const retryFailedClick = () => {
		if (!selRows.value.length) {
			ElMessageBox.alert('请选择要重试的数据', '提示', {
				confirmButtonText: '确定',
			})
			return false
		}
		const failedRows = selRows.value.filter(row => row.fasongzhuangtai === 2)
		if (!failedRows.length) {
			ElMessageBox.alert('选中的数据中不包含发送失败的通知', '提示', {
				confirmButtonText: '确定',
			})
			return false
		}
		ElMessageBox.confirm(`确定要批量重试选中的 ${failedRows.length} 条失败通知吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning',
		}).then(() => {
			let successCount = 0
			let failCount = 0
			const promises = failedRows.map(row => {
				return context?.$http({
					url: `${tableName}/retry/${row.id}`,
					method: 'post'
				}).then(res => {
					if (res.data.code === 0) {
						successCount++
					} else {
						failCount++
					}
				}).catch(() => {
					failCount++
				})
			})
			Promise.all(promises).then(() => {
				context?.$toolUtil.message(`批量重试完成，成功: ${successCount}，失败: ${failCount}`, 'success')
				getList()
			})
		}).catch(() => {})
	}

	// 处理
	const chuliVisible = ref(false)
	const chuliForm = reactive({
		id: null,
		chulibeizhu: ''
	})
	const chuliClick = (row) => {
		chuliForm.id = row.id
		chuliForm.chulibeizhu = ''
		chuliVisible.value = true
	}
	const chuliSubmit = () => {
		context?.$http({
			url: `${tableName}/chuli`,
			method: 'post',
			data: chuliForm
		}).then(res => {
			if (res.data.code === 0) {
				context?.$toolUtil.message('处理成功', 'success')
				chuliVisible.value = false
				getList()
			} else {
				context?.$toolUtil.message(res.data.msg || '处理失败', 'error')
			}
		})
	}
</script>
<style scoped lang="scss">
	// 搜索框样式
	.list_search_view {
		// 样式保持与其他页面一致
	}
</style>
