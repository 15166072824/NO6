<template>
	<div class="page-container">
		<div class="notice-list-container">
			<div class="notice-header">
				<h2 class="notice-title">
					<i class="iconfont icon-tongzhi"></i>
					我的通知
					<el-badge :value="unreadCount" v-if="unreadCount > 0" class="notice-badge"></el-badge>
				</h2>
				<div class="notice-filter">
					<el-radio-group v-model="filterType" @change="handleFilterChange">
						<el-radio-button label="all">全部</el-radio-button>
						<el-radio-button label="unread">未读</el-radio-button>
						<el-radio-button label="read">已读</el-radio-button>
					</el-radio-group>
				</div>
			</div>
			
			<div class="notice-list" v-loading="loading">
				<el-empty v-if="!noticeList || noticeList.length === 0" description="暂无通知"></el-empty>
				
				<div 
					v-for="item in noticeList" 
					:key="item.id" 
					class="notice-item"
					:class="{ 'unread': item.jieshouzhuangtai === 0 }"
					@click="handleNoticeClick(item)"
				>
					<div class="notice-icon">
						<i v-if="item.tongzhileixing === 1" class="iconfont icon-yuyue" style="color: #67c23a;"></i>
						<i v-else-if="item.tongzhileixing === 2" class="iconfont icon-tixing" style="color: #e6a23c;"></i>
						<i v-else-if="item.tongzhileixing === 3" class="iconfont icon-jiuzhen" style="color: #409eff;"></i>
						<i v-else class="iconfont icon-tongzhi"></i>
					</div>
					<div class="notice-content">
						<div class="notice-header-row">
							<span class="notice-type-tag" :class="getTypeClass(item.tongzhileixing)">
								{{ getTypeName(item.tongzhileixing) }}
							</span>
							<span class="notice-time">{{ formatTime(item.addtime) }}</span>
							<el-tag v-if="item.jieshouzhuangtai === 0" type="danger" size="small" effect="dark">未读</el-tag>
							<el-tag v-else-if="item.jieshouzhuangtai === 1" type="warning" size="small">已接收</el-tag>
							<el-tag v-else type="success" size="small">已读</el-tag>
						</div>
						<div class="notice-text">{{ item.tongzhibeizhu }}</div>
						<div class="notice-footer-row">
							<span class="notice-doctor">医生：{{ item.yishengzhanghao }}</span>
							<span class="notice-time-detail">就诊时间：{{ item.jiuzhenshijian }}</span>
						</div>
					</div>
				</div>
			</div>
			
			<div class="notice-pagination" v-if="total > 0">
				<el-pagination
					background
					layout="prev, pager, next"
					:total="total"
					:page-size="pageSize"
					:current-page="currentPage"
					@current-change="handlePageChange"
				/>
			</div>
		</div>
		
		<!-- 通知详情弹窗 -->
		<el-dialog
			title="通知详情"
			v-model="detailVisible"
			width="500px"
			center
		>
			<div class="notice-detail">
				<div class="detail-header">
					<span class="detail-type" :class="getTypeClass(currentNotice.tongzhileixing)">
						{{ getTypeName(currentNotice.tongzhileixing) }}
					</span>
					<span class="detail-time">{{ formatTime(currentNotice.addtime) }}</span>
				</div>
				<div class="detail-content">{{ currentNotice.tongzhibeizhu }}</div>
				<div class="detail-info">
					<p><strong>医生账号：</strong>{{ currentNotice.yishengzhanghao }}</p>
					<p><strong>联系电话：</strong>{{ currentNotice.dianhua }}</p>
					<p><strong>就诊时间：</strong>{{ currentNotice.jiuzhenshijian }}</p>
				</div>
			</div>
			<template #footer>
				<el-button @click="detailVisible = false">关闭</el-button>
				<el-button type="primary" v-if="currentNotice.jieshouzhuangtai === 0" @click="markAsRead">
					标记为已读
				</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup>
