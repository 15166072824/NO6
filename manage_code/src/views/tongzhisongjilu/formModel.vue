<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="50%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row >
					<el-col :span="24">
						<el-form-item label="通知编号" prop="tongzhibianhao">
							<el-input class="list_inp" v-model="form.tongzhibianhao" placeholder="通知编号"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="医生账号" prop="yishengzhanghao">
							<el-input class="list_inp" v-model="form.yishengzhanghao" placeholder="医生账号"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" placeholder="账号"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="通知类型" prop="tongzhileixing">
							<el-input class="list_inp" v-model="form.tongzhileixing" placeholder="通知类型"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="通知内容" prop="tongzhineirong">
							<el-input v-model="form.tongzhineirong" placeholder="通知内容" type="textarea"
							:readonly="true"
							/>
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="发送状态" prop="songzhuangtai">
							<el-input class="list_inp" v-model="form.songzhuangtai" placeholder="发送状态"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="重试次数" prop="chongshi">
							<el-input class="list_inp" v-model="form.chongshi" placeholder="重试次数"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="最后发送时间" prop="zuihoufasong">
							<el-input class="list_inp" v-model="form.zuihoufasong" placeholder="最后发送时间"
                                type="text"
								:readonly="true" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="错误信息" prop="cuowuxinxi">
							<el-input v-model="form.cuowuxinxi" placeholder="错误信息" type="textarea"
							:readonly="true"
							/>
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
	const tableName = 'tongzhisongjilu'
	const formName = '通知发送记录'
	const form = ref({})
	const disabledForm = ref({
        tongzhibianhao : false,
        yishengzhanghao : false,
        zhanghao : false,
        tongzhileixing : false,
        tongzhineirong : false,
        songzhuangtai : false,
        chongshi : false,
        zuihoufasong : false,
        cuowuxinxi : false,
	})
	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
    
	const rules = ref({
		tongzhibianhao: [],
		yishengzhanghao: [],
		zhanghao: [],
		tongzhileixing: [],
		tongzhineirong: [],
		songzhuangtai: [],
		chongshi: [],
		zuihoufasong: [],
		cuowuxinxi: [],
	})
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')

	const resetForm = () => {
		form.value = {
			tongzhibianhao: '',
			yishengzhanghao: '',
			zhanghao: '',
			tongzhileixing: '',
			tongzhineirong: '',
			songzhuangtai: '',
			chongshi: '',
			zuihoufasong: '',
			cuowuxinxi: '',
		}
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
				.el-textarea__inner {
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
