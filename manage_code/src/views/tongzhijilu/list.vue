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
							<el-select class="search_sel" clearable v-model="searchQuery.tongzhileixing" placeholder="通知类型">
								<el-option label="预约成功通知" :value="1"></el-option>
								<el-option label="就诊前24小时提醒" :value="2"></el-option>
								<el-option label="就诊前1小时提醒" :value="3"></el-option>
								<el-option label="就诊时间变更通知" :value="4"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							发送状态：
						</div>
						<div class="search_box">
							<el-select class="search_sel" clearable v-model="searchQuery.fasongzhuangtai" placeholder="发送状态">
								<el-option label="待发送" :value="0"></el-option>
								<el-option label="发送中" :value="1"></el-option>
								<el-option label="发送成功" :value="2"></el-option>
								<el-option label="发送失败" :value="3"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							处理状态：
						</div>
						<div class="search_box">
							<el-select class="search_sel" clearable v-model="searchQuery.chulizhuangtai" placeholder="处理状态">
								<el-option label="未处理" :value="0"></el-option>
								<el-option label="已处理" :value="1"></el-option>
								<el-option label="已忽略" :value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
						<el-button class="search_btn" @click="resetSearch()" size="small">重置</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="add_btn" type="success" @click="statisticsClick" v-if="btnAuth('tongzhijilu','统计')">
						<i class="iconfont icon-bar-chart--line"></i>
						发送统计
					</el-button>
					<el-button class="edit_btn" type="warning" @click="failedListClick" v-if="btnAuth('tongzhijilu','失败列表')">
						<i class="iconfont icon-warning1"></i>
						失败列表
					</el-button>
					<el-button class="edit_btn" type="primary" @click="batchRetryClick" :disabled="selRows.length?false:true" v-if="btnAuth('tongzhijilu','批量重试')">
						<i class="iconfont icon-refresh"></i>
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
				<el-table-column min-width="140" :resizable='true' :sortable='true' align="left" header-align="left" prop="yuyuebianhao" label="预约编号">
					<template #default="scope">{{scope.row.yuyuebianhao}}</template>
				</el-table-column>
				<el-table-column min-width="140" :resizable='true' :sortable='true' align="left" header-align="left" prop="yishengzhanghao" label="医生账号">
					<template #default="scope">{{scope.row.yishengzhanghao}}</template>
				</el-table-column>
				<el-table-column min-width="140" :resizable='true' :sortable='true' align="left" header-align="left" prop="zhanghao" label="用户账号">
					<template #default="scope">{{scope.row.zhanghao}}</template>
				</el-table-column>
				<el-table-column min-width="160" :resizable='true' :sortable='true' align="left" header-align="left" prop="tongzhileixing" label="通知类型">
					<template #default="scope">
						<el-tag v-if="scope.row.tongzhileixing==1" type="success">预约成功通知</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==2" type="warning">就诊前24小时提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==3" type="danger">就诊前1小时提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==4" type="info">就诊时间变更通知</el-tag>
						<span v-else>未知类型</span>
					</template>
				</el-table-column>
				<el-table-column min-width="200" :resizable='true' :sortable='true' align="left" header-align="left" prop="tongzhineirong" label="通知内容" show-overflow-tooltip>
					<template #default="scope">{{scope.row.tongzhineirong}}</template>
				</el-table-column>
				<el-table-column min-width="120" :resizable='true' :sortable='true' align="left" header-align="left" prop="fasongzhuangtai" label="发送状态">
					<template #default="scope">
						<el-tag v-if="scope.row.fasongzhuangtai==0" type="info">待发送</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==1" type="warning">发送中</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==2" type="success">发送成功</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==3" type="danger">发送失败</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="120" :resizable='true' :sortable='true' align="left" header-align="left" prop="jieshouzhuangtai" label="接收状态">
					<template #default="scope">
						<el-tag v-if="scope.row.jieshouzhuangtai==0" type="info">未接收</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==1" type="warning">已接收</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==2" type="success">已读</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140" :resizable='true' :sortable='true' align="left" header-align="left" prop="fasongshijian" label="发送时间">
					<template #default="scope">{{scope.row.fasongshijian}}</template>
				</el-table-column>
				<el-table-column min-width="100" :resizable='true' :sortable='true' align="left" header-align="left" prop="retrycount" label="重试次数">
					<template #default="scope">
						<el-tag v-if="scope.row.retrycount>0" :type="scope.row.retrycount>=3?'danger':'warning'">{{scope.row.retrycount}}</el-tag>
						<span v-else>0</span>
					</template>
				</el-table-column>
				<el-table-column min-width="120" :resizable='true' :sortable='true' align="left" header-align="left" prop="chulizhuangtai" label="处理状态">
					<template #default="scope">
						<el-tag v-if="scope.row.chulizhuangtai==0" type="info">未处理</el-tag>
						<el-tag v-else-if="scope.row.chulizhuangtai==1" type="success">已处理</el-tag>
						<el-tag v-else-if="scope.row.chulizhuangtai==2" type="warning">已忽略</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="200" :resizable='true' :sortable='true' align="left" header-align="left" prop="shibaiyuanyin" label="失败原因" show-overflow-tooltip>
					<template #default="scope">{{scope.row.shibaiyuanyin}}</template>
				</el-table-column>
				<el-table-column label="操作" width="300" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" v-if=" btnAuth('tongzhijilu','查看')" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button class="edit_btn" type="primary" v-if="scope.row.fasongzhuangtai==3 && btnAuth('tongzhijilu','重试')" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-refresh"></i>
							重试
						</el-button>
						<el-button class="edit_btn" type="warning" v-if="scope.row.fasongzhuangtai==3 && btnAuth('tongzhijilu','处理')" @click="handleClick(scope.row)">
							<i class="iconfont icon-edit"></i>
							处理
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

		<!-- 统计弹窗 -->
		<el-dialog title="发送统计" v-model="statisticsVisible" width="600px">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-card class="box-card">
						<div class="statistic-item">
							<div class="statistic-value">{{statistics.total}}</div>
							<div class="statistic-label">总通知数</div>
						</div>
					</el-card>
				</el-col>
				<el-col :span="12">
					<el-card class="box-card">
						<div class="statistic-item">
							<div class="statistic-value" style="color: #67C23A;">{{statistics.success}}</div>
							<div class="statistic-label">发送成功</div>
						</div>
					</el-card>
				</el-col>
			</el-row>
			<el-row :gutter="20" style="margin-top: 20px;">
				<el-col :span="8">
					<el-card class="box-card">
						<div class="statistic-item">
							<div class="statistic-value" style="color: #909399;">{{statistics.pending}}</div>
							<div class="statistic-label">待发送</div>
						</div>
					</el-card>
				</el-col>
				<el-col :span="8">
					<el-card class="box-card">
						<div class="statistic-item">
							<div class="statistic-value" style="color: #E6A23C;">{{statistics.sending}}</div>
							<div class="statistic-label">发送中</div>
						</div>
					</el-card>
				</el-col>
				<el-col :span="8">
					<el-card class="box-card">
						<div class="statistic-item">
							<div class="statistic-value" style="color: #F56C6C;">{{statistics.failed}}</div>
							<div class="statistic-label">发送失败</div>
						</div>
					</el-card>
				</el-col>
			</el-row>
		</el-dialog>

		<!-- 处理弹窗 -->
		<el-dialog title="处理通知记录" v-model="handleVisible" width="500px">
			<el-form :model="handleForm" label-width="100px">
				<el-form-item label="处理状态">
					<el-radio-group v-model="handleForm.chulizhuangtai">
						<el-radio :label="1">已处理</el-radio>
						<el-radio :label="2">已忽略</el-radio>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="处理备注">
					<el-input type="textarea" v-model="handleForm.chulibeizhu" rows="4" placeholder="请输入处理备注"></el-input>
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="handleVisible = false">取消</el-button>
				<el-button type="primary" @click="submitHandle">确定</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup>
