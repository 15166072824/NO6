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
							接收状态：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.jieshouzhuangtai"
								placeholder="接收状态"
								>
								<el-option label="待发送" value="待发送"></el-option>
								<el-option label="发送成功" value="发送成功"></el-option>
								<el-option label="发送失败" value="发送失败"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							最终状态：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.zuizhongzhuangtai"
								placeholder="最终状态"
								>
								<el-option label="处理中" value="处理中"></el-option>
								<el-option label="成功" value="成功"></el-option>
								<el-option label="失败" value="失败"></el-option>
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
					<el-button class="statis_btn" type="warning" @click="statisticsClick" v-if="btnAuth('tongzhijilu','统计')">
						<i class="iconfont icon-bar-chart--line"></i>
						通知统计
					</el-button>
					<el-button class="retry_btn" type="success" :disabled="selRows.length?false:true" @click="retryBatchClick" v-if="btnAuth('tongzhijilu','重试')">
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
					prop="tongzhibianhao"
					label="通知编号">
					<template #default="scope">
						{{scope.row.tongzhibianhao}}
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
					prop="tongzhileixing"
					label="通知类型">
					<template #default="scope">
						<el-tag v-if="scope.row.tongzhileixing=='预约成功'" type="success">{{scope.row.tongzhileixing}}</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing=='就诊前一天提醒'" type="warning">{{scope.row.tongzhileixing}}</el-tag>
						<el-tag v-else type="info">{{scope.row.tongzhileixing}}</el-tag>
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
					prop="fasongshijian"
					label="发送时间">
					<template #default="scope">
						{{scope.row.fasongshijian}}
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
						<el-tag v-if="scope.row.jieshouzhuangtai=='发送成功'" type="success">{{scope.row.jieshouzhuangtai}}</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai=='发送失败'" type="danger">{{scope.row.jieshouzhuangtai}}</el-tag>
						<el-tag v-else type="info">{{scope.row.jieshouzhuangtai}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chongshicishu"
					label="重试次数">
					<template #default="scope">
						{{scope.row.chongshicishu}}
					</template>
				</el-table-column>
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="zuizhongzhuangtai"
					label="最终状态">
					<template #default="scope">
						<el-tag v-if="scope.row.zuizhongzhuangtai=='成功'" type="success">{{scope.row.zuizhongzhuangtai}}</el-tag>
						<el-tag v-else-if="scope.row.zuizhongzhuangtai=='失败'" type="danger">{{scope.row.zuizhongzhuangtai}}</el-tag>
						<el-tag v-else type="warning">{{scope.row.zuizhongzhuangtai}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="250" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" v-if=" btnAuth('tongzhijilu','查看')" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button class="retry_btn" type="success" v-if="scope.row.jieshouzhuangtai=='发送失败' && btnAuth('tongzhijilu','重试')" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-refresh"></i>
							重试
						</el-button>
						<el-button class="handle_btn" type="warning" v-if="scope.row.jieshouzhuangtai=='发送失败' && btnAuth('tongzhijilu','处理')" @click="handleClick(scope.row)">
							<i class="iconfont icon-edit"></i>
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
		
		<!-- 统计弹窗 -->
		<el-dialog v-model="statisticsVisible" title="通知统计" width="50%">
			<div class="statistics-content">
				<el-row :gutter="20">
					<el-col :span="12">
						<div class="stat-card">
							<div class="stat-title">总通知数</div>
							<div class="stat-value">{{statisticsData.totalCount}}</div>
						</div>
					</el-col>
					<el-col :span="12">
						<div class="stat-card">
							<div class="stat-title">发送成功</div>
							<div class="stat-value success">{{statisticsData.successCount}}</div>
						</div>
					</el-col>
				</el-row>
				<el-row :gutter="20" style="margin-top: 20px;">
					<el-col :span="12">
						<div class="stat-card">
							<div class="stat-title">发送失败</div>
							<div class="stat-value danger">{{statisticsData.failCount}}</div>
						</div>
					</el-col>
					<el-col :span="12">
						<div class="stat-card">
							<div class="stat-title">成功率</div>
							<div class="stat-value">{{statisticsData.successRate}}</div>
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
		
		<!-- 处理弹窗 -->
		<el-dialog v-model="handleVisible" title="处理通知记录" width="50%">
			<el-form :model="handleForm" label-width="100px">
				<el-form-item label="最终状态">
					<el-select v-model="handleForm.zuizhongzhuangtai" placeholder="请选择最终状态">
						<el-option label="成功" value="成功"></el-option>
						<el-option label="失败" value="失败"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="处理备注">
					<el-input type="textarea" v-model="handleForm.chulibeizhu" placeholder="请输入处理备注"></el-input>
				</el-form-item>
			</el-form>
			<template #footer>
				<span class="formModel_btn_box">
					<el-button class="cancel_btn" @click="handleVisible=false">取消</el-button>
					<el-button class="confirm_btn" type="primary" @click="handleSubmit">提交</el-button>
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
		if(searchQuery.value.yuyuebianhao && searchQuery.value.yuyuebianhao!=''){
			params['yuyuebianhao'] = '%' + searchQuery.value.yuyuebianhao + '%'
		}
		if(searchQuery.value.zhanghao && searchQuery.value.zhanghao!=''){
			params['zhanghao'] = '%' + searchQuery.value.zhanghao + '%'
		}
		if(searchQuery.value.jieshouzhuangtai && searchQuery.value.jieshouzhuangtai!=''){
			params['jieshouzhuangtai'] = searchQuery.value.jieshouzhuangtai
		}
		if(searchQuery.value.zuizhongzhuangtai && searchQuery.value.zuizhongzhuangtai!=''){
			params['zuizhongzhuangtai'] = searchQuery.value.zuizhongzhuangtai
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
	//表单
	const formRef = ref(null)
	const formModelChange=()=>{
		searchClick()
	}
	const infoClick = (id=null)=>{
		if(id){
			formRef.value.init(id,'info')
		}
	}

	// 统计
	const statisticsVisible = ref(false)
	const statisticsData = ref({
		totalCount: 0,
		successCount: 0,
		failCount: 0,
		pendingCount: 0,
		successRate: '0%'
	})
	const statisticsClick = () => {
		context.$http({
			url: `${tableName}/statistics`,
			method: 'get'
		}).then(res => {
			statisticsData.value = res.data.data
			statisticsVisible.value = true
		})
	}

	// 重试发送
	const retryClick = (id) => {
		context.$http({
			url: `${tableName}/retry/${id}`,
			method: 'post'
		}).then(res => {
			context?.$toolUtil.message(res.data.msg || '重试成功', 'success')
			getList()
		}).catch(err => {
			context?.$toolUtil.message(err.response?.data?.msg || '重试失败', 'error')
		})
	}

	// 批量重试
	const retryBatchClick = () => {
		if(selRows.value.length === 0) {
			context?.$toolUtil.message('请选择要重试的记录', 'warning')
			return
		}
		let ids = []
		for(let row of selRows.value) {
			ids.push(row.id)
		}
		context.$http({
			url: `${tableName}/retryBatch`,
			method: 'post',
			data: ids
		}).then(res => {
			context?.$toolUtil.message(res.data.msg || '批量重试成功', 'success')
			getList()
		}).catch(err => {
			context?.$toolUtil.message(err.response?.data?.msg || '批量重试失败', 'error')
		})
	}

	// 处理
	const handleVisible = ref(false)
	const handleForm = ref({
		id: null,
		zuizhongzhuangtai: '',
		chulibeizhu: ''
	})
	const handleClick = (row) => {
		handleForm.value = {
			id: row.id,
			zuizhongzhuangtai: row.zuizhongzhuangtai || '',
			chulibeizhu: row.chulibeizhu || ''
		}
		handleVisible.value = true
	}
	const handleSubmit = () => {
		context.$http({
			url: `${tableName}/handle`,
			method: 'post',
			data: handleForm.value
		}).then(res => {
			context?.$toolUtil.message('处理成功', 'success')
			handleVisible.value = false
			getList()
		}).catch(err => {
			context?.$toolUtil.message(err.response?.data?.msg || '处理失败', 'error')
		})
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
	}
	.stat-card {
		background: #f5f7fa;
		border-radius: 8px;
		padding: 20px;
		text-align: center;
	}
	.stat-title {
		font-size: 14px;
		color: #606266;
		margin-bottom: 10px;
	}
	.stat-value {
		font-size: 28px;
		font-weight: bold;
		color: #303133;
	}
	.stat-value.success {
		color: #67c23a;
	}
	.stat-value.danger {
		color: #f56c6c;
	}
</style>