import { ref, onMounted, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'

const context = getCurrentInstance()?.appContext.config.globalProperties

// 数据
const loading = ref(false)
const noticeList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const filterType = ref('all')
const unreadCount = ref(0)

// 详情弹窗
const detailVisible = ref(false)
const currentNotice = ref({})

// 获取通知列表
const getNoticeList = () => {
	loading.value = true
	let params = {
		page: currentPage.value,
		limit: pageSize.value,
		sort: 'addtime',
		order: 'desc'
	}
	
	// 根据筛选条件添加参数
	if (filterType.value === 'unread') {
		params.jieshouzhuangtai = 0
	} else if (filterType.value === 'read') {
		params.jieshouzhuangtai = 1
	}
	
	context?.$http({
		url: 'jiuzhentongzhi/myList',
		method: 'get',
		params: params
	}).then(res => {
		loading.value = false
		if (res.data.code === 0) {
			noticeList.value = res.data.data.list
			total.value = res.data.data.total
		}
	}).catch(() => {
		loading.value = false
	})
}

// 获取未读数量
const getUnreadCount = () => {
	context?.$http({
		url: 'jiuzhentongzhi/unreadCount',
		method: 'get'
	}).then(res => {
		if (res.data.code === 0) {
			unreadCount.value = res.data.data
		}
	})
}

// 筛选变化
const handleFilterChange = () => {
	currentPage.value = 1
	getNoticeList()
}

// 分页变化
const handlePageChange = (page) => {
	currentPage.value = page
	getNoticeList()
}

// 点击通知
const handleNoticeClick = (item) => {
	currentNotice.value = item
	detailVisible.value = true
	
	// 如果是未读状态，自动标记为已接收
	if (item.jieshouzhuangtai === 0) {
		markAsReceived(item.id)
	}
}

// 标记为已接收
const markAsReceived = (id) => {
	context?.$http({
		url: 'jiuzhentongzhi/received',
		method: 'post',
		data: [id]
	}).then(() => {
		// 更新本地状态
		const item = noticeList.value.find(n => n.id === id)
		if (item) {
			item.jieshouzhuangtai = 1
		}
	})
}

// 标记为已读
const markAsRead = () => {
	if (!currentNotice.value.id) return
	
	context?.$http({
		url: `jiuzhentongzhi/read/${currentNotice.value.id}`,
		method: 'post'
	}).then(res => {
		if (res.data.code === 0) {
			ElMessage.success('已标记为已读')
			currentNotice.value.jieshouzhuangtai = 2
			// 更新列表中的状态
			const item = noticeList.value.find(n => n.id === currentNotice.value.id)
			if (item) {
				item.jieshouzhuangtai = 2
			}
			getUnreadCount()
			detailVisible.value = false
		}
	})
}

// 获取类型名称
const getTypeName = (type) => {
	switch (type) {
		case 1: return '预约成功'
		case 2: return '就诊提醒'
		case 3: return '就诊当天'
		default: return '系统通知'
	}
}

// 获取类型样式类
const getTypeClass = (type) => {
	switch (type) {
		case 1: return 'type-success'
		case 2: return 'type-warning'
		case 3: return 'type-primary'
		default: return ''
	}
}

// 格式化时间
const formatTime = (time) => {
	if (!time) return ''
	const date = new Date(time)
	const now = new Date()
	const diff = now - date
	
	// 小于1小时显示"X分钟前"
	if (diff < 3600000) {
		const minutes = Math.floor(diff / 60000)
		if (minutes < 1) return '刚刚'
		return `${minutes}分钟前`
	}
	// 小于24小时显示"X小时前"
	if (diff < 86400000) {
		return `${Math.floor(diff / 3600000)}小时前`
	}
	// 小于7天显示"X天前"
	if (diff < 604800000) {
		return `${Math.floor(diff / 86400000)}天前`
	}
	// 否则显示日期
	return date.toLocaleDateString()
}

onMounted(() => {
	getNoticeList()
	getUnreadCount()
})
</script>

<style scoped lang="scss">
.page-container {
	min-height: 100vh;
	background-color: #f5f7fa;
	padding: 20px;
}

.notice-list-container {
	max-width: 900px;
	margin: 0 auto;
	background: #fff;
	border-radius: 8px;
	box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
	padding: 20px;
}

.notice-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20px;
	padding-bottom: 15px;
	border-bottom: 1px solid #ebeef5;
}

.notice-title {
	font-size: 20px;
	font-weight: 600;
	color: #303133;
	margin: 0;
	display: flex;
	align-items: center;
	gap: 8px;
	
	i {
		font-size: 24px;
		color: #409eff;
	}
}

.notice-badge {
	margin-left: 8px;
}

.notice-filter {
	:deep(.el-radio-button__inner) {
		padding: 8px 20px;
	}
}

.notice-list {
	min-height: 300px;
}

.notice-item {
	display: flex;
	padding: 16px;
	border-bottom: 1px solid #ebeef5;
	cursor: pointer;
	transition: all 0.3s;
	
	&:hover {
		background-color: #f5f7fa;
	}
	
	&.unread {
		background-color: #f0f9ff;
		
		&:hover {
			background-color: #e6f2ff;
		}
	}
}

.notice-icon {
	width: 48px;
	height: 48px;
	border-radius: 50%;
	background-color: #f5f7fa;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 16px;
	flex-shrink: 0;
	
	i {
		font-size: 24px;
	}
}

.notice-content {
	flex: 1;
	min-width: 0;
}

.notice-header-row {
	display: flex;
	align-items: center;
	gap: 12px;
	margin-bottom: 8px;
}

.notice-type-tag {
	padding: 2px 8px;
	border-radius: 4px;
	font-size: 12px;
	font-weight: 500;
	
	&.type-success {
		background-color: #f0f9eb;
		color: #67c23a;
	}
	
	&.type-warning {
		background-color: #fdf6ec;
		color: #e6a23c;
	}
	
	&.type-primary {
		background-color: #ecf5ff;
		color: #409eff;
	}
}

.notice-time {
	color: #909399;
	font-size: 13px;
}

.notice-text {
	color: #606266;
	font-size: 14px;
	line-height: 1.6;
	margin-bottom: 8px;
	overflow: hidden;
	text-overflow: ellipsis;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
}

.notice-footer-row {
	display: flex;
	gap: 20px;
	font-size: 13px;
	color: #909399;
}

.notice-pagination {
	margin-top: 20px;
	display: flex;
	justify-content: center;
}

// 详情弹窗样式
.notice-detail {
	.detail-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16px;
		padding-bottom: 12px;
		border-bottom: 1px solid #ebeef5;
	}
	
	.detail-type {
		padding: 4px 12px;
		border-radius: 4px;
		font-size: 14px;
		font-weight: 500;
		
		&.type-success {
			background-color: #f0f9eb;
			color: #67c23a;
		}
		
		&.type-warning {
			background-color: #fdf6ec;
			color: #e6a23c;
		}
		
		&.type-primary {
			background-color: #ecf5ff;
			color: #409eff;
		}
	}
	
	.detail-time {
		color: #909399;
		font-size: 13px;
	}
	
	.detail-content {
		color: #303133;
		font-size: 15px;
		line-height: 1.8;
		margin-bottom: 20px;
		padding: 16px;
		background-color: #f5f7fa;
		border-radius: 4px;
	}
	
	.detail-info {
		p {
			margin: 8px 0;
			color: #606266;
			font-size: 14px;
		}
	}
}
</style>
