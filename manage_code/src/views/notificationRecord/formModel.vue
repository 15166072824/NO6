<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="50%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row >
					<el-col :span="24">
						<el-form-item label="通知类型" prop="notificationType">
							<el-input class="list_inp" v-model="form.notificationType" :readonly="true" placeholder="通知类型" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="关联ID" prop="relatedId">
							<el-input class="list_inp" v-model="form.relatedId" :readonly="true" placeholder="关联ID" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="接收人" prop="recipient">
							<el-input class="list_inp" v-model="form.recipient" :readonly="true" placeholder="接收人" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="手机号" prop="phone">
							<el-input class="list_inp" v-model="form.phone" :readonly="true" placeholder="手机号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知内容" prop="content">
							<el-input class="list_inp" v-model="form.content" type="textarea" :rows="4" :readonly="true" placeholder="通知内容" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="状态" prop="status">
							<el-tag v-if="form.status === 'pending'" type="info">待发送</el-tag>
							<el-tag v-else-if="form.status === 'success'" type="success">成功</el-tag>
							<el-tag v-else-if="form.status === 'failed'" type="warning">失败</el-tag>
							<el-tag v-else-if="form.status === 'failed_final'" type="danger">最终失败</el-tag>
							<el-tag v-else>{{form.status}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="重试次数" prop="retryCount">
							<el-input class="list_inp" v-model="form.retryCount" :readonly="true" placeholder="重试次数">
								<template #append>/{{form.maxRetryCount}}</template>
							</el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="发送时间" prop="sendTime">
							<el-input class="list_inp" v-model="form.sendTime" :readonly="true" placeholder="发送时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="最后重试时间" prop="lastRetryTime">
							<el-input class="list_inp" v-model="form.lastRetryTime" :readonly="true" placeholder="最后重试时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="错误信息" prop="errorMessage">
							<el-input class="list_inp" v-model="form.errorMessage" type="textarea" :rows="3" :readonly="true" placeholder="错误信息" />
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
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
	//基础信息
	const tableName = 'notificationRecord'
	const formName = '通知记录'
	//基础信息
	//form表单
	const form = ref({})
	const disabledForm = ref({})
	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
    
	const rules = ref({})
	//表单验证
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')

	//重置
	const resetForm = () => {
		form.value = {
			notificationType: '',
			relatedId: '',
			recipient: '',
			phone: '',
			content: '',
			status: '',
			retryCount: 0,
			maxRetryCount: 3,
			sendTime: '',
			lastRetryTime: '',
			errorMessage: '',
		}
	}
	//获取info
	const getInfo = ()=>{
		context?.$http({
			url: `${tableName}/info/${id.value}`,
			method: 'get'
		}).then(res => {
			form.value = res.data.data
			formVisible.value = true
		})
	}
	//初始化
	const init=(formId=null,formType='add')=>{
		resetForm()
		if(formId){
			id.value = formId
			type.value = formType
		}
		if(formType == 'info'){
			isAdd.value = false
			formTitle.value = '查看' + formName
			getInfo()
		}
	}
	//初始化
	//声明父级调用
	defineExpose({
		init
	})
	//关闭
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
			}
		}
	}
</style>