import axios from 'axios'
import moment from "moment"
import { reactive, ref, getCurrentInstance, nextTick, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useStore } from 'vuex';

const store = useStore()
const route = useRoute()
const router = useRouter()
const context = getCurrentInstance()?.appContext.config.globalProperties

const tableName = 'tongzhijilu'
const tableNameId = ref(0)

// 列表数据
const list = ref([])
const listLoading = ref(false)
const total = ref(0)
const listQuery = reactive({
	page: 1,
	limit: 10
})

// 搜索条件
const searchQuery = reactive({
	yuyuebianhao: '',
	zhanghao: '',
	tongzhileixing: null,
	fasongzhuangtai: null,
	chulizhuangtai: null
})

// 选中的行
const selRows = ref([])

// 统计弹窗
const statisticsVisible = ref(false)
const statistics = reactive({
	total: 0,
	pending: 0,
	sending: 0,
	success: 0,
	failed: 0
})

// 处理弹窗
const handleVisible = ref(false)
const handleForm = reactive({
	id: null,
	chulizhuangtai: 1,
	chulibeizhu: ''
})

const layouts = ref([
	"total",
	"prev",
	"pager",
	"next",
	"sizes",
	"jumper",
])

onMounted(() => {
	getList()
})

// 获取列表
const getList = () => {
	listLoading.value = true
	let params = JSON.parse(JSON.stringify(listQuery))
	params['sort'] = 'id'
	params['order'] = 'desc'
	
	// 添加搜索条件
	if (searchQuery.yuyuebianhao) {
		params['yuyuebianhao'] = `%${searchQuery.yuyuebianhao}%`
	}
	if (searchQuery.zhanghao) {
		params['zhanghao'] = `%${searchQuery.zhanghao}%`
	}
	if (searchQuery.tongzhileixing !== null && searchQuery.tongzhileixing !== '') {
		params['tongzhileixing'] = searchQuery.tongzhileixing
	}
	if (searchQuery.fasongzhuangtai !== null && searchQuery.fasongzhuangtai !== '') {
		params['fasongzhuangtai'] = searchQuery.fasongzhuangtai
	}
	if (searchQuery.chulizhuangtai !== null && searchQuery.chulizhuangtai !== '') {
		params['chulizhuangtai'] = searchQuery.chulizhuangtai
	}

	context?.$http({
		url: `/${tableName}/page`,
		method: 'get',
		params: params
	}).then(res => {
		listLoading.value = false
		list.value = res.data.data.list
		total.value = res.data.data.total
	})
}

