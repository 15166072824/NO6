
&lt;template&gt;
	&lt;div&gt;
		&lt;div class="center_view"&gt;
			&lt;div class="list_search_view"&gt;
				&lt;el-form :model="searchQuery" class="search_form" &gt;
					&lt;div class="search_view"&gt;
						&lt;div class="search_label"&gt;
							医生账号：
						&lt;/div&gt;
						&lt;div class="search_box"&gt;
							&lt;el-input class="search_inp" v-model="searchQuery.yishengzhanghao" placeholder="医生账号"
								clearable&gt;
							&lt;/el-input&gt;
						&lt;/div&gt;
					&lt;/div&gt;
					&lt;div class="search_view"&gt;
						&lt;div class="search_label"&gt;
							账号：
						&lt;/div&gt;
						&lt;div class="search_box"&gt;
							&lt;el-input class="search_inp" v-model="searchQuery.zhanghao" placeholder="账号"
								clearable&gt;
							&lt;/el-input&gt;
						&lt;/div&gt;
					&lt;/div&gt;
					&lt;div class="search_btn_view"&gt;
						&lt;el-button class="search_btn" type="primary" @click="searchClick()" size="small"&gt;搜索&lt;/el-button&gt;
					&lt;/div&gt;
				&lt;/el-form&gt;
				&lt;div class="btn_view"&gt;
					&lt;el-button class="add_btn" type="success" @click="addClick" v-if="btnAuth('jiuzhentongzhi','新增')"&gt;
						&lt;i class="iconfont icon-xinzeng1"&gt;&lt;/i&gt;
						新增
					&lt;/el-button&gt;
					&lt;el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('jiuzhentongzhi','删除')"&gt;
						&lt;i class="iconfont icon-shanchu4"&gt;&lt;/i&gt;
						删除
					&lt;/el-button&gt;
					&lt;el-button class="info_btn" type="primary" @click="viewFailedNotifications"&gt;
						&lt;i class="iconfont icon-sousuo2"&gt;&lt;/i&gt;
						查看失败通知
					&lt;/el-button&gt;
					&lt;el-button class="retry_btn" type="warning" :disabled="selRows.length?false:true" @click="retrySelectedNotifications"&gt;
						&lt;i class="iconfont icon-refresh"&gt;&lt;/i&gt;
						批量重试
					&lt;/el-button&gt;
				&lt;/div&gt;
			&lt;/div&gt;
			&lt;el-table
				v-loading="listLoading"
				border
				:stripe='false'
				@selection-change="handleSelectionChange"
				ref="table"
				v-if="btnAuth('jiuzhentongzhi','查看')"
				:data="list"
				@row-click="listChange"&gt;
				&lt;el-table-column :resizable='true' align="left" header-align="left" type="selection" width="55" /&gt;
				&lt;el-table-column label="序号" width="70" :resizable='true' align="left" header-align="left"&gt;
					&lt;template #default="scope"&gt;{{ (listQuery.page-1)*listQuery.limit+scope.$index + 1}}&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhibianhao"
					label="通知编号"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.tongzhibianhao}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="yishengzhanghao"
					label="医生账号"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.yishengzhanghao}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="dianhua"
					label="电话"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.dianhua}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jiuzhenshijian"
					label="就诊时间"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.jiuzhenshijian}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhishijian"
					label="通知时间"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.tongzhishijian}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="zhanghao"
					label="账号"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.zhanghao}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shouji"
					label="手机"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.shouji}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhibeizhu"
					label="通知备注"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.tongzhibeizhu}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhileixing"
					label="通知类型"&gt;
					&lt;template #default="scope"&gt;
						&lt;el-tag v-if="scope.row.tongzhileixing == 1" type="success"&gt;预约成功通知&lt;/el-tag&gt;
						&lt;el-tag v-else-if="scope.row.tongzhileixing == 2" type="primary"&gt;就诊前1天提醒&lt;/el-tag&gt;
						&lt;el-tag v-else-if="scope.row.tongzhileixing == 3" type="warning"&gt;就诊前2小时提醒&lt;/el-tag&gt;
						&lt;el-tag v-else type="info"&gt;未知&lt;/el-tag&gt;
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhizhuangtai"
					label="通知状态"&gt;
					&lt;template #default="scope"&gt;
						&lt;el-tag v-if="scope.row.tongzhizhuangtai == 0" type="info"&gt;待发送&lt;/el-tag&gt;
						&lt;el-tag v-else-if="scope.row.tongzhizhuangtai == 1" type="success"&gt;已发送&lt;/el-tag&gt;
						&lt;el-tag v-else-if="scope.row.tongzhizhuangtai == 2" type="danger"&gt;发送失败&lt;/el-tag&gt;
						&lt;el-tag v-else type="info"&gt;未知&lt;/el-tag&gt;
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="100"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongzhuangtai"
					label="接收状态"&gt;
					&lt;template #default="scope"&gt;
						&lt;el-tag v-if="scope.row.fasongzhuangtai == 0" type="info"&gt;未接收&lt;/el-tag&gt;
						&lt;el-tag v-else-if="scope.row.fasongzhuangtai == 1" type="success"&gt;已接收&lt;/el-tag&gt;
						&lt;el-tag v-else type="info"&gt;未知&lt;/el-tag&gt;
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="80"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chongshicishu"
					label="重试次数"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.chongshicishu}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shibaiyuanyin"
					label="失败原因"&gt;
					&lt;template #default="scope"&gt;
						{{scope.row.shibaiyuanyin}}
					&lt;/template&gt;
				&lt;/el-table-column&gt;
				&lt;el-table-column label="操作" width="400" :resizable='true' :sortable='true' align="left" header-align="left"&gt;
					&lt;template #default="scope"&gt;
						&lt;el-button class="view_btn" type="info" v-if=" btnAuth('jiuzhentongzhi','查看')" @click="infoClick(scope.row.id)"&gt;
							&lt;i class="iconfont icon-sousuo2"&gt;&lt;/i&gt;
							查看
						&lt;/el-button&gt;
						&lt;el-button class="edit_btn" type="primary" @click="editClick(scope.row.id)" v-if=" btnAuth('jiuzhentongzhi','修改')"&gt;
							&lt;i class="iconfont icon-xiugai5"&gt;&lt;/i&gt;
							修改						&lt;/el-button&gt;
						&lt;el-button class="del_btn" type="danger" @click="delClick(scope.row.id)"  v-if="btnAuth('jiuzhentongzhi','删除')"&gt;
							&lt;i class="iconfont icon-shanchu4"&gt;&lt;/i&gt;
							删除						&lt;/el-button&gt;
						&lt;el-button class="retry_single_btn" type="warning" v-if="scope.row.tongzhizhuangtai == 2" @click="retrySingleNotification(scope.row.id)"&gt;
							&lt;i class="iconfont icon-refresh"&gt;&lt;/i&gt;
							重试
						&lt;/el-button&gt;
						&lt;el-button class="cross_btn" v-if="btnAuth('jiuzhentongzhi','签到')" type="success" @click="jiuzhenqiandaoCrossAddOrUpdateHandler(scope.row,'cross','','','','')"&gt;
							&lt;i class="iconfont icon-dingdan3"&gt;&lt;/i&gt;
							签到
						&lt;/el-button&gt;
					&lt;/template&gt;
				&lt;/el-table-column&gt;
			&lt;/el-table&gt;
			&lt;el-pagination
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
				@current-change="currentChange"  /&gt;
		&lt;/div&gt;
		&lt;formModel ref="formRef" @formModelChange="formModelChange"&gt;&lt;/formModel&gt;
		&lt;jiuzhenqiandaoFormModel ref="jiuzhenqiandaoFormModelRef" @formModelChange="formModelChange"&gt;&lt;/jiuzhenqiandaoFormModel&gt;
	&lt;/div&gt;
