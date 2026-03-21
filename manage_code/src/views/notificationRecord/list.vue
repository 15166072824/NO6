<template>
	<div>
		<div class="center_view">
			<div class="list_search_view">
				<el-form :model="searchQuery" class="search_form" >
					<div class="search_view">
						<div class="search_label">
							通知类型：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.notificationType" placeholder="通知类型"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							接收人：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.recipient" placeholder="接收人"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							状态：
						</div>
						<div class="search_box">
							<el-select class="search_inp" v-model="searchQuery.status" placeholder="状态" clearable>
								<el-option label="待发送" value="pending"></el-option>
								<el-option label="成功" value="success"></el-option>
								<el-option label="失败" value="failed"></el-option>
								<el-option label="最终失败" value="failed_final"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view">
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
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="notificationType"
					label="通知类型">
					<template #default="scope">
						{{scope.row.notificationType}}
					</template>
				</el-table-column>
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="recipient"
					label="接收人">
					<template #default="scope">
						{{scope.row.recipient}}
					</template>
				</el-table-column>
				<el-table-column min-width="120"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="phone"
					label="手机号">
					<template #default="scope">
						{{scope.row.phone}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="content"
					label="通知内容">
					<template #default="scope">
						{{scope.row.content}}
					</template>
				</el-table-column>
				<el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="status"
					label="状态">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 'pending'" type="info">待发送</el-tag>
						<el-tag v-else-if="scope.row.status === 'success'" type="success">成功</el-tag>
						<el-tag v-else-if="scope.row.status === 'failed'" type="warning">失败</el-tag>
						<el-tag v-else-if="scope.row.status === 'failed_final'" type="danger">最终失败</el-tag>
						<el-tag v-else>{{scope.row.status}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="retryCount"
					label="重试次数">
					<template #default="scope">
						{{scope.row.retryCount}}/{{scope.row.maxRetryCount}}
					</template>
				</el-table-column>
				<el-table-column min-width="150"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="sendTime"
					label="发送时间">
					<template #default="scope">
						{{scope.row.sendTime}}
					</template>
				</el-table-column>
				<el-table-column min-width="150"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="lastRetryTime"
					label="最后重试时间">
					<template #default="scope">
						{{scope.row.lastRetryTime}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="errorMessage"
					label="错误信息">
					<template #default="scope">
						{{scope.row.errorMessage}}
					</template>
				</el-table-column>
				<el-table-column label="操作" width="250" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button v-if="scope.row.status === 'failed'" class="retry_btn" type="success" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-xiugai5"></i>
							重试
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

	const tableName = 'notificationRecord'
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
		if(searchQuery.value.notificationType&&searchQuery.value.notificationType!=''){
			params['notificationType'] = '%' + searchQuery.value.notificationType + '%'
		}
		if(searchQuery.value.recipient&&searchQuery.value.recipient!=''){
			params['recipient'] = '%' + searchQuery.value.recipient + '%'
		}
		if(searchQuery.value.status&&searchQuery.value.status!=''){
			params['status'] = searchQuery.value.status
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
	//重试
	const retryClick = (id) => {
		ElMessageBox.confirm(`是否重试发送该通知`, '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context.$http({
				url: `${tableName}/retry/${id}`,
				method: 'post'
			}).then(res => {
				if (res.code === 0) {
					context?.$toolUtil.message(res.msg, 'success',()=>{
						getList()
					})
				} else {
					context?.$toolUtil.message(res.msg, 'error',()=>{
						getList()
					})
				}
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
	// 表单
	//初始化
	const init = () => {
		getList()
	}
	init()
</script>
<style lang="scss" scoped>
	.list_search_view {
		.search_form {
			.search_view {
				.search_label {
				}
				.search_box {
					:deep(.search_inp) {
					}
				}
			}
			.search_btn_view {
				.search_btn {
				}
				.search_btn:hover {
				}
			}
		}
		.btn_view {
			:deep(.el-button--default){
			}
			:deep(.el-button--default:hover){
			}
			:deep(.el-button--danger){
			}
			:deep(.el-button--danger:hover){
			}
		}
	}
	.el-table {
		:deep(.el-table__header-wrapper) {
			thead {
				tr {
					th {
						.cell {
						}
					}
				}
			}
		}
		:deep(.el-table__body-wrapper) {
			tbody {
				tr {
					td {
						.cell {
							.el-button--primary {
							}
							.el-button--primary:hover {
							}
							.el-button--info {
							}
							.el-button--info:hover {
							}
							.el-button--danger {
							}
							.el-button--danger:hover {
							}
							.el-button--success {
							}
							.el-button--success:hover {
							}
							.el-button--warning {
							}
							.el-button--warning:hover {
							}
						}
					}
				}
				tr:hover {
					td {
					}
				}
			}
		}
	}
	.el-pagination {
		:deep(.el-pagination__total) {
		}
		:deep(.btn-prev) {
		}
		:deep(.btn-next) {
		}
		:deep(.btn-prev:disabled) {
		}
		:deep(.btn-next:disabled) {
		}
		:deep(.el-pager) {
			.number {
			}
			.number:hover {
			}
			.number.is-active {
			}
		}
		:deep(.el-pagination__sizes) {
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 28px;
			height: 28px;
			.el-select {
			}
		}
		:deep(.el-pagination__jump) {
			.el-input {
			}
		}
	}
</style>
