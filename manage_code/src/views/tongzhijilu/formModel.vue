<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="60%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" label-width="120px">
				<el-row >
					<el-col :span="12">
						<el-form-item label="预约编号">
							<el-input class="list_inp" v-model="form.yuyuebianhao" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="通知编号">
							<el-input class="list_inp" v-model="form.tongzhibianhao" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="医生账号">
							<el-input class="list_inp" v-model="form.yishengzhanghao" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="用户账号">
							<el-input class="list_inp" v-model="form.zhanghao" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="用户手机">
							<el-input class="list_inp" v-model="form.shouji" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="通知类型">
							<el-tag v-if="form.tongzhileixing=='预约成功'" type="success">{{form.tongzhileixing}}</el-tag>
							<el-tag v-else-if="form.tongzhileixing=='就诊前一天提醒'" type="warning">{{form.tongzhileixing}}</el-tag>
							<el-tag v-else type="info">{{form.tongzhileixing}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知内容">
							<el-input type="textarea" :rows="3" v-model="form.tongzhineirong" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="发送时间">
							<el-input class="list_inp" v-model="form.fasongshijian" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="接收状态">
							<el-tag v-if="form.jieshouzhuangtai=='发送成功'" type="success">{{form.jieshouzhuangtai}}</el-tag>
							<el-tag v-else-if="form.jieshouzhuangtai=='发送失败'" type="danger">{{form.jieshouzhuangtai}}</el-tag>
							<el-tag v-else type="info">{{form.jieshouzhuangtai}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24" v-if="form.shibaiyuanyin">
						<el-form-item label="失败原因">
							<el-input type="textarea" :rows="2" v-model="form.shibaiyuanyin" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="重试次数">
							<el-input class="list_inp" v-model="form.chongshicishu" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="最终状态">
							<el-tag v-if="form.zuizhongzhuangtai=='成功'" type="success">{{form.zuizhongzhuangtai}}</el-tag>
							<el-tag v-else-if="form.zuizhongzhuangtai=='失败'" type="danger">{{form.zuizhongzhuangtai}}</el-tag>
							<el-tag v-else type="warning">{{form.zuizhongzhuangtai}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24" v-if="form.chulibeizhu">
						<el-form-item label="处理备注">
							<el-input type="textarea" :rows="2" v-model="form.chulibeizhu" :readonly="true" />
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
	const formVisible = ref(false)
	const formTitle = ref('')
	
	const id = ref(0)
	const type = ref('')

	const getInfo = ()=>{
		context?.$http({
			url: `${tableName}/info/${id.value}`,
			method: 'get'
		}).then(res => {
			form.value = res.data.data
			formVisible.value = true
		})
	}

	const init=(formId=null,formType='info')=>{
		if(formId){
			id.value = formId
			type.value = formType
		}
		if(formType == 'info'){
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
</style>
