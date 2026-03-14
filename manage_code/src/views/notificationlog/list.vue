<template>
	<div class="center_view">
		<el-form :inline="true" class="form_view">
			<el-form-item label="通知 ID">
				<el-input v-model="searchForm.notificationId" placeholder="请输入通知 ID" clearable></el-input>
			</el-form-item>
			<el-form-item label="通知类型">
				<el-select v-model="searchForm.notificationType" placeholder="请选择通知类型" clearable>
					<el-option label="24 小时前提醒" value="REMIND_24H"></el-option>
					<el-option label="1 小时前提醒" value="REMIND_1H"></el-option>
					<el-option label="医生诊前提醒" value="DOCTOR_REMIND"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="发送状态">
				<el-select v-model="searchForm.sendStatus" placeholder="请选择发送状态" clearable>
					<el-option label="待发送" :value="0"></el-option>
					<el-option label="已发送" :value="1"></el-option>
					<el-option label="发送失败" :value="-1"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="searchClick">查询</el-button>
				<el-button type="success" @click="addClick">新增</el-button>
				<el-button type="danger" @click="delClick">删除</el-button>
			</el-form-item>
		</el-form>
		<el-table :data="list" border class="list_table" @selection-change="handleSelectionChange">
			<el-table-column type="selection" width="55"></el-table-column>
			<el-table-column prop="notificationId" label="通知 ID" width="180"></el-table-column>
			<el-table-column prop="notificationType" label="通知类型" width="120">
				<template #default="scope">
					<el-tag v-if="scope.row.notificationType=='REMIND_24H'" type="warning">24 小时前提醒</el-tag>
					<el-tag v-else-if="scope.row.notificationType=='REMIND_1H'" type="success">1 小时前提醒</el-tag>
					<el-tag v-else-if="scope.row.notificationType=='DOCTOR_REMIND'" type="info">医生诊前提醒</el-tag>
					<el-tag v-else>{{scope.row.notificationType}}</el-tag>
				</template>
			</el-table-column>
			<el-table-column prop="recipientName" label="接收者姓名" width="100"></el-table-column>
			<el-table-column prop="recipientPhone" label="接收手机" width="120"></el-table-column>
			<el-table-column prop="content" label="通知内容" min-width="300" show-overflow-tooltip></el-table-column>
			<el-table-column prop="sendStatus" label="发送状态" width="100">
				<template #default="scope">
					<el-tag v-if="scope.row.sendStatus==1" type="success">已发送</el-tag>
					<el-tag v-else-if="scope.row.sendStatus==0" type="warning">待发送</el-tag>
					<el-tag v-else-if="scope.row.sendStatus==-1" type="danger">失败</el-tag>
				</template>
			</el-table-column>
			<el-table-column prop="retryCount" label="重试次数" width="80"></el-table-column>
			<el-table-column prop="scheduledTime" label="计划时间" width="160"></el-table-column>
			<el-table-column prop="sendTime" label="发送时间" width="160"></el-table-column>
			<el-table-column label="操作" width="150" fixed="right">
				<template #default="scope">
					<el-button type="primary" size="small" @click="infoClick(scope.row.id)">详情</el-button>
					<el-button v-if="scope.row.sendStatus==-1" type="warning" size="small" @click="retryClick(scope.row.id)">重试</el-button>
				</template>
			</el-table-column>
		</el-table>
		<el-pagination
			background
			layout="total,prev,pager,next,sizes,jumper"
			:current-page="listQuery.page"
			:page-size="listQuery.limit"
			:total="total"
			@size-change="sizeChange"
			@current-change="currentChange"
		></el-pagination>
		<formModel ref="formRef" @formModelChange="formModelChange"></formModel>
	</div>
</template>

<script setup>
import { reactive, ref, getCurrentInstance } from 'vue'
import formModel from './formModel.vue'

const context = getCurrentInstance()?.appContext.config.globalProperties
const tableName = 'notificationlog'
const formName = '通知日志'

const list = ref([])
const listQuery = reactive({
	page: 1,
	limit: 10,
	sort: 'id',
	order: 'desc'
})
const searchForm = reactive({
	notificationId: '',
	notificationType: '',
	sendStatus: ''
})
const total = ref(0)
const selRows = ref([])
const formRef = ref(null)

const getList = () => {
	let params = { ...listQuery }
	Object.keys(searchForm).forEach(key => {
		if (searchForm[key] !== '' && searchForm[key] !== null) {
			params[key] = searchForm[key]
		}
	})
	context?.$http({
		url: `${tableName}/page`,
		method: 'get',
		params: params
	}).then(res => {
		list.value = res.data.data.list
		total.value = res.data.data.total
	})
}

const searchClick = () => {
	listQuery.page = 1
	getList()
}

const handleSelectionChange = (e) => {
	selRows.value = e
}

const addClick = () => {
	formRef.value.init()
}

const delClick = () => {
	if (!selRows.value.length) {
		context?.$toolUtil.message('请选择要删除的数据', 'warning')
		return
	}
	context?.$toolUtil.ElMessageBox.confirm(`确定删除选中${formName}?`, '提示', {
		confirmButtonText: '确定',
		cancelButtonText: '取消',
		type: 'warning'
	}).then(() => {
		let ids = selRows.value.map(item => item.id)
		context?.$http({
			url: `${tableName}/delete`,
			method: 'post',
			data: ids
		}).then(res => {
			context?.$toolUtil.message('删除成功', 'success', () => {
				getList()
			})
		})
	}).catch(() => {})
}

const infoClick = (id) => {
	formRef.value.init(id, 'info')
}

const retryClick = (id) => {
	context?.$toolUtil.ElMessageBox.confirm('确定重试该通知？', '提示', {
		confirmButtonText: '确定',
		cancelButtonText: '取消',
		type: 'warning'
	}).then(() => {
		context?.$http({
			url: `${tableName}/retry/${id}`,
			method: 'post'
		}).then(res => {
			context?.$toolUtil.message(res.data.msg || '已加入重试队列', 'success', () => {
				getList()
			})
		})
	}).catch(() => {})
}

const formModelChange = () => {
	searchClick()
}

const sizeChange = (size) => {
	listQuery.limit = size
	getList()
}

const currentChange = (page) => {
	listQuery.page = page
	getList()
}

getList()
</script>

<style lang="scss" scoped>
.center_view {
	padding: 20px;
	background: #fff;
}
.form_view {
	margin-bottom: 20px;
}
.list_table {
	width: 100%;
}
</style>
