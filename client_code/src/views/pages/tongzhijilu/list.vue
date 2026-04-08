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
					发送状态：
				</div>
				<div class="search_box">
					<el-select v-model="searchQuery.fasongzhuangtai" placeholder="请选择" clearable>
						<el-option label="待发送" :value="0"></el-option>
						<el-option label="发送成功" :value="1"></el-option>
						<el-option label="发送失败" :value="2"></el-option>
					</el-select>
				</div>
			</div>
			<div class="search_btn_view">
				<el-button class="search_btn" type="primary" @click="searchClick">搜索</el-button>
				<el-button class="read_all_btn" type="success" @click="markAllRead">全部标为已读</el-button>
			</div>
		</el-form>
		<div class="page_list">
			<div class="data_box">
                <div class="table_view">
					<el-table v-loading="listLoading" class="data_table" :data="list" border :row-style="{'cursor':'pointer'}"
						@row-click="tableDetailClick" :stripe='true'>
						<el-table-column label="序号" width="120" :resizable='true' align="left" header-align="left">
							<template #default="scope">{{ (listQuery.page-1)*listQuery.limit+scope.$index + 1}}</template>
						</el-table-column>
						<el-table-column label="预约编号" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.yuyuebianhao}}
							</template>
						</el-table-column>
						<el-table-column label="通知类型" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								<el-tag v-if="scope.row.tongzhileixing==1" type="success">预约成功通知</el-tag>
								<el-tag v-else-if="scope.row.tongzhileixing==2" type="warning">就诊前24小时提醒</el-tag>
								<el-tag v-else-if="scope.row.tongzhileixing==3" type="warning">就诊前1小时提醒</el-tag>
								<el-tag v-else-if="scope.row.tongzhileixing==4" type="danger">就诊前15分钟提醒</el-tag>
								<span v-else>未知类型</span>
							</template>
						</el-table-column>
						<el-table-column label="通知内容" :resizable='true' align="left" header-align="left" show-overflow-tooltip>
							<template #default="scope">
								{{scope.row.tongzhineirong}}
							</template>
						</el-table-column>
						<el-table-column label="就诊时间" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								{{scope.row.jiuzhenshijian}}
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
								<el-tag v-if="scope.row.fasongzhuangtai==0" type="info">待发送</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai==1" type="success">发送成功</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai==2" type="danger">发送失败</el-tag>
								<span v-else>未知</span>
							</template>
						</el-table-column>
						<el-table-column label="接收状态" :resizable='true' align="left" header-align="left">
							<template #default="scope">
								<el-tag v-if="scope.row.jieshouzhuangtai==0" type="info">未接收</el-tag>
								<el-tag v-else-if="scope.row.jieshouzhuangtai==1" type="warning">已接收</el-tag>
								<el-tag v-else-if="scope.row.jieshouzhuangtai==2" type="success">已读</el-tag>
								<span v-else>未知</span>
							</template>
						</el-table-column>
						<el-table-column label="操作" :resizable='true' align="left" header-align="left" width="150">
							<template #default="scope">
								<el-button v-if="scope.row.jieshouzhuangtai!=2" type="primary" size="small" @click.stop="markRead(scope.row.id)">
									标为已读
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
					:current-page="listQuery.page"
					prev-text="上一页"
					next-text="下一页"
					:hide-on-single-page="false"
					:style='{}'
					@size-change="sizeChange"
					@current-change="currentChange"/>
			</div>
		</div>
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
	const formName = '我的通知'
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
	//权限验证
	const btnAuth = (e,a)=>{
		if(centerType.value){
			return context?.$toolUtil.isBackAuth(e,a)
		}else{
			return context?.$toolUtil.isAuth(e,a)
		}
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
		if(searchQuery.value.fasongzhuangtai!==undefined&&searchQuery.value.fasongzhuangtai!==''){
			params.fasongzhuangtai = searchQuery.value.fasongzhuangtai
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
	//表格详情点击
	const tableDetailClick = (row) => {
		// 标记为已读
		if (row.jieshouzhuangtai != 2) {
			markRead(row.id)
		}
	}
	//标记已读
	const markRead = (id) => {
		context?.$http({
			url: `${tableName}/markRead/${id}`,
			method: 'post'
		}).then(res => {
			getList()
		})
	}
	//全部标为已读
	const markAllRead = () => {
		// 获取所有未读通知ID
		const unreadIds = list.value.filter(item => item.jieshouzhuangtai != 2).map(item => item.id)
		if (unreadIds.length === 0) {
			context?.$toolUtil.message('没有未读通知', 'info')
			return
		}
		context?.$http({
			url: `${tableName}/markReadBatch`,
			method: 'post',
			data: unreadIds
		}).then(res => {
			context?.$toolUtil.message('全部标记为已读', 'success')
			getList()
		})
	}
	//初始化
	const init = () => {
		getList()
	}
	init()
</script>

<style scoped>
	.read_all_btn {
		margin-left: 10px;
	}
</style>
