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
							<el-select v-model="searchQuery.fasongzhuangtai" placeholder="请选择发送状态" clearable>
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
							<el-select v-model="searchQuery.jieshouzhuangtai" placeholder="请选择接收状态" clearable>
								<el-option label="未接收" :value="0"></el-option>
								<el-option label="已接收" :value="1"></el-option>
								<el-option label="已读" :value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							处理状态：
						</div>
						<div class="search_box">
							<el-select v-model="searchQuery.chulizhuangtai" placeholder="请选择处理状态" clearable>
								<el-option label="未处理" :value="0"></el-option>
								<el-option label="处理中" :value="1"></el-option>
								<el-option label="已处理" :value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
						<el-button class="reset_btn" @click="resetClick()" size="small">重置</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="add_btn" type="success" @click="addClick" v-if="btnAuth('tongzhijilu','新增')">
						<i class="iconfont icon-xinzeng1"></i>
						新增
					</el-button>
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('tongzhijilu','删除')">
						<i class="iconfont icon-shanchu4"></i>
						删除
					</el-button>
					<el-button class="retry_btn" type="warning" :disabled="selRows.length?false:true" @click="retryClick()">
						<i class="iconfont icon-shuaxin"></i>
						重试发送
					</el-button>
					<el-button class="retry_all_btn" type="info" @click="retryAllClick()">
						<i class="iconfont icon-shuaxin"></i>
						批量重试所有失败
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
					prop="tongzhileixing"
					label="通知类型">
					<template #default="scope">
						<el-tag v-if="scope.row.tongzhileixing==1" type="success">预约成功通知</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==2" type="warning">就诊前24小时提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==3" type="warning">就诊前1小时提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==4" type="danger">就诊前15分钟提醒</el-tag>
						<span v-else>未知类型</span>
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
					prop="zhanghao"
					label="用户账号">
					<template #default="scope">
						{{scope.row.zhanghao}}
					</template>
				</el-table-column>
				<el-table-column min-width="120"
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
				<el-table-column min-width="100"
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
				<el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jieshouzhuangtai"
					label="接收状态">
					<template #default="scope">
						<el-tag v-if="scope.row.jieshouzhuangtai==0" type="info">未接收</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==1" type="warning">已接收</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==2" type="success">已读</el-tag>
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
						<el-tag v-if="scope.row.chongshicishu==0" type="info">{{scope.row.chongshicishu}}</el-tag>
						<el-tag v-else-if="scope.row.chongshicishu<3" type="warning">{{scope.row.chongshicishu}}</el-tag>
						<el-tag v-else type="danger">{{scope.row.chongshicishu}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="150"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shibaiyuanyin"
					label="失败原因"
					show-overflow-tooltip>
					<template #default="scope">
						{{scope.row.shibaiyuanyin}}
					</template>
				</el-table-column>
				<el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chulizhuangtai"
					label="处理状态">
					<template #default="scope">
						<el-tag v-if="scope.row.chulizhuangtai==0" type="info">未处理</el-tag>
						<el-tag v-else-if="scope.row.chulizhuangtai==1" type="warning">处理中</el-tag>
						<el-tag v-else-if="scope.row.chulizhuangtai==2" type="success">已处理</el-tag>
						<span v-else>未知</span>
					</template>
				</el-table-column>
				<el-table-column min-width="150"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chulibeizhu"
					label="处理备注"
					show-overflow-tooltip>
					<template #default="scope">
						{{scope.row.chulibeizhu}}
					</template>
				</el-table-column>
				<el-table-column label="操作" width="250" :resizable='true' :sortable='true' align="left" header-align="left">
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
						<el-button v-if="scope.row.fasongzhuangtai==2" class="retry_btn" type="warning" @click="retrySingle(scope.row.id)">
							<i class="iconfont icon-shuaxin"></i>
							重试
						</el-button>
						<el-button v-if="scope.row.fasongzhuangtai==2 && scope.row.chulizhuangtai!=2" class="handle_btn" type="success" @click="handleClick(scope.row)">
							<i class="iconfont icon-wancheng"></i>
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
		<!-- 处理对话框 -->
		<el-dialog v-model="handleVisible" title="处理通知记录" width="500px">
			<el-form :model="handleForm" label-width="80px">
				<el-form-item label="处理备注">
					<el-input type="textarea" v-model="handleForm.chulibeizhu" rows="4" placeholder="请输入处理备注"></el-input>
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="handleVisible = false">取消</el-button>
				<el-button type="primary" @click="handleSubmit">确定</el-button>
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
			//table.value.clearSelection()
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
	//重置搜索
	const resetClick = () => {
		searchQuery.value = {}
		getList()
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
	const formModelChange = () =>{
		getList()
	}
	const addClick = () =>{
		nextTick(()=>{
			formRef.value.init()
		})
	}
	const editClick = (id) =>{
		nextTick(()=>{
			formRef.value.init(id,'edit')
		})
	}
	const infoClick = (id) =>{
		nextTick(()=>{
			formRef.value.init(id,'info')
		})
	}
	//重试发送
	const retryClick = () => {
		if (!selRows.value.length) {
			context?.$toolUtil.message('请选择要重试的记录', 'warning')
			return
		}
		let ids = []
		for (let x in selRows.value) {
			ids.push(selRows.value[x].id)
		}
		ElMessageBox.confirm('是否重试发送选中的通知？', '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context.$http({
				url: `${tableName}/retry`,
				method: 'post',
				data: ids
			}).then(res => {
				context?.$toolUtil.message(res.data.msg, 'success',()=>{
					getList()
				})
			})
		}).catch(_ => {})
	}
	//重试单条
	const retrySingle = (id) => {
		ElMessageBox.confirm('是否重试发送该通知？', '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context.$http({
				url: `${tableName}/retry`,
				method: 'post',
				data: [id]
			}).then(res => {
				context?.$toolUtil.message(res.data.msg, 'success',()=>{
					getList()
				})
			})
		}).catch(_ => {})
	}
	//批量重试所有失败
	const retryAllClick = () => {
		ElMessageBox.confirm('是否批量重试所有失败的通知？', '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context.$http({
				url: `${tableName}/retryAll`,
				method: 'post'
			}).then(res => {
				context?.$toolUtil.message(res.data.msg, 'success',()=>{
					getList()
				})
			})
		}).catch(_ => {})
	}
	//处理对话框
	const handleVisible = ref(false)
	const handleForm = ref({
		id: null,
		chulibeizhu: ''
	})
	const currentRow = ref(null)
	//处理按钮点击
	const handleClick = (row) => {
		currentRow.value = row
		handleForm.value.id = row.id
		handleForm.value.chulibeizhu = row.chulibeizhu || ''
		handleVisible.value = true
	}
	//处理提交
	const handleSubmit = () => {
		context.$http({
			url: `${tableName}/handle`,
			method: 'post',
			data: handleForm.value
		}).then(res => {
			context?.$toolUtil.message('处理成功', 'success',()=>{
				handleVisible.value = false
				getList()
			})
		})
	}
</script>
<style scoped>
	.retry_btn {
		margin-left: 5px;
	}
	.retry_all_btn {
		margin-left: 5px;
	}
	.handle_btn {
		margin-left: 5px;
	}
</style>
