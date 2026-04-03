<template>
	<div>
		<div class="center_view">
			<div class="list_search_view">
				<el-form :model="searchQuery" class="search_form" >
					<div class="search_view">
						<div class="search_label">
							通知编号：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.tongzhibianhao" placeholder="通知编号"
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
								<el-option v-for="item in fasongzhuangtaiList" :label="item" :value="item"></el-option>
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
								<el-option v-for="item in chulizhuangtaiList" :label="item" :value="item"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="retry_btn" type="warning" :disabled="selRows.length?false:true" @click="batchRetryClick" v-if="btnAuth('tongzhisongjilu','重试')">
						<i class="iconfont icon-refresh"></i>
						批量重试
					</el-button>
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('tongzhisongjilu','删除')">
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
				v-if="btnAuth('tongzhisongjilu','查看')"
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
					prop="shouji"
					label="手机号">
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
						<el-tag :type="getTongzhiTypeTag(scope.row.tongzhileixing)">{{scope.row.tongzhileixing}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhineirong"
					label="通知内容">
					<template #default="scope">
						<el-tooltip :content="scope.row.tongzhineirong" placement="top">
							<div class="content-ellipsis">{{scope.row.tongzhineirong}}</div>
						</el-tooltip>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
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
						<el-tag :type="getFasongStatusTag(scope.row.fasongzhuangtai)">{{scope.row.fasongzhuangtai}}</el-tag>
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
						<el-tag :type="getJieshouStatusTag(scope.row.jieshouzhuangtai)">{{scope.row.jieshouzhuangtai}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="zhongcishu"
					label="重试次数">
					<template #default="scope">
						{{scope.row.zhongcishu}}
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
						<el-tag :type="getChuliStatusTag(scope.row.chulizhuangtai)">{{scope.row.chulizhuangtai}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chuliren"
					label="处理人">
					<template #default="scope">
						{{scope.row.chuliren}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chulishijian"
					label="处理时间">
					<template #default="scope">
						{{scope.row.chulishijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="cuowuxinxi"
					label="错误信息">
					<template #default="scope">
						<el-tooltip :content="scope.row.cuowuxinxi" placement="top">
							<div class="content-ellipsis">{{scope.row.cuowuxinxi}}</div>
						</el-tooltip>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="300" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" v-if=" btnAuth('tongzhisongjilu','查看')" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button class="retry_btn" type="warning" v-if="scope.row.fasongzhuangtai=='发送失败' && btnAuth('tongzhisongjilu','重试')" @click="retryClick(scope.row)">
							<i class="iconfont icon-refresh"></i>
							重试
						</el-button>
						<el-button class="chuli_btn" type="primary" v-if="scope.row.chulizhuangtai=='未处理' && btnAuth('tongzhisongjilu','处理')" @click="chuliClick(scope.row)">
							<i class="iconfont icon-edit"></i>
							处理
						</el-button>
						<el-button class="del_btn" type="danger" @click="delClick(scope.row.id)"  v-if="btnAuth('tongzhisongjilu','删除')">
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
		<el-dialog v-model="chuliVisible" title="处理通知记录" width="50%">
			<el-form :model="chuliForm" label-width="100px">
				<el-form-item label="处理状态">
					<el-select v-model="chuliForm.chulizhuangtai" placeholder="请选择处理状态">
						<el-option label="已处理" value="已处理"></el-option>
						<el-option label="已忽略" value="已忽略"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="处理备注">
					<el-input type="textarea" v-model="chuliForm.chulibeizhu" placeholder="请输入处理备注"></el-input>
				</el-form-item>
			</el-form>
			<template #footer>
				<span class="dialog-footer">
					<el-button @click="chuliVisible = false">取消</el-button>
					<el-button type="primary" @click="chuliSubmit">确定</el-button>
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

	const tableName = 'tongzhisongjilu'
	const formName = '通知发送记录'
	const route = useRoute()

	onMounted(()=>{
	})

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

	const fasongzhuangtaiList = ref(['待发送','发送中','发送成功','发送失败'])
	const chulizhuangtaiList = ref(['未处理','已处理','已忽略'])

	const getTongzhiTypeTag = (type) => {
		const map = {
			'预约成功': 'success',
			'就诊前1天': 'warning',
			'就诊前2小时': 'danger',
			'就诊前30分钟': 'danger'
		}
		return map[type] || 'info'
	}

	const getFasongStatusTag = (status) => {
		const map = {
			'待发送': 'info',
			'发送中': 'warning',
			'发送成功': 'success',
			'发送失败': 'danger'
		}
		return map[status] || 'info'
	}

	const getJieshouStatusTag = (status) => {
		const map = {
			'未知': 'info',
			'已接收': 'success',
			'未接收': 'danger'
		}
		return map[status] || 'info'
	}

	const getChuliStatusTag = (status) => {
		const map = {
			'未处理': 'warning',
			'已处理': 'success',
			'已忽略': 'info'
		}
		return map[status] || 'info'
	}

	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery.value))
		params['sort'] = 'id'
		params['order'] = 'desc'
		if(searchQuery.value.tongzhibianhao&&searchQuery.value.tongzhibianhao!=''){
			params['tongzhibianhao'] = '%' + searchQuery.value.tongzhibianhao + '%'
		}
		if(searchQuery.value.zhanghao&&searchQuery.value.zhanghao!=''){
			params['zhanghao'] = '%' + searchQuery.value.zhanghao + '%'
		}
		if(searchQuery.value.fasongzhuangtai&&searchQuery.value.fasongzhuangtai!=''){
			params['fasongzhuangtai'] = searchQuery.value.fasongzhuangtai
		}
		if(searchQuery.value.chulizhuangtai&&searchQuery.value.chulizhuangtai!=''){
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

	const handleSelectionChange = (e) => {
		selRows.value = e
	}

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

	const btnAuth = (e,a)=>{
		return context?.$toolUtil.isAuth(e,a)
	}

	const searchClick = () => {
		listQuery.value.page = 1
		getList()
	}

	const formRef = ref(null)
	const formModelChange=()=>{
		searchClick()
	}
	const addClick = ()=>{
		formRef.value.init()
	}
	const editClick = (id=null)=>{
		if(id){
			formRef.value.init(id,'edit')
			return
		}
		if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'edit')
		}
	}

	const infoClick = (id=null)=>{
		if(id){
			formRef.value.init(id,'info')
		}
		else if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'info')
		}
	}

	const retryClick = (row) => {
		ElMessageBox.confirm('确定要重试发送该通知吗？', '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning'
		}).then(() => {
			context.$http({
				url: `${tableName}/retry/${row.id}`,
				method: 'post'
			}).then(res => {
				if(res.data.code==0){
					context?.$toolUtil.message(res.data.msg, 'success')
					getList()
				}else{
					context?.$toolUtil.message(res.data.msg, 'error')
				}
			})
		}).catch(_ => {})
	}

	const batchRetryClick = () => {
		if(!selRows.value.length){
			context?.$toolUtil.message('请选择要重试的记录', 'error')
			return
		}
		const ids = selRows.value.map(row => row.id)
		ElMessageBox.confirm('确定要批量重试选中的通知吗？', '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning'
		}).then(() => {
			context.$http({
				url: `${tableName}/batchRetry`,
				method: 'post',
				data: ids
			}).then(res => {
				if(res.data.code==0){
					context?.$toolUtil.message(`批量重试完成，成功：${res.data.successCount}，失败：${res.data.failCount}`, 'success')
					getList()
				}else{
					context?.$toolUtil.message(res.data.msg, 'error')
				}
			})
		}).catch(_ => {})
	}

	const chuliVisible = ref(false)
	const chuliForm = ref({
		id: null,
		chulizhuangtai: '',
		chulibeizhu: ''
	})

	const chuliClick = (row) => {
		chuliForm.value = {
			id: row.id,
			chulizhuangtai: '已处理',
			chulibeizhu: ''
		}
		chuliVisible.value = true
	}

	const chuliSubmit = () => {
		context.$http({
			url: `${tableName}/chuli`,
			method: 'post',
			data: chuliForm.value
		}).then(res => {
			if(res.data.code==0){
				context?.$toolUtil.message('处理成功', 'success')
				chuliVisible.value = false
				getList()
			}else{
				context?.$toolUtil.message(res.data.msg, 'error')
			}
		})
	}

	const init = () => {
		getList()
	}
	init()
</script>

<style lang="scss" scoped>
	.content-ellipsis {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		max-width: 200px;
	}
</style>
