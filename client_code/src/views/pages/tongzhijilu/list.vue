<template>
	<div class="list-page" :style='{}'>
        <div class="breadcrumb-wrapper" style="width: 100%;">
            <div class="bread_view">
                <el-breadcrumb separator="Ξ" class="breadcrumb">
                    <el-breadcrumb-item class="first_breadcrumb" :to="{ path: '/' }">首页</el-breadcrumb-item>
                    <el-breadcrumb-item class="second_breadcrumb" v-for="(item,index) in breadList" :key="index">{{item.name}}</el-breadcrumb-item>
                </el-breadcrumb>
            </div>
            <div class="back_view" v-if="centerType">
                <el-button class="back_btn" @click="backClick" type="primary">返回</el-button>
            </div>
        </div>
		<el-form :inline="true" :model="searchQuery" class="list_search">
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
						<el-option label="发送成功" value="1"></el-option>
						<el-option label="发送失败" value="2"></el-option>
						<el-option label="已处理" value="3"></el-option>
					</el-select>
				</div>
			</div>
			<div class="search_view">
				<div class="search_label">
					接收状态：
				</div>
				<div class="search_box">
					<el-select v-model="searchQuery.jieshouzhuangtai" placeholder="接收状态" clearable>
						<el-option label="未接收" value="0"></el-option>
						<el-option label="已接收" value="1"></el-option>
						<el-option label="已读" value="2"></el-option>
					</el-select>
				</div>
			</div>
			<div class="search_btn_view">
				<el-button class="search_btn" type="primary" @click="searchClick">搜索</el-button>
				<el-button class="add_btn" type="success" v-if="btnAuth('tongzhijilu','新增')" @click="addClick">新增</el-button>
				<el-button class="batch_retry_btn" type="warning" v-if="btnAuth('tongzhijilu','批量重试')" @click="batchRetryClick">批量重试</el-button>
			</div>
		</el-form>
		<div class="page_list">
			<div class="data_box">
                <div class="table_view">
					<el-table v-loading="listLoading" class="data_table" :data="list" border :row-style="{'cursor':'pointer'}"
						@row-click="tableDetailClick" :stripe='true' @selection-change="handleSelectionChange">
						<el-table-column :resizable='true' align="left" header-align="left" type="selection" width="55" />
						<el-table-column label="序号" width="120" :resizable='true' align="left" header-align="left">
							<template #default="scope">{{ (listQuery.page-1)*listQuery.limit+scope.$index + 1}}</template>
						</el-table-column>
						<el-table-column label="预约编号" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.yuyuebianhao}}
							</template>
						</el-table-column>
						<el-table-column label="医生账号" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.yishengzhanghao}}
							</template>
						</el-table-column>
						<el-table-column label="用户账号" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.zhanghao}}
							</template>
						</el-table-column>
						<el-table-column label="通知类型" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								<el-tag v-if="scope.row.tongzhileixing == 1" type="success">预约成功通知</el-tag>
								<el-tag v-if="scope.row.tongzhileixing == 2" type="warning">就诊前24小时提醒</el-tag>
								<el-tag v-if="scope.row.tongzhileixing == 3" type="danger">就诊前1小时提醒</el-tag>
								<el-tag v-if="scope.row.tongzhileixing == 4" type="info">就诊当天提醒</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="通知内容" :resizable='true' align="left" header-align="left" show-overflow-tooltip>
							<template #default="scope">
								{{scope.row.tongzhineirong}}
							</template>
						</el-table-column>
						<el-table-column label="计划发送时间" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.jihuafasongshijian}}
							</template>
						</el-table-column>
						<el-table-column label="实际发送时间" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.shijifasongshijian}}
							</template>
						</el-table-column>
						<el-table-column label="发送状态" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								<el-tag type="success" v-if="scope.row.fasongzhuangtai==1">发送成功</el-tag>
								<el-tag type="danger" v-if="scope.row.fasongzhuangtai==2">发送失败</el-tag>
								<el-tag type="info" v-if="scope.row.fasongzhuangtai==3">已处理</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="接收状态" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								<el-tag type="info" v-if="scope.row.jieshouzhuangtai==0">未接收</el-tag>
								<el-tag type="warning" v-if="scope.row.jieshouzhuangtai==1">已接收</el-tag>
								<el-tag type="success" v-if="scope.row.jieshouzhuangtai==2">已读</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="重试次数" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.chongshicishu}}
							</template>
						</el-table-column>
						<el-table-column label="失败原因" :resizable='true' align="left" header-align="left" show-overflow-tooltip>
							<template #default="scope">
								{{scope.row.shibaiyuanyin}}
							</template>
						</el-table-column>
						<el-table-column label="操作" :resizable='true' align="left" header-align="left" width="280">
							<template #default="scope">
								<el-button 
									v-if="scope.row.fasongzhuangtai==2 && btnAuth('tongzhijilu','重试')" 
									type="warning" 
									size="small"
									@click.stop="retryClick(scope.row.id)">
									重试
								</el-button>
								<el-button 
									v-if="scope.row.fasongzhuangtai==2 && btnAuth('tongzhijilu','标记已处理')" 
									type="info" 
									size="small"
									@click.stop="markHandledClick(scope.row.id)">
									标记已处理
								</el-button>
								<el-button 
									v-if="scope.row.jieshouzhuangtai!=2 && btnAuth('tongzhijilu','标记已读')" 
									type="success" 
									size="small"
									@click.stop="markReadClick(scope.row.id)">
									标记已读
								</el-button>
							</template>
						</el-table-column>
					</el-table>
                </div>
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
					@size-change="sizeChange"
					@current-change="currentChange"/>
			</div>
		</div>
		<el-dialog v-model="preViewVisible" :title="'查看大图'" width="40%" destroy-on-close>
            <div style="text-align:center">
                <img :src="preViewUrl" style="max-width: 100%;" alt="">
            </div>
		</el-dialog>
	</div>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance,
		nextTick,
        computed,
	} from 'vue';
	import {
		useRoute,
		useRouter
	} from 'vue-router';
    import {
        useStore
    } from 'vuex';
    const store = useStore()
    const user = computed(()=>store.getters['user/session'])
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const router = useRouter()
	const route = useRoute()
	//基础信息
	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	//基础信息
	const breadList = ref([{
		name: formName
	}])
	const list = ref([])
	const listQuery = ref({
		page: 1,
		limit: 20,
	})
	const total = ref(0)
	const listLoading = ref(false)
	const selectedIds = ref([])
	//权限验证
	const btnAuth = (e,a)=>{
		if(centerType.value){
			return context?.$toolUtil.isBackAuth(e,a)
		}else{
			return context?.$toolUtil.isAuth(e,a)
		}
	}
	const addClick = () => {
		router.push('/index/tongzhijiluAdd')
	}
	//判断是否从个人中心跳转
	const centerType = ref(false)
	//返回
	const backClick = () => {
		router.push(`/index/${context?.$toolUtil.storageGet('frontSessionTable')}Center`)
	}
	//搜索
	const searchQuery = ref({})
	//下拉列表
	const searchClick = () => {
		listQuery.value.page = 1
		getList()
	}
	//分页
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
	//列表
	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery.value))
		if(searchQuery.value.yuyuebianhao&&searchQuery.value.yuyuebianhao!=''){
			params.yuyuebianhao = '%' + searchQuery.value.yuyuebianhao + '%'
		}
		if(searchQuery.value.zhanghao&&searchQuery.value.zhanghao!=''){
			params.zhanghao = '%' + searchQuery.value.zhanghao + '%'
		}
		if(searchQuery.value.fasongzhuangtai&&searchQuery.value.fasongzhuangtai!=''){
			params.fasongzhuangtai = searchQuery.value.fasongzhuangtai
		}
		if(searchQuery.value.jieshouzhuangtai&&searchQuery.value.jieshouzhuangtai!=''){
			params.jieshouzhuangtai = searchQuery.value.jieshouzhuangtai
		}
		context?.$http({
			url: `${tableName}/${centerType.value?'page':'list'}`,
			method: 'get',
			params: params
		}).then(res => {
			listLoading.value = false
			list.value = res.data.data.list
			total.value = Number(res.data.data.total)
		})
	}
	const tableDetailClick = (row) => {
		router.push(`${tableName}Detail?id=` + row.id + (centerType.value?'&&centerType=1':''))
	}
	// 多选
	const handleSelectionChange = (selection) => {
		selectedIds.value = selection.map(item => item.id)
	}
	// 重试
	const retryClick = (id) => {
		context?.$http({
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
	const batchRetryClick = () => {
		if(selectedIds.value.length === 0) {
			context?.$toolUtil.message('请选择要重试的记录', 'warning')
			return
		}
		context?.$http({
			url: `${tableName}/retryBatch`,
			method: 'post',
			data: selectedIds.value
		}).then(res => {
			context?.$toolUtil.message(res.data.msg || '批量重试成功', 'success')
			getList()
		}).catch(err => {
			context?.$toolUtil.message(err.response?.data?.msg || '批量重试失败', 'error')
		})
	}
	// 标记已读
	const markReadClick = (id) => {
		context?.$http({
			url: `${tableName}/markRead/${id}`,
			method: 'post'
		}).then(res => {
			context?.$toolUtil.message('标记已读成功', 'success')
			getList()
		}).catch(err => {
			context?.$toolUtil.message(err.response?.data?.msg || '标记已读失败', 'error')
		})
	}
	// 标记已处理
	const markHandledClick = (id) => {
		context?.$http({
			url: `${tableName}/markHandled/${id}`,
			method: 'post'
		}).then(res => {
			context?.$toolUtil.message('标记已处理成功', 'success')
			getList()
		}).catch(err => {
			context?.$toolUtil.message(err.response?.data?.msg || '标记已处理失败', 'error')
		})
	}
	//下载文件
	const download = (file) =>{
		if(!file){
			context?.$toolUtil.message('文件不存在','error')
		}
		const a = document.createElement('a');
		a.style.display = 'none';
		a.setAttribute('target', '_blank');
		file && a.setAttribute('download', file);
		a.href = context?.$config.url + file;
		document.body.appendChild(a);
		a.click();
		document.body.removeChild(a);
	}
	// 查看大图
	const preViewUrl = ref('')
	const preViewVisible = ref(false)
	const preViewClick = (url) =>{
		preViewUrl.value = url
		preViewVisible.value = true
	}
	const init = async() => {
		if(route.query.centerType){
			centerType.value = true
		}
        if(context.$toolUtil.storageGet('frontToken') && !user.value.id){
            await store.dispatch("user/getSession")
        }
		getList()
	}
	init()
</script>
<style lang="scss" scoped>
	// 返回盒子
	.back_view {
		border-radius: 4px;
		padding: 10px 0px;
		margin: 10px auto;
		background: none;
		width: 100%;
		text-align: right;
		// 返回按钮
		.back_btn {
			border: 1px solid var(--theme);
			cursor: pointer;
			border-radius: 0px;
			padding: 0 24px;
			color: #fff;
			background: var(--theme);
			width: auto;
			font-size: 14px;
			height: 34px;
		}
		// 返回按钮-悬浮
		.back_btn:hover {
		}
	}
	.bread_view {
		:deep(.breadcrumb) {
			.el-breadcrumb__separator {
			}
			.first_breadcrumb {
				.el-breadcrumb__inner {
				}
			}
			.second_breadcrumb {
				.el-breadcrumb__inner {
				}
			}
		}
	}

	//搜索
	.list_search {
		.search_view {
			.search_label {
			}
			.search_box {
				// 输入框
				:deep(.search_inp) {
					.is-focus {
						box-shadow: none !important;
					}
				}
			}
		}
		.search_btn_view {
			// 搜索按钮
			.search_btn {
			}
			// 搜索按钮-悬浮
			.search_btn:hover {
			}
			// 新增按钮
			.add_btn {
			}
			// 新增按钮-悬浮
			.add_btn:hover {
			}
			// 批量重试按钮
			.batch_retry_btn {
			}
			.batch_retry_btn:hover {
			}
		}
	}

	// 数据盒子
	.page_list {
		//列表
		.data_box {
			.data_view {
				// 表格样式
				.el-table {
					padding: 0;
					background: #fff;
					width: 100%;
					border-color: #eee;
					border-width: 1px 0 0 1px;
					border-style: solid;
					:deep(.el-table__header-wrapper) {
						thead {
							width: 100%;
							tr {
								background: #fff;
								th {
									padding: 10px 0;
									border-color: #eee;
									border-width: 0 1px 1px 0;
									border-style: solid;
									text-align: left;
									.cell {
										padding: 0 10px;
										word-wrap: normal;
										color: #666;
										white-space: normal;
										font-weight: bold;
										display: inline-block;
										vertical-align: middle;
										font-size: 15px;
										line-height: 24px;
										text-overflow: ellipsis;
										word-break: break-all;
										width: 100%;
										position: relative;
										//未选中样式
										.el-checkbox {
											//复选框
											.el-checkbox__inner {
												background: #fff;
												border-color: #999;
											}
										}
										//选中样式
										.is-checked {
											//复选框
											.el-checkbox__inner {
												background: #55ffff;
												border-color: #55ffff;
											}
										}
									}
								}
							}
						}
					}
					:deep(.el-table__body-wrapper) {
						tbody {
							width: 100%;
