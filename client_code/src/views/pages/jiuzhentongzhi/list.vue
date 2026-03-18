<template>
	<div class="main">
		<div class="main_box">
			<div class="main_title">
				就诊通知
			</div>
			<div class="main_box_list">
				<div class="main_box_top">
					<div class="main_box_search">
						<div class="main_box_search_item">
							<div class="search_label">
								医生账号：
							</div>
							<el-input class="search_inp" v-model="searchQuery.yishengzhanghao" placeholder="医生账号"
								clearable>
							</el-input>
						</div>
						<div class="main_box_search_item">
							<div class="search_label">
								发送状态：
							</div>
							<el-select class="search_sel" v-model="searchQuery.fasongzhuangtai" placeholder="发送状态" clearable>
								<el-option label="待发送" value="0"></el-option>
								<el-option label="发送中" value="1"></el-option>
								<el-option label="发送成功" value="2"></el-option>
								<el-option label="发送失败" value="3"></el-option>
							</el-select>
						</div>
						<div class="main_box_search_item">
							<el-button class="search_btn" type="primary" @click="searchClick()">搜索</el-button>
						</div>
					</div>
				</div>
				<div class="main_box_table">
					<el-table
						v-loading="listLoading"
						border
						:stripe='true'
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
							prop="dianhua"
							label="电话">
							<template #default="scope">
								{{scope.row.dianhua}}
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
							prop="tongzhishijian"
							label="通知时间">
							<template #default="scope">
								{{scope.row.tongzhishijian}}
							</template>
						</el-table-column>
						<el-table-column min-width="140"
							:resizable='true'
							:sortable='true'
							align="left"
							header-align="left"
							prop="shouji"
							label="手机">
							<template #default="scope">
								{{scope.row.shouji}}
							</template>
						</el-table-column>
						<el-table-column min-width="200"
							:resizable='true'
							:sortable='true'
							align="left"
							header-align="left"
							prop="tongzhibeizhu"
							label="通知备注">
							<template #default="scope">
								{{scope.row.tongzhibeizhu}}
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
								<el-tag v-if="scope.row.fasongzhuangtai=='0'" type="info">待发送</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai=='1'" type="warning">发送中</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai=='2'" type="success">发送成功</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai=='3'" type="danger">发送失败</el-tag>
								<el-tag v-else type="info">未知</el-tag>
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
								<el-tag v-if="scope.row.jieshouzhuangtai=='0'" type="info">未接收</el-tag>
								<el-tag v-else-if="scope.row.jieshouzhuangtai=='1'" type="success">已接收</el-tag>
								<el-tag v-else-if="scope.row.jieshouzhuangtai=='2'" type="success">已读</el-tag>
								<el-tag v-else type="info">未知</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="200" :resizable='true' :sortable='true' align="left" header-align="left">
							<template #default="scope">
								<el-button class="view_btn" type="info" @click="infoClick(scope.row.id)">
									<i class="iconfont icon-sousuo2"></i>
									查看
								</el-button>
								<el-button class="confirm_btn" v-if="scope.row.jieshouzhuangtai!='2'" type="success" @click="markAsRead(scope.row.id)">
									<i class="iconfont icon-xuanzhong1"></i>
									标记已读
								</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>
				<div class="main_box_pagination">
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
						@current-change="currentChange" />
				</div>
			</div>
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

	const tableName = 'jiuzhentongzhi'
	const formName = '就诊通知'
	const route = useRoute()
	//基础信息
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
	//列表数据
	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery.value))
		params['sort'] = 'id'
		params['order'] = 'desc'
		if(searchQuery.value.yishengzhanghao&&searchQuery.value.yishengzhanghao!=''){
			params['yishengzhanghao'] = '%' + searchQuery.value.yishengzhanghao + '%'
		}
		if(searchQuery.value.fasongzhuangtai&&searchQuery.value.fasongzhuangtai!=''){
			params['fasongzhuangtai'] = searchQuery.value.fasongzhuangtai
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
	}
	//标记已读
	const markAsRead = (id) => {
		context.$http({
			url: `${tableName}/markAsRead/${id}`,
			method: 'post'
		}).then(res => {
			if(res.data.code == 0) {
				context?.$toolUtil.message('标记已读成功', 'success')
				getList()
			} else {
				context?.$toolUtil.message(res.data.msg || '标记已读失败', 'error')
			}
		}).catch(() => {
			context?.$toolUtil.message('标记已读失败', 'error')
		})
	}
	//初始化
	const init = () => {
		getList()
	}
	init()
</script>
<style lang="scss" scoped>
	// 主盒子
	.main {
		// 列表盒子
		.main_box {
			// 标题
			.main_title {
			}
			// 列表区域
			.main_box_list {
				// 上方按钮区域
				.main_box_top {
					// 搜索盒子
					.main_box_search {
						// 搜索item
						.main_box_search_item {
							// label
							.search_label {
							}
							// 输入框
							.search_inp {
							}
							// 下拉框
							.search_sel {
							}
							// 按钮
							.search_btn {
							}
							// 按钮悬浮
							.search_btn:hover {
							}
						}
					}
				}
				// 表格区域
				.main_box_table {
					// 表格
					:deep(.el-table) {
						// 表头
						.el-table__header-wrapper {
							th {
							}
						}
						// 表体
						.el-table__body-wrapper {
							tr {
								td {
								}
							}
						}
					}
				}
				// 分页区域
				.main_box_pagination {
					// 总页码
					:deep(.el-pagination__total) {
					}
					// 上一页
					:deep(.btn-prev) {
					}
					// 下一页
					:deep(.btn-next) {
					}
					// 页码
					:deep(.el-pager) {
						.number {
						}
						.number:hover {
						}
						.number.is-active {
						}
					}
				}
			}
		}
	}
</style>
