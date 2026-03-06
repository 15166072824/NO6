<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="50%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row>
					<el-col :span="24">
						<el-form-item label="通知编号" prop="tongzhibianhao">
							<el-input class="list_inp" v-model="form.tongzhibianhao" :readonly="true" placeholder="通知编号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知类型" prop="tongzhileixing">
							<el-input class="list_inp" v-model="form.tongzhileixing" :readonly="true" placeholder="通知类型" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知状态" prop="zhuangtai">
							<el-tag type="success" v-if="form.zhuangtai=='成功'">成功</el-tag>
							<el-tag type="danger" v-if="form.zhuangtai=='失败'">失败</el-tag>
							<el-tag type="warning" v-if="form.zhuangtai=='待发送'">待发送</el-tag>
							<el-tag type="info" v-if="form.zhuangtai=='已放弃'">已放弃</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="医生账号" prop="yishengzhanghao">
							<el-input class="list_inp" v-model="form.yishengzhanghao" :readonly="true" placeholder="医生账号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="电话" prop="dianhua">
							<el-input class="list_inp" v-model="form.dianhua" :readonly="true" placeholder="电话" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="就诊时间" prop="jiuzhenshijian">
							<el-input class="list_inp" v-model="form.jiuzhenshijian" :readonly="true" placeholder="就诊时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知时间" prop="tongzhishijian">
							<el-input class="list_inp" v-model="form.tongzhishijian" :readonly="true" placeholder="通知时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="用户账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" :readonly="true" placeholder="用户账号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="用户手机" prop="shouji">
							<el-input class="list_inp" v-model="form.shouji" :readonly="true" placeholder="用户手机" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="重试次数" prop="chongshicishu">
							<el-input class="list_inp" v-model="form.chongshicishu" :readonly="true" placeholder="重试次数" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="最后更新" prop="zuizhongxinshijian">
							<el-input class="list_inp" v-model="form.zuizhongxinshijian" :readonly="true" placeholder="最后更新" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="错误信息" prop="cuowuxinxi">
							<el-input class="list_inp" v-model="form.cuowuxinxi" type="textarea" :readonly="true" placeholder="错误信息" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知备注" prop="tongzhibeizhu">
							<el-input class="list_inp" v-model="form.tongzhibeizhu" type="textarea" :readonly="true" placeholder="通知备注" />
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
			<template #footer>
				<span class="formModel_btn_box">
					<el-button class="cancel_btn" @click="closeClick">关闭</el-button>
				</span>
			</template>
		</el-dialog>
	</div>
</template>
<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance,
		nextTick,
		computed,
		defineEmits
	} from 'vue'
    import {
        useStore
    } from 'vuex';
    const store = useStore()
    const user = computed(()=>store.getters['user/session'])
	const context = getCurrentInstance()?.appContext.config.globalProperties;	
	const emit = defineEmits(['formModelChange'])
	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	
	const form = ref({})
	const disabledForm = ref({})
	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
    
	const rules = ref({})
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')

	const resetForm = () => {
		form.value = {}
	}
	
	const getInfo = ()=>{
		context?.$http({
			url: `${tableName}/info/${id.value}`,
			method: 'get'
		}).then(res => {
			form.value = res.data.data
			formVisible.value = true
		})
	}
	
	const init=(formId=null,formType='add',formNames='',row=null,table=null,statusColumnName=null,tips=null,statusColumnValue=null)=>{
		resetForm()
		if(formId){
			id.value = formId
			type.value = formType
		}
		if(formType == 'add'){
			isAdd.value = true
			formTitle.value = '新增' + formName
			formVisible.value = true
		}else if(formType == 'info'){
			isAdd.value = false
			formTitle.value = '查看' + formName
			getInfo()
		}else if(formType == 'edit'){
			isAdd.value = true
			formTitle.value = '修改' + formName
			getInfo()
		}
	}
	
	defineExpose({
		init
	})
	
	const closeClick = () => {
		formVisible.value = false
	}
</script>
<style lang="scss" scoped>
	.formModel_form{
		:deep(.el-form-item) {
			.el-form-item__label {
			}
			.el-form-item__content {
				.list_inp {
				}
				.list_date {
				}
			}
		}
	}
	.formModel_btn_box {
		.cancel_btn {
		}
		.cancel_btn:hover {
		}
		
		.confirm_btn {
		}
		.confirm_btn:hover {
		}
	}
</style>
