<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="50%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row >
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
						<el-form-item label="账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" :readonly="true" placeholder="账号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="手机" prop="shouji">
							<el-input class="list_inp" v-model="form.shouji" :readonly="true" placeholder="手机" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="医生账号" prop="yishengzhanghao">
							<el-input class="list_inp" v-model="form.yishengzhanghao" :readonly="true" placeholder="医生账号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="发送状态" prop="songdazhuangtai">
							<el-tag v-if="form.songdazhuangtai === '发送成功'" type="success">{{form.songdazhuangtai}}</el-tag>
							<el-tag v-else-if="form.songdazhuangtai === '发送失败'" type="danger">{{form.songdazhuangtai}}</el-tag>
							<el-tag v-else type="info">{{form.songdazhuangtai}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="重试次数" prop="chongshicishu">
							<el-input class="list_inp" v-model="form.chongshicishu" :readonly="true" placeholder="重试次数" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="发送时间" prop="songdashijian">
							<el-input class="list_inp" v-model="form.songdashijian" :readonly="true" placeholder="发送时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="下次重试时间" prop="xiayicishijian">
							<el-input class="list_inp" v-model="form.xiayicishijian" :readonly="true" placeholder="下次重试时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="错误信息" prop="cuowuxinxi">
							<el-input class="list_inp" v-model="form.cuowuxinxi" :readonly="true" type="textarea" :rows="4" placeholder="错误信息" />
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

	const tableName = 'tongzhijilu'
	const formName = '通知发送记录'

	const form = ref({})
	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
    
	const rules = ref({
	})
	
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
			}
		}
	}
</style>
