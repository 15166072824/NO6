<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="50%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row >
					<el-col :span="24">
						<el-form-item label="预约编号" prop="yuyuebianhao">
							<el-input class="list_inp" v-model="form.yuyuebianhao" placeholder="预约编号" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="医生账号" prop="yishengzhanghao">
							<el-input class="list_inp" v-model="form.yishengzhanghao" placeholder="医生账号" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="用户账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" placeholder="用户账号" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知类型" prop="tongzhileixing">
							<el-select class="list_sel" v-model="form.tongzhileixing" placeholder="通知类型" :disabled="true">
								<el-option label="预约成功" :value="1"></el-option>
								<el-option label="24小时提醒" :value="2"></el-option>
								<el-option label="1小时提醒" :value="3"></el-option>
								<el-option label="其他" :value="4"></el-option>
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知内容" prop="tongzhineirong">
							<el-input class="list_inp" v-model="form.tongzhineirong" placeholder="通知内容" type="textarea" :rows="4" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="发送状态" prop="fasongzhuangtai">
							<el-select class="list_sel" v-model="form.fasongzhuangtai" placeholder="发送状态" :disabled="true">
								<el-option label="待发送" :value="0"></el-option>
								<el-option label="发送成功" :value="1"></el-option>
								<el-option label="发送失败" :value="2"></el-option>
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="发送时间" prop="fasongshijian">
							<el-input class="list_inp" v-model="form.fasongshijian" placeholder="发送时间" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="接收状态" prop="jieshouzhuangtai">
							<el-select class="list_sel" v-model="form.jieshouzhuangtai" placeholder="接收状态" :disabled="true">
								<el-option label="未接收" :value="0"></el-option>
								<el-option label="已接收" :value="1"></el-option>
								<el-option label="已读" :value="2"></el-option>
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="接收时间" prop="jieshoushijian">
							<el-input class="list_inp" v-model="form.jieshoushijian" placeholder="接收时间" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="重试次数" prop="chongshicishu">
							<el-input class="list_inp" v-model="form.chongshicishu" placeholder="重试次数" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="失败原因" prop="shibaiyuanyin">
							<el-input class="list_inp" v-model="form.shibaiyuanyin" placeholder="失败原因" type="textarea" :rows="3" :readonly="true" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="计划发送时间" prop="jihuafasongshijian">
							<el-input class="list_inp" v-model="form.jihuafasongshijian" placeholder="计划发送时间" :readonly="true" />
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
	//基础信息
	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	//基础信息
	//form表单
	const form = ref({})
	const formVisible = ref(false)
	const formTitle = ref('')
    
	const rules = ref({})
	//表单验证
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')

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
		if(formId){
			id.value = formId
			type.value = formType
		}
		if(formType == 'info'){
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