&lt;/template&gt;
&lt;script setup&gt;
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
	const user = computed(()=&gt;store.getters['user/session'])
	const avatar = ref(store.state.user.avatar)
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	import formModel from './formModel.vue'
	//基础信息

	const tableName = 'jiuzhentongzhi'
	const formName = '就诊通知'
	const route = useRoute()
	//基础信息
	onMounted(()=&gt;{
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
	const listChange = (row) =&gt;{
		nextTick(()=&gt;{
			//table.value.clearSelection()
			table.value.toggleRowSelection(row)
		})
	}
	//列表
	const getList = () =&gt; {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery.value))
		params['sort'] = 'id'
		params['order'] = 'desc'
		if(searchQuery.value.yishengzhanghao&amp;&amp;searchQuery.value.yishengzhanghao!=''){
			params['yishengzhanghao'] = '%' + searchQuery.value.yishengzhanghao + '%'
		}
		if(searchQuery.value.zhanghao&amp;&amp;searchQuery.value.zhanghao!=''){
			params['zhanghao'] = '%' + searchQuery.value.zhanghao + '%'
		}
		context.$http({
			url: `${tableName}/page`,
			method: 'get',
			params: params
		}).then(res =&gt; {
			listLoading.value = false
			list.value = res.data.data.list
			total.value = Number(res.data.data.total)
		})
	}
	//查看失败通知
	const viewFailedNotifications = () =&gt; {
		context.$http({
			url: `${tableName}/failed`,
			method: 'get'
		}).then(res =&gt; {
			list.value = res.data.data
			total.value = res.data.data.length
		})
	}
	//重试单个通知
	const retrySingleNotification = (id) =&gt; {
		ElMessageBox.confirm(`是否重试该通知？`, '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() =&gt; {
			context.$http({
				url: `${tableName}/retry/${id}`,
				method: 'get'
			}).then(res =&gt; {
				context?.$toolUtil.message('操作成功', 'success',()=&gt;{
					getList()
				})
			})
		}).catch(_ =&gt; {})
	}
	//批量重试通知
	const retrySelectedNotifications = () =&gt; {
		let ids = []
		if (selRows.value.length) {
			for (let x in selRows.value) {
				ids.push(selRows.value[x].id)
			}
		} else {
			return false
		}
		ElMessageBox.confirm(`是否重试选中的通知？`, '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() =&gt; {
			context.$http({
				url: `${tableName}/retryBatch`,
				method: 'post',
				data: ids
			}).then(res =&gt; {
				context?.$toolUtil.message(res.data.msg, 'success',()=&gt;{
					getList()
				})
			})
		}).catch(_ =&gt; {})
	}
	//删
	const delClick = (id) =&gt; {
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
		}).then(() =&gt; {
			context.$http({
				url: `${tableName}/delete`,
				method: 'post',
				data: ids.value
			}).then(res =&gt; {
				context?.$toolUtil.message('删除成功', 'success',()=&gt;{
					getList()
				})
			})
		}).catch(_ =&gt; {})
	}
	//多选
	const handleSelectionChange = (e) =&gt; {
		selRows.value = e
	}
	//列表数据
	//分页
	const total = ref(0)
	const layouts = ref(["total","prev","pager","next","sizes","jumper"])
	const sizeChange = (size) =&gt; {
		listQuery.value.limit = size
		getList()
	}
	const currentChange = (page) =&gt; {
		listQuery.value.page = page
		getList()
	}
	//分页
	//权限验证
	const btnAuth = (e,a)=&gt;{
		return context?.$toolUtil.isAuth(e,a)
	}
	//搜索
	const searchClick = () =&gt; {
		listQuery.value.page = 1
		getList()
	}
	//表单
	const formRef = ref(null)
	const formModelChange=()=&gt;{
		searchClick()
	}
	const addClick = ()=&gt;{
		formRef.value.init()
	}
	const editClick = (id=null)=&gt;{
		if(id){
			formRef.value.init(id,'edit')
			return
		}
		if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'edit')
		}
	}

	const infoClick = (id=null)=&gt;{
		if(id){
			formRef.value.init(id,'info')
		}
		else if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'info')
		}
	}
	// 表单
	// 预览文件
	const preClick = (file) =&gt;{
		if(!file){
			context?.$toolUtil.message('文件不存在','error')
		}
		window.open(context?.$config.url + file)
	}
	// 下载文件
	const download = (file) =&gt; {
		if(!file){
			context?.$toolUtil.message('文件不存在','error')
		}
		let arr = file.replace(new RegExp('file/', "g"), "")
		axios.get((location.href.split(context?.$config.name).length&gt;1 ? location.href.split(context?.$config.name)[0] :'') + context?.$config.name + '/file/download?fileName=' + arr, {
			headers: {
				token: context?.$toolUtil.storageGet('Token')
			},
			responseType: "blob"
		}).then(({
			data
		}) =&gt; {
			const binaryData = [];
			binaryData.push(data);
			const objectUrl = window.URL.createObjectURL(new Blob(binaryData, {
				type: 'application/pdf;chartset=UTF-8'
			}))
			const a = document.createElement('a')
			a.href = objectUrl
			a.download = arr
			// a.click()
			// 下面这个写法兼容火狐
			a.dispatchEvent(new MouseEvent('click', {
				bubbles: true,
				cancelable: true,
				view: window
			}))
			window.URL.revokeObjectURL(data)
		})
	}
	import jiuzhenqiandaoFormModel from '@/views/jiuzhenqiandao/formModel'
	const jiuzhenqiandaoFormModelRef = ref(null)
    const jiuzhenqiandaoCrossAddOrUpdateHandler = (row,type,crossOptAudit,crossOptPay,statusColumnName,tips,statusColumnValue) =&gt; {
		if(statusColumnName!=''&amp;&amp;!statusColumnName.startsWith("[")) {
			var obj = row
			for (var o in obj){
				if(o==statusColumnName &amp;&amp; obj[o]==statusColumnValue){
					context?.$toolUtil.message(tips,'error')
					return;
				}
			}
		}
		nextTick(()=&gt;{
			jiuzhenqiandaoFormModelRef.value.init(row.id,'cross','签到',row,'jiuzhentongzhi',statusColumnName,tips,statusColumnValue)
		})
    }
	//初始化
	const init = () =&gt; {
		getList()
	}
	init()
