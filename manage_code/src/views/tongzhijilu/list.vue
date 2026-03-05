<template>
	<div class="main-content">
		<!-- 列表页 -->
		<template v-if="showFlag">
			<el-form class="center-form-pv" :style='{"width":"180px","padding":"0 20px","margin":"0 0 20px","position":"absolute","right":"0","zIndex":"1003","background":"#fff"}' :inline="true" :model="searchForm">
				<el-row>
					<div :style='{"width":"100%","margin":"0 0 10px","flexWrap":"wrap","justifyContent":"center","display":"flex"}'>
						<label :style='{"margin":"0 10px 0 0","color":"#666","display":"inline-block","lineHeight":"40px","fontSize":"14px","fontWeight":"600","width":"100%","textAlign":"center"}' class="item-label">医生账号</label>
						<el-input v-model="searchForm.yishengzhanghao" placeholder="医生账号" clearable></el-input>
					</div>
					<div :style='{"width":"100%","margin":"0 0 10px","flexWrap":"wrap","justifyContent":"center","display":"flex"}'>
						<label :style='{"margin":"0 10px 0 0","color":"#666","display":"inline-block","lineHeight":"40px","fontSize":"14px","fontWeight":"600","width":"100%","textAlign":"center"}' class="item-label">用户账号</label>
						<el-input v-model="searchForm.zhanghao" placeholder="用户账号" clearable></el-input>
					</div>
					<div :style='{"width":"100%","margin":"0 0 10px","flexWrap":"wrap","justifyContent":"center","display":"flex"}'>
						<label :style='{"margin":"0 10px 0 0","color":"#666","display":"inline-block","lineHeight":"40px","fontSize":"14px","fontWeight":"600","width":"100%","textAlign":"center"}' class="item-label">发送状态</label>
						<el-select v-model="searchForm.fasongzhuangtai" placeholder="发送状态" clearable>
							<el-option label="待发送" :value="0"></el-option>
							<el-option label="发送成功" :value="1"></el-option>
							<el-option label="发送失败" :value="2"></el-option>
						</el-select>
					</div>
					<div :style='{"width":"100%","margin":"0 0 10px","flexWrap":"wrap","justifyContent":"center","display":"flex"}'>
						<label :style='{"margin":"0 10px 0 0","color":"#666","display":"inline-block","lineHeight":"40px","fontSize":"14px","fontWeight":"600","width":"100%","textAlign":"center"}' class="item-label">接收状态</label>
						<el-select v-model="searchForm.jieshouzhuangtai" placeholder="接收状态" clearable>
							<el-option label="未接收" :value="0"></el-option>
							<el-option label="已接收" :value="1"></el-option>
							<el-option label="已读" :value="2"></el-option>
						</el-select>
					</div>
					<el-button :style='{"border":"0","cursor":"pointer","padding":"0 24px","margin":"10px 0 0","outline":"none","color":"#fff","borderRadius":"20px","background":"#0087a8","width":"100%","fontSize":"14px","height":"40px"}' type="primary" @click="getList()">
						<span class="icon iconfont icon-chakan14"></span>
						查询
					</el-button>
					<el-button :style='{"border":"1px solid #0087a8","cursor":"pointer","padding":"0 24px","margin":"10px 0 0","outline":"none","color":"#0087a8","borderRadius":"20px","background":"#fff","width":"100%","fontSize":"14px","height":"40px"}' @click="searchReset()">
						<span class="icon iconfont icon-chongzhi09"></span>
						重置
					</el-button>
				</el-row>
			</el-form>
			
			<div :style='{"width":"calc(100% - 200px)","padding":"20px","margin":"0 200px 0 0","background":"#fff"}'>
				<div class="table" :style='{"width":"100%","padding":"0","borderColor":"#eee","borderStyle":"solid","borderWidth":"1px 0 0 1px","background":"#fff"}'>
					<el-table
						:style='{"width":"100%","padding":"0","borderColor":"#eee","borderStyle":"solid","borderWidth":"0 1px 1px 0","color":"#999"}'
						border
						stripe
						:header-cell-style="headerStyle"
						:data="dataList"
						v-loading="dataListLoading"
						@selection-change="selectionChangeHandler">
						<el-table-column :resizable='true' type="selection" align="center" width="50"></el-table-column>
						<el-table-column :resizable='true' :sortable='false' label="索引" type="index" width="50" />
						<el-table-column :resizable='true' :sortable='false' prop="tongzhibianhao" label="通知编号" width="150">
							<template slot-scope="scope">
								{{scope.row.tongzhibianhao}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="yuyuebianhao" label="预约编号" width="150">
							<template slot-scope="scope">
								{{scope.row.yuyuebianhao}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="yishengzhanghao" label="医生账号" width="120">
							<template slot-scope="scope">
								{{scope.row.yishengzhanghao}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="zhanghao" label="用户账号" width="120">
							<template slot-scope="scope">
								{{scope.row.zhanghao}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="tongzhileixing" label="通知类型" width="150">
							<template slot-scope="scope">
								<el-tag v-if="scope.row.tongzhileixing == 1" type="success">预约成功通知</el-tag>
								<el-tag v-else-if="scope.row.tongzhileixing == 2" type="warning">就诊前24小时提醒</el-tag>
								<el-tag v-else-if="scope.row.tongzhileixing == 3" type="warning">就诊前1小时提醒</el-tag>
								<el-tag v-else-if="scope.row.tongzhileixing == 4" type="danger">就诊当天提醒</el-tag>
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="tongzhineirong" label="通知内容" min-width="200">
							<template slot-scope="scope">
								{{scope.row.tongzhineirong}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="fasongzhuangtai" label="发送状态" width="100">
							<template slot-scope="scope">
								<el-tag v-if="scope.row.fasongzhuangtai == 0" type="info">待发送</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai == 1" type="success">发送成功</el-tag>
								<el-tag v-else-if="scope.row.fasongzhuangtai == 2" type="danger">发送失败</el-tag>
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="jieshouzhuangtai" label="接收状态" width="100">
							<template slot-scope="scope">
								<el-tag v-if="scope.row.jieshouzhuangtai == 0">未接收</el-tag>
								<el-tag v-else-if="scope.row.jieshouzhuangtai == 1" type="warning">已接收</el-tag>
								<el-tag v-else-if="scope.row.jieshouzhuangtai == 2" type="success">已读</el-tag>
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="chongshicishu" label="重试次数" width="80">
							<template slot-scope="scope">
								{{scope.row.chongshicishu}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="jihuafasongshijian" label="计划发送时间" width="150">
							<template slot-scope="scope">
								{{scope.row.jihuafasongshijian}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' prop="fasongshijian" label="实际发送时间" width="150">
							<template slot-scope="scope">
								{{scope.row.fasongshijian}}
							</template>
						</el-table-column>
						<el-table-column :resizable='true' :sortable='false' label="操作" width="200" fixed="right">
							<template slot-scope="scope">
								<el-button class="view" v-if=" btnAuth('tongzhijilu','查看')" type="success" @click="detailHandler(scope.row.id)">
									<span class="icon iconfont icon-chakan14" :style='{"margin":"0 2px","fontSize":"14px","color":"#fff","height":"40px"}'></span>
									查看
								</el-button>
								<el-button class="btn8" v-if="scope.row.fasongzhuangtai == 2 && btnAuth('tongzhijilu','重试')" @click="retryHandler(scope.row.id)" type="success">
									<span class="icon iconfont icon-xihuan" :style='{"margin":"0 2px","fontSize":"14px","color":"#fff","height":"40px"}'></span>
									重试
								</el-button>
								<el-button class="del" v-if="btnAuth('tongzhijilu','删除')" type="primary" @click="deleteHandler(scope.row.id )">
									<span class="icon iconfont icon-shanchu7" :style='{"margin":"0 2px","fontSize":"14px","color":"#fff","height":"40px"}'></span>
									删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						@size-change="sizeChangeHandle"
						@current-change="currentChangeHandle"
						:current-page="pageIndex"
						background
						:page-sizes="[10, 20, 30, 50]"
						:page-size="pageSize"
						:layout="layouts.join()"
						:total="totalPage"
						prev-text="上一页 "
						next-text="下一页 "
						:hide-on-single-page="true"
						:style='{"padding":"0","margin":"20px 0 0","whiteSpace":"nowrap","color":"#333","textAlign":"center","width":"100%","fontWeight":"500"}'
					></el-pagination>
				</div>
			</div>
		</template>
		
		<!-- 添加/修改页面  将父组件的search方法传递给子组件 -->
		<add-or-update v-if="addOrUpdateFlag" :parent="this" ref="addOrUpdate"></add-or-update>
		
		<!-- 详情页 -->
		<el-dialog title="详情" :visible.sync="detailVisible" width="60%">
			<el-form ref="detailForm" :model="detailForm" label-width="120px">
				<el-form-item label="通知编号">
					<span>{{detailForm.tongzhibianhao}}</span>
				</el-form-item>
				<el-form-item label="预约编号">
					<span>{{detailForm.yuyuebianhao}}</span>
				</el-form-item>
				<el-form-item label="医生账号">
					<span>{{detailForm.yishengzhanghao}}</span>
				</el-form-item>
				<el-form-item label="用户账号">
					<span>{{detailForm.zhanghao}}</span>
				</el-form-item>
				<el-form-item label="通知类型">
					<span>
						<el-tag v-if="detailForm.tongzhileixing == 1" type="success">预约成功通知</el-tag>
						<el-tag v-else-if="detailForm.tongzhileixing == 2" type="warning">就诊前24小时提醒</el-tag>
						<el-tag v-else-if="detailForm.tongzhileixing == 3" type="warning">就诊前1小时提醒</el-tag>
						<el-tag v-else-if="detailForm.tongzhileixing == 4" type="danger">就诊当天提醒</el-tag>
					</span>
				</el-form-item>
				<el-form-item label="通知内容">
					<span>{{detailForm.tongzhineirong}}</span>
				</el-form-item>
				<el-form-item label="发送状态">
					<span>
						<el-tag v-if="detailForm.fasongzhuangtai == 0" type="info">待发送</el-tag>
						<el-tag v-else-if="detailForm.fasongzhuangtai == 1" type="success">发送成功</el-tag>
						<el-tag v-else-if="detailForm.fasongzhuangtai == 2" type="danger">发送失败</el-tag>
					</span>
				</el-form-item>
				<el-form-item label="接收状态">
					<span>
						<el-tag v-if="detailForm.jieshouzhuangtai == 0">未接收</el-tag>
						<el-tag v-else-if="detailForm.jieshouzhuangtai == 1" type="warning">已接收</el-tag>
						<el-tag v-else-if="detailForm.jieshouzhuangtai == 2" type="success">已读</el-tag>
					</span>
				</el-form-item>
				<el-form-item label="重试次数">
					<span>{{detailForm.chongshicishu}}</span>
				</el-form-item>
				<el-form-item label="计划发送时间">
					<span>{{detailForm.jihuafasongshijian}}</span>
				</el-form-item>
				<el-form-item label="实际发送时间">
					<span>{{detailForm.fasongshijian}}</span>
				</el-form-item>
				<el-form-item label="接收时间">
					<span>{{detailForm.jieshoushijian}}</span>
				</el-form-item>
				<el-form-item label="失败原因" v-if="detailForm.shibaiyuanyin">
					<span style="color: #f56c6c;">{{detailForm.shibaiyuanyin}}</span>
				</el-form-item>
			</el-form>
			<span slot="footer" class="dialog-footer">
				<el-button @click="detailVisible = false">关 闭</el-button>
			</span>
		</el-dialog>
	</div>
</template>

<script>
import axios from 'axios'
import AddOrUpdate from "./add-or-update";
export default {
	data() {
		return {
			searchForm: {
				yishengzhanghao: '',
				zhanghao: '',
				fasongzhuangtai: null,
				jieshouzhuangtai: null,
			},
			dataList: [],
			pageIndex: 1,
			pageSize: 10,
			totalPage: 0,
			dataListLoading: false,
			dataListSelections: [],
			showFlag: true,
			addOrUpdateFlag: false,
			detailVisible: false,
			detailForm: {},
			layouts: ["total","prev","pager","next","sizes","jumper"],
		}
	},
	created() {
		this.getList();
	},
	components: {
		AddOrUpdate,
	},
	methods: {
		getList() {
			this.dataListLoading = true;
			let params = {
				page: this.pageIndex,
				limit: this.pageSize,
				sort: 'id',
				order: 'desc',
			}
			if(this.searchForm.yishengzhanghao) {
				params['yishengzhanghao'] = `%${this.searchForm.yishengzhanghao}%`
				params['yishengzhanghao'] = `%${this.searchForm.yishengzhanghao}%`
			}
			if(this.searchForm.zhanghao) {
				params['zhanghao'] = `%${this.searchForm.zhanghao}%`
				params['zhanghao'] = `%${this.searchForm.zhanghao}%`
			}
			if(this.searchForm.fasongzhuangtai !== null && this.searchForm.fasongzhuangtai !== '') {
				params['fasongzhuangtai'] = this.searchForm.fasongzhuangtai
			}
			if(this.searchForm.jieshouzhuangtai !== null && this.searchForm.jieshouzhuangtai !== '') {
				params['jieshouzhuangtai'] = this.searchForm.jieshouzhuangtai
			}
			this.$http({
				url: "tongzhijilu/page",
				method: "get",
				params: params
			}).then(({ data }) => {
				if (data && data.code === 0) {
					this.dataList = data.data.list;
					this.totalPage = data.data.total;
				} else {
					this.dataList = [];
					this.totalPage = 0;
				}
				this.dataListLoading = false;
			});
		},
		//查询条件切换
		queryChange(){
			this.searchForm = {}
			this.getList();
		},
		// 重置
		searchReset(){
			this.searchForm = {}
			this.getList();
		},
		// 每页数
		sizeChangeHandle(val) {
			this.pageSize = val;
			this.pageIndex = 1;
			this.getList();
		},
		// 当前页
		currentChangeHandle(val) {
			this.pageIndex = val;
			this.getList();
		},
		// 多选
		selectionChangeHandler(val) {
			this.dataListSelections = val;
		},
		// 详情
		detailHandler(id) {
			this.$http({
				url: `tongzhijilu/info/${id}`,
				method: "get"
			}).then(({ data }) => {
				if (data && data.code === 0) {
					this.detailForm = data.data;
					this.detailVisible = true;
				}
			});
		},
		// 重试发送
		retryHandler(id) {
			this.$confirm(`确定要重试发送该通知吗?`, `提示`, {
				confirmButtonText: "确定",
				cancelButtonText: "取消",
				type: "warning"
			}).then(() => {
				this.$http({
					url: `tongzhijilu/retry/${id}`,
					method: "post",
					data: {}
				}).then(({ data }) => {
					if (data && data.code === 0) {
						this.$message({
							message: "重试成功",
							type: "success",
							duration: 1500,
							onClose: () => {
								this.getList();
							}
						});
					} else {
						this.$message.error(data.msg);
					}
				});
			});
		},
		// 删除
		deleteHandler(id) {
			var ids = id ? [id] : this.dataListSelections.map(item => {
				return item.id
			});
			this.$confirm(`确定进行[${id ? "删除" : "批量删除"}]操作?`, "提示", {
				confirmButtonText: "确定",
				cancelButtonText: "取消",
				type: "warning"
			}).then(() => {
				this.$http({
					url: "tongzhijilu/delete",
					method: "post",
					data: ids
				}).then(({ data }) => {
					if (data && data.code === 0) {
						this.$message({
							message: "操作成功",
							type: "success",
							duration: 1500,
							onClose: () => {
								this.getList();
							}
						});
					} else {
						this.$message.error(data.msg);
					}
				});
			});
		},
		headerStyle({row, columnHeader, rowIndex, columnIndex}){
			return 'border-color:#eee;color:#fff;background:#0087a8'
		},
	}
}
</script>

<style lang="scss" scoped>
// 表格样式
.el-table {
	margin-top: 20px;
}
// 操作按钮样式
.view, .del, .btn8 {
	margin: 0 4px;
}
</style>