// 搜索
const searchClick = () => {
	listQuery.page = 1
	getList()
}

// 重置搜索
const resetSearch = () => {
	searchQuery.yuyuebianhao = ''
	searchQuery.zhanghao = ''
	searchQuery.tongzhileixing = null
	searchQuery.fasongzhuangtai = null
	searchQuery.chulizhuangtai = null
	listQuery.page = 1
	getList()
}

// 选择行
const handleSelectionChange = (selection) => {
	selRows.value = selection
}

// 分页
const sizeChange = (size) => {
	listQuery.limit = size
	getList()
}

const currentChange = (page) => {
	listQuery.page = page
	getList()
}

// 查看
const infoClick = (id) => {
	router.push(`${tableName}Detail?id=${id}`)
}

// 删除
const delClick = (id) => {
	let ids = id ? [id] : selRows.value.map(item => item.id)
	ElMessageBox.confirm('是否确认删除？').then(() => {
		context?.$http({
			url: `/${tableName}/delete`,
			method: 'post',
			data: ids
		}).then(res => {
			ElMessage.success('删除成功')
			getList()
		})
	}).catch(() => {})
}

// 统计
const statisticsClick = () => {
	context?.$http({
		url: `/${tableName}/statistics/send`,
		method: 'get'
	}).then(res => {
		Object.assign(statistics, res.data.data)
		statisticsVisible.value = true
	})
}

// 失败列表
const failedListClick = () => {
	searchQuery.fasongzhuangtai = 3
	searchQuery.chulizhuangtai = 0
	listQuery.page = 1
	getList()
}

// 重试
const retryClick = (id) => {
	context?.$http({
		url: `/${tableName}/batchRetry`,
		method: 'post',
		data: [id]
	}).then(res => {
		ElMessage.success('重试成功')
		getList()
	})
}

// 批量重试
const batchRetryClick = () => {
	let ids = selRows.value.map(item => item.id)
	if (ids.length === 0) {
		ElMessage.warning('请选择要重试的记录')
		return
	}
	context?.$http({
		url: `/${tableName}/batchRetry`,
		method: 'post',
		data: ids
	}).then(res => {
		ElMessage.success('批量重试成功')
		getList()
	})
}

// 处理
const handleClick = (row) => {
	handleForm.id = row.id
	handleForm.chulizhuangtai = 1
	handleForm.chulibeizhu = ''
	handleVisible.value = true
}

// 提交处理
const submitHandle = () => {
	context?.$http({
		url: `/${tableName}/handle/${handleForm.id}`,
		method: 'get',
		params: {
			chulizhuangtai: handleForm.chulizhuangtai,
			chulibeizhu: handleForm.chulibeizhu
		}
	}).then(res => {
		ElMessage.success('处理成功')
		handleVisible.value = false
		getList()
	})
}

// 权限判断
const btnAuth = (tableName, auth) => {
	return true
}

const listChange = (row) => {
	nextTick(() => {
		// context?.$refs.table.toggleRowSelection(row);
	})
}
</script>

<style scoped>
.statistic-item {
	text-align: center;
	padding: 20px;
}
.statistic-value {
	font-size: 32px;
	font-weight: bold;
	color: #303133;
	margin-bottom: 10px;
}
.statistic-label {
	font-size: 14px;
	color: #909399;
}
</style>
