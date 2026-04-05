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
								<el-option label="发送中" :value="1"></el-option>
								<el-option label="发送成功" :value="2"></el-option>
								<el-option label="发送失败" :value="3"></el-option>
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
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
						<el-button class="search_btn" type="success" @click="searchFailed()" size="small">查看失败记录</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('tongzhijilu','删除')">
						<i class="iconfont icon-shanchu4"></i>
						删除
					</el-button>
					<el-button class="add_btn" type="warning" :disabled="selRows.length?false:true" @click="batchRetryClick()" v-if="btnAuth('tongzhijilu','修改')">
						<i class="iconfont icon-zhongshi"></i>
						批量重试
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
					prop="zhanghao"
					label="用户账号">
					<template #default="scope">
						{{scope.row.zhanghao}}
					</template>
				</el-table-column>
				<el-table-column min-width="160"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhileixing"
					label="通知类型">
					<template #default="scope">
						<el-tag v-if="scope.row.tongzhileixing==1" type="success">预约成功通知</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==2" type="warning">24小时提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==3" type="warning">1小时提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==4" type="danger">15分钟提醒</el-tag>
						<span v-else>未知类型</span>
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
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
					prop="fasongzhuangtai"
					label="发送状态">
					<template #default="scope">
						<el-tag v-if="scope.row.fasongzhuangtai==0" type="info">待发送</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==1" type="warning">发送中</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==2" type="success">发送成功</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==3" type="danger">发送失败</el-tag>
						<span v-else>未知</span>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongshijian"
					label="发送时间">
					<template #default="scope">
						{{scope.row.fasongshijian}}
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
						{{scope.row.chongshicishu}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					align="left"
					header-align="left"
					prop="shibaiyuanyin"
					label="失败原因"
					show-overflow-tooltip>
					<template #default="scope">
						<span v-if="scope.row.shibaiyuanyin" style="color: #f56c6c;">{{scope.row.shibaiyuanyin}}</span>
						<span v-else>-</span>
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
				<el-table-column label="操作" width="220" :resizable='true' :fixed="'right'">
					<template #default="scope">
						<el-button class="del_btn" type="danger" size="small" @click.stop="delClick(scope.row.id)" v-if="btnAuth('tongzhijilu','删除')">
							删除
						</el-button>
						<el-button class="edit_btn" type="warning" size="small" @click.stop="retryClick(scope.row)" v-if="btnAuth('tongzhijilu','修改') && scope.row.fasongzhuangtai==3">
							重试
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<el-pagination
				background
				:hide-on-single-page="false"
				:page-size="listQuery.limit"
				:total="total"
				:current-page="listQuery.page"
				:layout="layouts.join()"
				:page-sizes="[10, 20, 30, 40, 50, 100]"
				@size-change="sizeChange"
				@current-change="currentChange"
			/>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				list: [],
				total: 0,
				listLoading: true,
				listQuery: {
					page: 1,
					limit: 10,
				},
				searchQuery: {
					yuyuebianhao: '',
					zhanghao: '',
					fasongzhuangtai: null,
					jieshouzhuangtai: null,
				},
				layouts: ["total","prev","pager","next","sizes","jumper"],
				selRows: [],
			}
		},
		created() {
			this.getList()
		},
		methods: {
			// 获取列表
			getList() {
				this.listLoading = true
				let params = Object.assign({}, this.listQuery, this.searchQuery)
				this.$http.get('tongzhijilu/page', {params: params}).then(res => {
					if (res.data.code == 0) {
						this.list = res.data.data.list
						this.total = res.data.data.total
					}
					this.listLoading = false
				})
			},
			// 搜索
			searchClick() {
				this.listQuery.page = 1
				this.getList()
			},
			// 查看失败记录
			searchFailed() {
				this.searchQuery.fasongzhuangtai = 3
				this.listQuery.page = 1
				this.getList()
			},
			// 分页
			currentChange(page) {
				this.listQuery.page = page
				this.getList()
			},
			sizeChange(size) {
				this.listQuery.limit = size
				this.getList()
			},
			// 多选
			handleSelectionChange(val) {
				this.selRows = val
			},
			// 删除
			delClick(id) {
				let ids = id ? [id] : this.selRows.map(item => item.id)
				this.$confirm('确认删除选中的记录？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http.post('tongzhijilu/delete', ids).then(res => {
						if (res.data.code == 0) {
							this.$message.success('删除成功')
							this.getList()
						} else {
							this.$message.error(res.data.msg)
						}
					})
				})
			},
			// 重试发送
			retryClick(row) {
				this.$confirm('确认重试发送该通知？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http.get('tongzhijilu/retry/' + row.id).then(res => {
						if (res.data.code == 0) {
							this.$message.success('重试发送成功')
							this.getList()
						} else {
							this.$message.error(res.data.msg)
						}
					})
				})
			},
			// 批量重试
			batchRetryClick() {
				if (this.selRows.length == 0) {
					this.$message.warning('请选择要重试的记录')
					return
				}
				let ids = this.selRows.map(item => item.id)
				this.$confirm('确认批量重试发送选中的通知？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http.post('tongzhijilu/batchRetry', ids).then(res => {
						if (res.data.code == 0) {
							this.$message.success('批量重试发送成功')
							this.getList()
						} else {
							this.$message.error(res.data.msg)
						}
					})
				})
			},
			// 行点击
			listChange(row) {
				// 可以在这里添加行点击事件
			},
		}
	}
</script>

<style scoped>
	/* 样式可以根据项目需要调整 */
</style>
