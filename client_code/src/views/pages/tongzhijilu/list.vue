<template>
	<div class="main-content">
		<div class="notification-container">
			<h2 class="page-title">我的通知</h2>
			
			<!-- 统计信息 -->
			<div class="stats-bar">
				<el-row :gutter="20">
					<el-col :span="8">
						<div class="stat-item">
							<div class="stat-number">{{unreadCount}}</div>
							<div class="stat-label">未读通知</div>
						</div>
					</el-col>
					<el-col :span="8">
						<div class="stat-item">
							<div class="stat-number">{{totalCount}}</div>
							<div class="stat-label">全部通知</div>
						</div>
					</el-col>
					<el-col :span="8">
						<div class="stat-item">
							<div class="stat-number">{{todayCount}}</div>
							<div class="stat-label">今日通知</div>
						</div>
					</el-col>
				</el-row>
			</div>
			
			<!-- 筛选条件 -->
			<div class="filter-bar">
				<el-select v-model="filterStatus" placeholder="全部状态" @change="getList" clearable>
					<el-option label="全部" value=""></el-option>
					<el-option label="未读" :value="0"></el-option>
					<el-option label="已接收" :value="1"></el-option>
					<el-option label="已读" :value="2"></el-option>
				</el-select>
			</div>
			
			<!-- 通知列表 -->
			<div class="notification-list" v-loading="loading">
				<div v-if="dataList.length === 0" class="empty-tip">
					<i class="el-icon-bell"></i>
					<p>暂无通知</p>
				</div>
				
				<div v-for="item in dataList" :key="item.id" 
					class="notification-item" 
					:class="{'unread': item.jieshouzhuangtai === 0}"
					@click="viewDetail(item)">
					<div class="notification-icon">
						<i :class="getIconClass(item.tongzhileixing)"></i>
					</div>
					<div class="notification-content">
						<div class="notification-title">
							{{getTypeName(item.tongzhileixing)}}
							<el-tag v-if="item.jieshouzhuangtai === 0" size="mini" type="danger">未读</el-tag>
						</div>
						<div class="notification-text">{{item.tongzhineirong}}</div>
						<div class="notification-meta">
							<span><i class="el-icon-user"></i> {{item.yishengzhanghao}}</span>
							<span><i class="el-icon-time"></i> {{item.jihuafasongshijian}}</span>
						</div>
					</div>
					<div class="notification-status">
						<el-tag v-if="item.fasongzhuangtai === 0" type="info" size="mini">待发送</el-tag>
						<el-tag v-else-if="item.fasongzhuangtai === 1" type="success" size="mini">已发送</el-tag>
						<el-tag v-else-if="item.fasongzhuangtai === 2" type="danger" size="mini">发送失败</el-tag>
					</div>
				</div>
			</div>
			
			<!-- 分页 -->
			<el-pagination
				@size-change="sizeChangeHandle"
				@current-change="currentChangeHandle"
				:current-page="pageIndex"
				background
				:page-sizes="[10, 20, 30, 50]"
				:page-size="pageSize"
				layout="total, prev, pager, next, sizes"
				:total="totalPage"
				prev-text="上一页"
				next-text="下一页">
			</el-pagination>
		</div>
		
		<!-- 详情弹窗 -->
		<el-dialog title="通知详情" :visible.sync="detailVisible" width="80%">
			<div v-if="detailForm.id" class="detail-content">
				<div class="detail-header">
					<div class="detail-type">{{getTypeName(detailForm.tongzhileixing)}}</div>
					<div class="detail-time">{{detailForm.jihuafasongshijian}}</div>
				</div>
				<div class="detail-body">
					<p class="detail-text">{{detailForm.tongzhineirong}}</p>
					<div class="detail-info">
						<p><strong>医生账号：</strong>{{detailForm.yishengzhanghao}}</p>
						<p><strong>预约编号：</strong>{{detailForm.yuyuebianhao}}</p>
						<p><strong>发送状态：</strong>
							<el-tag v-if="detailForm.fasongzhuangtai === 0" type="info">待发送</el-tag>
							<el-tag v-else-if="detailForm.fasongzhuangtai === 1" type="success">已发送</el-tag>
							<el-tag v-else-if="detailForm.fasongzhuangtai === 2" type="danger">发送失败</el-tag>
						</p>
						<p><strong>接收状态：</strong>
							<el-tag v-if="detailForm.jieshouzhuangtai === 0">未接收</el-tag>
							<el-tag v-else-if="detailForm.jieshouzhuangtai === 1" type="warning">已接收</el-tag>
							<el-tag v-else-if="detailForm.jieshouzhuangtai === 2" type="success">已读</el-tag>
						</p>
					</div>
				</div>
			</div>
			<span slot="footer" class="dialog-footer">
				<el-button @click="detailVisible = false">关 闭</el-button>
			</span>
		</el-dialog>
	</div>
</template>

