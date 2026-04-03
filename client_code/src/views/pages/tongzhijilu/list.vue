<template>
	<div class="list-page" :style='{}'>
        <div class="breadcrumb-wrapper" style="width: 100%;">
            <div class="bread_view">
                <el-breadcrumb separator="Ξ" class="breadcrumb">
                    <el-breadcrumb-item class="first_breadcrumb" :to="{ path: '/' }">首页</el-breadcrumb-item>
                    <el-breadcrumb-item class="second_breadcrumb" v-for="(item,index) in breadList" :key="index">{{item.name}}</el-breadcrumb-item>
                </el-breadcrumb>
            </div>
        </div>
		<div class="notification-header">
			<div class="notification-title">
				<i class="iconfont icon-tongzhi"></i>
				我的通知
				<el-badge :value="unreadCount" v-if="unreadCount > 0" class="notification-badge"/>
			</div>
			<el-button type="primary" size="small" @click="markAllAsRead" :disabled="unreadCount === 0">
				全部标记为已读
			</el-button>
		</div>
		<div class="notification-list">
			<div v-if="list.length === 0" class="empty-box">
				<el-empty description="暂无通知"></el-empty>
			</div>
			<div v-else class="notification-items">
				<div 
					v-for="item in list" 
					:key="item.id" 
					class="notification-item"
					:class="{ 'unread': item.jieshouzhuangtai === 0 }"
					@click="viewDetail(item)"
				>
					<div class="notification-icon">
						<i v-if="item.tongzhileixing === 1" class="iconfont icon-yuyue" style="color: #67c23a;"></i>
						<i v-else-if="item.tongzhileixing === 2" class="iconfont icon-tixing" style="color: #e6a23c;"></i>
						<i v-else-if="item.tongzhileixing === 3" class="iconfont icon-tixing" style="color: #f56c6c;"></i>
						<i v-else class="iconfont icon-tongzhi" style="color: #909399;"></i>
					</div>
					<div class="notification-content">
						<div class="notification-type">
							<el-tag v-if="item.tongzhileixing === 1" type="success" size="small">预约成功</el-tag>
							<el-tag v-else-if="item.tongzhileixing === 2" type="warning" size="small">24小时提醒</el-tag>
							<el-tag v-else-if="item.tongzhileixing === 3" type="danger" size="small">1小时提醒</el-tag>
							<el-tag v-else type="info" size="small">其他</el-tag>
							<span class="notification-time">{{item.addtime}}</span>
						</div>
						<div class="notification-text">{{item.tongzhineirong}}</div>
						<div class="notification-status">
							<el-tag v-if="item.fasongzhuangtai === 0" type="info" size="small">待发送</el-tag>
							<el-tag v-else-if="item.fasongzhuangtai === 1" type="success" size="small">发送成功</el-tag>
							<el-tag v-else type="danger" size="small">发送失败</el-tag>
						</div>
					</div>
					<div class="notification-arrow" v-if="item.jieshouzhuangtai === 0">
						<i class="iconfont icon-youjiantou"></i>
					</div>
				</div>
			</div>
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

		<!-- 通知详情弹窗 -->
		<el-dialog v-model="detailVisible" title="通知详情" width="50%">
			<div class="detail-box">
				<div class="detail-item">
					<label>通知类型：</label>
					<span>
						<el-tag v-if="currentItem.tongzhileixing === 1" type="success">预约成功</el-tag>
						<el-tag v-else-if="currentItem.tongzhileixing === 2" type="warning">24小时提醒</el-tag>
						<el-tag v-else-if="currentItem.tongzhileixing === 3" type="danger">1小时提醒</el-tag>
						<el-tag v-else type="info">其他</el-tag>
					</span>
				</div>
				<div class="detail-item">
					<label>医生账号：</label>
					<span>{{currentItem.yishengzhanghao}}</span>
				</div>
				<div class="detail-item">
					<label>通知内容：</label>
					<p class="detail-content">{{currentItem.tongzhineirong}}</p>
				</div>
				<div class="detail-item">
					<label>发送时间：</label>
					<span>{{currentItem.fasongshijian || '待发送'}}</span>
				</div>
				<div class="detail-item">
					<label>接收状态：</label>
					<span>
						<el-tag v-if="currentItem.jieshouzhuangtai === 0" type="info">未接收</el-tag>
						<el-tag v-else-if="currentItem.jieshouzhuangtai === 1" type="warning">已接收</el-tag>
						<el-tag v-else type="success">已读</el-tag>
					</span>
				</div>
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
		onMounted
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

	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	const breadList = ref([{
		name: formName
	}])
	const list = ref([])
	const listQuery = ref({
		page: 1,
		limit: 10,
	})
	const total = ref(0)
	const layouts = ref(["total","prev","pager","next","sizes","jumper"])
	const unreadCount = ref(0)
	const detailVisible = ref(false)
	const currentItem = ref({})

	const sizeChange = (size) => {
		listQuery.value.limit = size
		getList()
	}
	const currentChange = (page) => {
		listQuery.value.page = page
		getList()
	}

	// 获取列表
	const getList = () => {
		let params = JSON.parse(JSON.stringify(listQuery.value))
		context?.$http({
			url: `${tableName}/userNotifications`,
			method: 'get',
			params: params
		}).then(res => {
			list.value = res.data.data.list
			total.value = Number(res.data.data.total)
		})
	}

	// 获取未读数量
	const getUnreadCount = () => {
		context?.$http({
			url: `${tableName}/unreadCount`,
			method: 'get'
		}).then(res => {
			unreadCount.value = res.data.data
		})
	}

	// 查看详情
	const viewDetail = (item) => {
		currentItem.value = item
		detailVisible.value = true
		// 标记为已读
		if (item.jieshouzhuangtai === 0) {
			markAsRead([item.id])
		}
	}

	// 标记为已读
	const markAsRead = (ids) => {
		context?.$http({
			url: `${tableName}/markAsRead`,
			method: 'post',
			data: ids
		}).then(res => {
			getUnreadCount()
			getList()
		})
	}

	// 全部标记为已读
	const markAllAsRead = () => {
		// 获取所有未读通知的ID
		const unreadIds = list.value
			.filter(item => item.jieshouzhuangtai === 0)
			.map(item => item.id)
		if (unreadIds.length > 0) {
			markAsRead(unreadIds)
		}
	}

	const init = async() => {
        if(context.$toolUtil.storageGet('frontToken') && !user.value.id){
            await store.dispatch("user/getSession")
        }
		getList()
		getUnreadCount()
	}
	init()
