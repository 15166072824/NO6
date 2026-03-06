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
							<el-select v-model="searchQuery.fasongzhuangtai" placeholder="发送状态" clearable>
								<el-option label="待发送" :value="0"></el-option>
								<el-option label="发送成功" :value="1"></el-option>
								<el-option label="发送失败" :value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							接收状态：
						</div>
						<div class="search_box">
							<el-select v-model="searchQuery.jieshouzhuangtai" placeholder="接收状态" clearable>
								<el-option label="未确认" :value="0"></el-option>
								<el-option label="已接收" :value="1"></el-option>
								<el-option label="接收失败" :value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							处理状态：
						</div>
						<div class="search_box">
							<el-select v-model="searchQuery.chulizhuangtai" placeholder="处理状态" clearable>
								<el-option label="未处理" :value="0"></el-option>
								<el-option label="已处理" :value="1"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
						<el-button class="search_btn" type="warning" @click="statisticsClick()" size="small">统计</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="add_btn" type="success" @click="retryBatchClick" :disabled="selRows.length?false:true">
						<i class="iconfont icon-zhongshi"></i>
						批量重试
					</el-button>
					<el-button class="add_btn" type="warning" @click="handleBatchClick" :disabled="selRows.length?false:true">
						<i class="iconfont icon-chuli"></i>
						批量处理
					</el-button>
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)">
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
					prop="tongzhileixing"
					label="通知类型">
					<template #default="scope">
						<el-tag v-if="scope.row.tongzhileixing==1" type="success">预约成功通知</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==2" type="warning">就诊前一天提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==3" type="danger">就诊前一小时提醒</el-tag>
						<span v-else>未知类型</span>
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
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jihuatongzhishijian"
					label="计划通知时间">
					<template #default="scope">
						{{scope.row.jihuatongzhishijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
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
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongzhuangtai"
					label="发送状态">
					<template #default="scope">
						<el-tag v-if="scope.row.fasongzhuangtai==0" type="info">待发送</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==1" type="success">发送成功</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==2" type="danger">发送失败</el-tag>
						<span v-else>未知</span>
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
						<el-tag v-if="scope.row.jieshouzhuangtai==0" type="info">未确认</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==1" type="success">已接收</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==2" type="danger">接收失败</el-tag>
						<span v-else>未知</span>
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
					prop="chulizhuangtai"
					label="处理状态">
					<template #default="scope">
						<el-tag v-if="scope.row.chulizhuangtai==0" type="info">未处理</el-tag>
						<el-tag v-else-if="scope.row.chulizhuangtai==1" type="success">已处理</el-tag>
						<span v-else>未知</span>
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					align="left"
					header-align="left"
					prop="tongzhineirong"
					label="通知内容"
					show-overflow-tooltip>
					<template #default="scope">
						{{scope.row.tongzhineirong}}
					</template>
				</el-table-column>
				<el-table-column label="操作" width="300" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button v-if="scope.row.fasongzhuangtai==2" class="edit_btn" type="primary" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-zhongshi"></i>
							重试
						</el-button>
						<el-button v-if="(scope.row.fasongzhuangtai==2 || scope.row.jieshouzhuangtai==2) && scope.row.chulizhuangtai==0" 
							class="cross_btn" type="warning" @click="handleClick(scope.row)">
							<i class="iconfont icon-chuli"></i>
							处理
						</el-button>
						<el-button class="del_btn" type="danger" @click="delClick(scope.row.id)">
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
		<formModel ref="formRef" @formModelChange="formModelChange"></formModel>
		<!-- 统计弹窗 -->
		<el-dialog title="通知统计" v-model="statisticsVisible" width="600px">
			<div class="statistics-content">
				<el-row :gutter="20">
					<el-col :span="12">
						<div class="stat-item">
							<div class="stat-label">总通知数</div>
							<div class="stat-value">{{statisticsData.totalCount}}</div>
						</div>
					</el-col>
					<el-col :span="12">
						<div class="stat-item">
							<div class="stat-label">发送成功</div>
							<div class="stat-value success">{{statisticsData.successCount}}</div>
						</div>
					</el-col>
				</el-row>
				<el-row :gutter="20" style="margin-top: 20px;">
					<el-col :span="12">
						<div class="stat-item">
							<div class="stat-label">发送失败</div>
							<div class="stat-value danger">{{statisticsData.failedCount}}</div>
						</div>
					</el-col>
					<el-col :span="12">
						<div class="stat-item">
							<div class="stat-label">待发送</div>
							<div class="stat-value info">{{statisticsData.pendingCount}}</div>
						</div>
					</el-col>
				</el-row>
				<el-row :gutter="20" style="margin-top: 20px;">
					<el-col :span="12">
						<div class="stat-item">
							<div class="stat-label">待处理</div>
							<div class="stat-value warning">{{statisticsData.unhandledCount}}</div>
						</div>
					</el-col>
					<el-col :span="12">
						<div class="stat-item">
							<div class="stat-label">成功率</div>
							<div class="stat-value">{{successRate}}%</div>
						</div>
					</el-col>
				</el-row>
			</div>
		</el-dialog>
		<!-- 处理弹窗 -->
		<el-dialog title="处理通知记录" v-model="handleVisible" width="500px">
			<el-form :model="handleForm" label-width="80px">
				<el-form-item label="处理备注">
					<el-input type="textarea" v-model="handleForm.beizhu" rows="4" placeholder="请输入处理备注"></el-input>
				</el-form-item>
			</el-form>
			<template #footer>
				<span class="dialog-footer">
					<el-button @click="handleVisible = false">取消</el-button>
					<el-button type="primary" @click="handleSubmit">确定</el-button>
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
		if(searchQuery.value.yuyuebianhao&&searchQuery.value.yuyuebianhao!=''){
			params['yuyuebianhao'] = '%' + searchQuery.value.yuyuebianhao + '%'
		}
		if(searchQuery.value.zhanghao&&searchQuery.value.zhanghao!=''){
			params['zhanghao'] = '%' + searchQuery.value.zhanghao + '%'
		}
		if(searchQuery.value.fasongzhuangtai!==undefined&&searchQuery.value.fasongzhuangtai!==''){
			params['fasongzhuangtai'] = searchQuery.value.fasongzhuangtai
		}
		if(searchQuery.value.jieshouzhuangtai!==undefined&&searchQuery.value.jieshouzhuangtai!==''){
			params['jieshouzhuangtai'] = searchQuery.value.jieshouzhuangtai
		}
		if(searchQuery.value.chulizhuangtai!==undefined&&searchQuery.value.chulizhuangtai!==''){
			params['chulizhuangtai'] = searchQuery.value.chulizhuangtai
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
		else if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'info')
		}
	}
	// 重试发送
	const retryClick = (id) => {
		context.$http({
			url: `${tableName}/retry/${id}`,
			method: 'post'
		}).then(res => {
			if(res.data.code==0){
				context?.$toolUtil.message(res.data.msg, 'success')
				getList()
			}else{
				context?.$toolUtil.message(res.data.msg, 'error')
			}
		})
	}
	// 批量重试
	const retryBatchClick = () => {
		if(!selRows.value.length){
			return
		}
		let ids = []
		for (let x in selRows.value) {
			ids.push(selRows.value[x].id)
		}
		context.$http({
			url: `${tableName}/retryBatch`,
			method: 'post',
			data: ids
		}).then(res => {
			if(res.data.code==0){
				context?.$toolUtil.message(res.data.msg, 'success')
				getList()
			}else{
				context?.$toolUtil.message(res.data.msg, 'error')
			}
		})
	}
	// 处理
	const handleVisible = ref(false)
	const handleForm = ref({
		id: null,
		beizhu: ''
	})
	const handleClick = (row) => {
		handleForm.value.id = row.id
		handleForm.value.beizhu = ''
		handleVisible.value = true
	}
	const handleSubmit = () => {
		context.$http({
			url: `${tableName}/handle`,
			method: 'post',
			data: handleForm.value
		}).then(res => {
			if(res.data.code==0){
				context?.$toolUtil.message('处理成功', 'success')
				handleVisible.value = false
				getList()
			}else{
				context?.$toolUtil.message(res.data.msg, 'error')
			}
		})
	}
	// 批量处理
	const handleBatchClick = () => {
		if(!selRows.value.length){
			return
		}
		let ids = []
		for (let x in selRows.value) {
			ids.push(selRows.value[x].id)
		}
		ElMessageBox.prompt('请输入处理备注', '批量处理', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			inputType: 'textarea'
		}).then(({ value }) => {
			context.$http({
				url: `${tableName}/handleBatch`,
				method: 'post',
				data: {ids: ids, beizhu: value}
			}).then(res => {
				if(res.data.code==0){
					context?.$toolUtil.message(res.data.msg, 'success')
					getList()
				}else{
					context?.$toolUtil.message(res.data.msg, 'error')
				}
			})
		}).catch(() => {})
	}
	// 统计
	const statisticsVisible = ref(false)
	const statisticsData = ref({
		totalCount: 0,
		successCount: 0,
		failedCount: 0,
		pendingCount: 0,
		unhandledCount: 0
	})
	const successRate = computed(() => {
		if(statisticsData.value.totalCount==0) return 0
		return ((statisticsData.value.successCount / statisticsData.value.totalCount) * 100).toFixed(2)
	})
	const statisticsClick = () => {
		context.$http({
			url: `${tableName}/statistics`,
			method: 'get'
		}).then(res => {
			if(res.data.code==0){
				statisticsData.value = res.data.data
				statisticsVisible.value = true
			}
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
		.stat-item {
			background: #f5f7fa;
			padding: 20px;
			border-radius: 8px;
			text-align: center;
			.stat-label {
				font-size: 14px;
				color: #606266;
				margin-bottom: 10px;
			}
			.stat-value {
				font-size: 28px;
				font-weight: bold;
				color: #303133;
				&.success {
					color: #67c23a;
				}
				&.danger {
					color: #f56c6c;
				}
				&.warning {
					color: #e6a23c;
				}
				&.info {
					color: #909399;
				}
			}
		}
	}
</style>