<script>
export default {
	data() {
		return {
			loading: false,
			filterStatus: '',
			dataList: [],
			pageIndex: 1,
			pageSize: 10,
			totalPage: 0,
			unreadCount: 0,
			totalCount: 0,
			todayCount: 0,
			detailVisible: false,
			detailForm: {}
		}
	},
	created() {
		this.getList()
		this.getUnreadCount()
	},
	methods: {
		getList() {
			this.loading = true
			let params = {
				page: this.pageIndex,
				limit: this.pageSize,
				sort: 'id',
				order: 'desc'
			}
			if(this.filterStatus !== '') {
				params['jieshouzhuangtai'] = this.filterStatus
			}
			this.$http({
				url: 'tongzhijilu/list',
				method: 'get',
				params: params
			}).then(({data}) => {
				if(data && data.code === 0) {
					this.dataList = data.data
					this.totalPage = data.data.length
					this.totalCount = data.data.length
					this.calculateTodayCount()
				} else {
					this.dataList = []
				}
				this.loading = false
			})
		},
		getUnreadCount() {
			this.$http({
				url: 'tongzhijilu/unreadCount',
				method: 'get'
			}).then(({data}) => {
				if(data && data.code === 0) {
					this.unreadCount = data.count
				}
			})
		},
		calculateTodayCount() {
			const today = new Date().toDateString()
			this.todayCount = this.dataList.filter(item => {
				return new Date(item.jihuafasongshijian).toDateString() === today
			}).length
		},
		getTypeName(type) {
			const types = {
				1: '预约成功通知',
				2: '就诊前24小时提醒',
				3: '就诊前1小时提醒',
				4: '就诊当天提醒'
			}
			return types[type] || '未知类型'
		},
		getIconClass(type) {
			const icons = {
				1: 'el-icon-success',
				2: 'el-icon-time',
				3: 'el-icon-alarm-clock',
				4: 'el-icon-bell'
			}
			return icons[type] || 'el-icon-message'
		},
		viewDetail(item) {
			this.detailForm = item
			this.detailVisible = true
			// 如果未接收，标记为已接收
			if(item.jieshouzhuangtai === 0) {
				this.markAsReceived(item.id)
			}
		},
		markAsReceived(id) {
			this.$http({
				url: `tongzhijilu/receive/${id}`,
				method: 'post',
				data: {}
			}).then(({data}) => {
				if(data && data.code === 0) {
					this.getList()
					this.getUnreadCount()
				}
			})
		},
		sizeChangeHandle(val) {
			this.pageSize = val
			this.pageIndex = 1
			this.getList()
		},
		currentChangeHandle(val) {
			this.pageIndex = val
			this.getList()
		}
	}
}
</script>

<style lang="scss" scoped>
.notification-container {
	padding: 20px;
	background: #f5f7fa;
	min-height: 100vh;
}

.page-title {
	text-align: center;
	margin-bottom: 20px;
	color: #333;
}

.stats-bar {
	background: #fff;
	padding: 20px;
	border-radius: 8px;
	margin-bottom: 20px;
	box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.stat-item {
	text-align: center;
}

.stat-number {
	font-size: 28px;
	font-weight: bold;
	color: #409EFF;
}

.stat-label {
	font-size: 14px;
	color: #666;
	margin-top: 5px;
}

.filter-bar {
	margin-bottom: 15px;
}

.notification-list {
	background: #fff;
	border-radius: 8px;
	padding: 15px;
	box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.empty-tip {
	text-align: center;
	padding: 50px 0;
	color: #999;
}

.empty-tip i {
	font-size: 48px;
	margin-bottom: 10px;
}

.notification-item {
	display: flex;
	align-items: center;
	padding: 15px;
	border-bottom: 1px solid #eee;
	cursor: pointer;
	transition: background 0.3s;
}

.notification-item:hover {
	background: #f5f7fa;
}

.notification-item.unread {
	background: #f0f9ff;
}

.notification-icon {
	width: 50px;
	height: 50px;
	border-radius: 50%;
	background: #409EFF;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 15px;
	flex-shrink: 0;
}

.notification-icon i {
	font-size: 24px;
	color: #fff;
}

.notification-content {
	flex: 1;
	min-width: 0;
}

.notification-title {
	font-size: 16px;
	font-weight: bold;
	color: #333;
	margin-bottom: 5px;
}

.notification-text {
	font-size: 14px;
	color: #666;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.notification-meta {
	font-size: 12px;
	color: #999;
	margin-top: 5px;
}

.notification-meta span {
	margin-right: 15px;
}

.notification-status {
	flex-shrink: 0;
}

.detail-content {
	padding: 20px;
}

.detail-header {
	border-bottom: 1px solid #eee;
	padding-bottom: 15px;
	margin-bottom: 15px;
}

.detail-type {
	font-size: 18px;
	font-weight: bold;
	color: #333;
}

.detail-time {
	font-size: 14px;
	color: #999;
	margin-top: 5px;
}

.detail-text {
	font-size: 16px;
	line-height: 1.6;
	color: #333;
	margin-bottom: 20px;
}

.detail-info p {
	margin: 10px 0;
	font-size: 14px;
}
</style>