&lt;/script&gt;
&lt;style lang="scss" scoped&gt;

	// 操作盒子
	.list_search_view {
		// 搜索盒子
		.search_form {
			// 子盒子
			.search_view {
				// 搜索label
				.search_label {
				}
				// 搜索item
				.search_box {
					// 输入框
					:deep(.search_inp) {
					}
				}
			}
			// 搜索按钮盒子
			.search_btn_view {
				// 搜索按钮
				.search_btn {
				}
				// 搜索按钮-悬浮
				.search_btn:hover {
				}
			}
		}
		//头部按钮盒子
		.btn_view {
			// 其他
			:deep(.el-button--default){
			}
			// 其他-悬浮
			:deep(.el-button--default:hover){
			}
			// 新增
			:deep(.el-button--success){
			}
			// 新增-悬浮
			:deep(.el-button--success:hover){
			}
			// 删除
			:deep(.el-button--danger){
			}
			// 删除-悬浮
			:deep(.el-button--danger:hover){
			}
			// 统计
			:deep(.el-button--warning){
			}
			// 统计-悬浮
			:deep(.el-button--warning:hover){
			}
		}
	}
	// 表格样式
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
							// 编辑
							.el-button--primary {
							}
							// 编辑-悬浮
							.el-button--primary:hover {
							}
							// 详情
							.el-button--info {
							}
							// 详情-悬浮
							.el-button--info:hover {
							}
							// 删除
							.el-button--danger {
							}
							// 删除-悬浮
							.el-button--danger:hover {
							}
							// 跨表
							.el-button--success {
							}
							// 跨表-悬浮
							.el-button--success:hover {
							}
							// 操作
							.el-button--warning {
							}
							// 操作-悬浮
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
	// 分页器
	.el-pagination {
		// 总页码
		:deep(.el-pagination__total) {
		}
		// 上一页
		:deep(.btn-prev) {
		}
		// 下一页
		:deep(.btn-next) {
		}
		// 上一页禁用
		:deep(.btn-prev:disabled) {
		}
		// 下一页禁用
		:deep(.btn-next:disabled) {
		}
		// 页码
		:deep(.el-pager) {
			// 数字
			.number {
			}
			// 数字悬浮
			.number:hover {
			}
			// 选中
			.number.is-active {
			}
		}
		// sizes
		:deep(.el-pagination__sizes) {
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 28px;
			height: 28px;
			.el-select {
			}
		}
		// 跳页
		:deep(.el-pagination__jump) {
			// 输入框
			.el-input {
			}
		}
	}
&lt;/style&gt;

