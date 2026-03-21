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
							通知类型：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.tongzhileixing"
								placeholder="通知类型"
								>
								<el-option v-for="item in typeList" :label="item.label" :value="item.value"></el-option>
							</el-select>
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
								<el-option v-for="item in sendStatusList" :label="item.label" :value="item.value"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							接收状态：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.jieshouzhuangtai"
								placeholder="接收状态"
								>
								<el-option v-for="item in receiveStatusList" :label="item.label" :value="item.value"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="statis_btn" type="warning" @click="statisticsClick()">
						<i class="iconfont icon-bar-chart--line"></i>
						统计信息
					</el-button>
					<el-button class="retry_btn" type="success" :disabled="selRows.length?false:true" @click="retryBatchClick()">
						<i class="iconfont icon-xiugai5"></i>
						批量重试
					</el-button>
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('tongzhijilu','删除')">
						<i class="iconfont icon-shanchu4"></i>
						删除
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
					prop="tongzhileixing"
					label="通知类型">
					<template #default="scope">
						<el-tag :type="getTypeTagType(scope.row.tongzhileixing)">
							{{getTypeLabel(scope.row.tongzhileixing)}}
						</el-tag>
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
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongzhuangtai"
					label="发送状态">
					<template #default="scope">
						<el-tag :type="getSendStatusTagType(scope.row.fasongzhuangtai)">
							{{getSendStatusLabel(scope.row.fasongzhuangtai)}}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jieshouzhuangtai"
					label="接收状态">
					<template #default="scope">
						<el-tag :type="getReceiveStatusTagType(scope.row.jieshouzhuangtai)">
							{{getReceiveStatusLabel(scope.row.jieshouzhuangtai)}}
						</el-tag>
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
						<el-tag :type="scope.row.chongshicishu >= 3 ? 'danger' : 'info'">
							{{scope.row.chongshicishu}}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="160"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jihuafasongshijian"
					label="计划发送时间">
					<template #default="scope">
						{{scope.row.jihuafasongshijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="160"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shijifasongshijian"
					label="实际发送时间">
					<template #default="scope">
						{{scope.row.shijifasongshijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="160"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shibaiyuanyin"
					label="失败原因"
					show-overflow-tooltip>
					<template #default="scope">
						<span style="color: #f56c6c;">{{scope.row.shibaiyuanyin}}</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="200" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" v-if=" btnAuth('tongzhijilu','查看')" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button class="retry_btn" type="success" v-if="scope.row.fasongzhuangtai == 2" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-xiugai5"></i>
							重试
						</el-button>
						<el-button class="del_btn" type="danger" @click="delClick(scope.row.id)"  v-if="btnAuth('tongzhijilu','删除')">
							<i class="iconfont icon-shanchu4"></i>
							删除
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

		<!-- 统计信息弹窗 -->
		<el-dialog v-model="statisticsVisible" title="通知统计信息" width="50%">
			<div class="statistics-content">
				<el-row :gutter="20">
					<el-col :span="6">
						<div class="stat-item pending">
							<div class="stat-value">{{statistics.pendingCount}}</div>
							<div class="stat-label">待发送</div>
						</div>
					</el-col>
					<el-col :span="6">
						<div class="stat-item success">
							<div class="stat-value">{{statistics.successCount}}</div>
							<div class="stat-label">发送成功</div>
						</div>
					</el-col>
					<el-col :span="6">
						<div class="stat-item fail">
							<div class="stat-value">{{statistics.failCount}}</div>
							<div class="stat-label">发送失败</div>
						</div>
					</el-col>
					<el-col :span="6">
						<div class="stat-item retry">
							<div class="stat-value">{{statistics.retryCount}}</div>
							<div class="stat-label">需重试</div>
						</div>
					</el-col>
				</el-row>
			</div>
			<template #footer>
				<span class="formModel_btn_box">
					<el-button class="cancel_btn" @click="statisticsVisible=false">关闭</el-button>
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
	//基础信息

	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	const route = useRoute()
	//基础信息
	onMounted(()=>{
		getTypeList()
		getSendStatusList()
		getReceiveStatusList()
	})
	//列表数据
	const list = ref(null)
	const table = ref(null)
	const listQuery = ref({
		page: 1,
		limit: 10,
		sort: 'id',
		order: 'desc'
	})
	const searchQuery = ref({})
	const selRows = ref([])
	const listLoading = ref(false)
	const listChange = (row) =>{
		nextTick(()=>{
			table.value.toggleRowSelection(row)
		})
	}
	//列表
	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery.value))
		params['sort'] = 'id'
		params['order'] = 'desc'
		if(searchQuery.value.yuyuebianhao && searchQuery.value.yuyuebianhao != ''){
			params['yuyuebianhao'] = '%' + searchQuery.value.yuyuebianhao + '%'
		}
		if(searchQuery.value.zhanghao && searchQuery.value.zhanghao != ''){
			params['zhanghao'] = '%' + searchQuery.value.zhanghao + '%'
		}
		if(searchQuery.value.tongzhileixing !== undefined && searchQuery.value.tongzhileixing !== ''){
			params['tongzhileixing'] = searchQuery.value.tongzhileixing
		}
		if(searchQuery.value.fasongzhuangtai !== undefined && searchQuery.value.fasongzhuangtai !== ''){
			params['fasongzhuangtai'] = searchQuery.value.fasongzhuangtai
		}
		if(searchQuery.value.jieshouzhuangtai !== undefined && searchQuery.value.jieshouzhuangtai !== ''){
			params['jieshouzhuangtai'] = searchQuery.value.jieshouzhuangtai
		}
		context.$http({
			url: `${tableName}/page`,
			method: 'get',
			params: params
		}).then(res => {
			listLoading.value = false
			list.value = res.data.data.list
			total.value = Number(res.data.data.total)
		})
	}
	//删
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
				return false
			}
		}
		ElMessageBox.confirm(`是否删除选中${formName}`, '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context.$http({
				url: `${tableName}/delete`,
				method: 'post',
				data: ids.value
			}).then(res => {
				context?.$toolUtil.message('删除成功', 'success',()=>{
					getList()
				})
			})
		}).catch(_ => {})
	}
	//多选
	const handleSelectionChange = (e) => {
		selRows.value = e
	}
	//列表数据
	//分页
	const total = ref(0)
	const layouts = ref(["total","prev","pager","next","sizes","jumper"])
	const sizeChange = (size) => {
		listQuery.value.limit = size
		getList()
	}
	const currentChange = (page) => {
		listQuery.value.page = page
		getList()
	}
	//分页
	//权限验证
	const btnAuth = (e,a)=>{
		return context?.$toolUtil.isAuth(e,a)
	}
	//搜索
	const searchClick = () => {
		listQuery.value.page = 1
		getList()
	}

	// 通知类型
	const typeList = ref([])
	const getTypeList = () => {
		context.$http({
			url: `${tableName}/typeList`,
			method: 'get'
		}).then(res => {
			typeList.value = res.data.data
		})
	}
	const getTypeLabel = (value) => {
		const item = typeList.value.find(item => item.value === value)
		return item ? item.label : value
	}
	const getTypeTagType = (value) => {
		switch(value) {
			case 1: return 'success'
			case 2: return 'warning'
			case 3: return 'danger'
			case 4: return 'primary'
			default: return 'info'
		}
	}

	// 发送状态
	const sendStatusList = ref([])
	const getSendStatusList = () => {
		context.$http({
			url: `${tableName}/sendStatusList`,
			method: 'get'
		}).then(res => {
			sendStatusList.value = res.data.data
		})
	}
	const getSendStatusLabel = (value) => {
		const item = sendStatusList.value.find(item => item.value === value)
		return item ? item.label : value
	}
	const getSendStatusTagType = (value) => {
		switch(value) {
			case 0: return 'info'
			case 1: return 'success'
			case 2: return 'danger'
			default: return 'info'
		}
	}

	// 接收状态
	const receiveStatusList = ref([])
	const getReceiveStatusList = () => {
		context.$http({
			url: `${tableName}/receiveStatusList`,
			method: 'get'
		}).then(res => {
			receiveStatusList.value = res.data.data
		})
	}
	const getReceiveStatusLabel = (value) => {
		const item = receiveStatusList.value.find(item => item.value === value)
		return item ? item.label : value
	}
	const getReceiveStatusTagType = (value) => {
		switch(value) {
			case 0: return 'info'
			case 1: return 'warning'
			case 2: return 'success'
			default: return 'info'
		}
	}

	// 统计信息
	const statisticsVisible = ref(false)
	const statistics = ref({
		pendingCount: 0,
		successCount: 0,
		failCount: 0,
		retryCount: 0
	})
	const statisticsClick = () => {
		context.$http({
			url: `${tableName}/statistics`,
			method: 'get'
		}).then(res => {
			statistics.value = res.data.data
			statisticsVisible.value = true
		})
	}

	// 重试发送
	const retryClick = (id) => {
		ElMessageBox.confirm('确定要重试发送该通知吗？', '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning'
		}).then(() => {
			context.$http({
				url: `${tableName}/retry/${id}`,
				method: 'post'
			}).then(res => {
				context?.$toolUtil.message(res.data.msg || '重试成功', 'success',()=>{
					getList()
				})
			})
		}).catch(_ => {})
	}

	// 批量重试
	const retryBatchClick = () => {
		if (!selRows.value.length) {
			context?.$toolUtil.message('请选择要重试的记录', 'error')
			return
		}
		const ids = selRows.value.filter(row => row.fasongzhuangtai == 2).map(row => row.id)
		if (!ids.length) {
			context?.$toolUtil.message('选中的记录中没有发送失败的', 'error')
			return
		}
		ElMessageBox.confirm(`确定要批量重试选中的 ${ids.length} 条失败通知吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning'
		}).then(() => {
			context.$http({
				url: `${tableName}/retryBatch`,
				method: 'post',
				data: ids
			}).then(res => {
				context?.$toolUtil.message(res.data.msg || '批量重试完成', 'success',()=>{
					getList()
				})
			})
		}).catch(_ => {})
	}

	//初始化
	const init = () => {
		getList()
	}
	init()
</script>
<style lang="scss" scoped>
	.statistics-content {
		padding: 20px;
		.stat-item {
			text-align: center;
			padding: 20px;
			border-radius: 8px;
			color: #fff;
			.stat-value {
				font-size: 32px;
				font-weight: bold;
				margin-bottom: 10px;
			}
			.stat-label {
				font-size: 14px;
			}
			&.pending {
				background: #909399;
			}
			&.success {
				background: #67c23a;
			}
			&.fail {
				background: #f56c6c;
			}
			&.retry {
				background: #e6a23c;
			}
		}
	}
</style>