</script>

<style lang="scss" scoped>
	.notification-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20px;
		background: #fff;
		border-bottom: 1px solid #ebeef5;
		margin-bottom: 20px;
		.notification-title {
			font-size: 18px;
			font-weight: bold;
			display: flex;
			align-items: center;
			gap: 10px;
			i {
				font-size: 20px;
				color: #409eff;
			}
		}
	}
	.notification-list {
		background: #fff;
		padding: 20px;
		.empty-box {
			padding: 40px 0;
		}
	}
	.notification-items {
		.notification-item {
			display: flex;
			align-items: center;
			padding: 15px;
			border-bottom: 1px solid #ebeef5;
			cursor: pointer;
			transition: all 0.3s;
			&:hover {
				background: #f5f7fa;
			}
			&.unread {
				background: #ecf5ff;
				&:hover {
					background: #d9ecff;
				}
			}
			.notification-icon {
				width: 50px;
				height: 50px;
				border-radius: 50%;
				background: #f5f7fa;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-right: 15px;
				i {
					font-size: 24px;
				}
			}
			.notification-content {
				flex: 1;
				.notification-type {
					display: flex;
					align-items: center;
					gap: 10px;
					margin-bottom: 8px;
					.notification-time {
						font-size: 12px;
						color: #909399;
					}
				}
				.notification-text {
					font-size: 14px;
					color: #606266;
					line-height: 1.5;
					overflow: hidden;
					text-overflow: ellipsis;
					display: -webkit-box;
					-webkit-line-clamp: 2;
					-webkit-box-orient: vertical;
				}
				.notification-status {
					margin-top: 8px;
				}
			}
			.notification-arrow {
				margin-left: 10px;
				i {
					color: #c0c4cc;
				}
			}
		}
	}
	.detail-box {
		.detail-item {
			margin-bottom: 15px;
			label {
				font-weight: bold;
				color: #606266;
			}
			.detail-content {
				margin-top: 10px;
				padding: 10px;
				background: #f5f7fa;
				border-radius: 4px;
				line-height: 1.6;
			}
		}
	}
</style>
