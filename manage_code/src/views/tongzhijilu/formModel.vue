<template>
	<div class="formModel_dialog">
		<el-dialog
			:title="formTitle"
			v-model="formVisible"
			width="60%"
			@close="closeClick"
		>
			<div class="formModel_form">
				<el-form
					ref="formRef"
					:model="form"
					label-width="120px"
				>
					<el-row>
						<el-col :span="12">
							<el-form-item label="预约编号" prop="yuyuebianhao">
								<el-input class="list_inp" v-model="form.yuyuebianhao" placeholder="预约编号"
                                type="text"
									:readonly="true" />
							</el-form-item>
						</el-col>
						<el-col :span="12">
							<el-form-item label="用户账号" prop="zhanghao">
								<el-input class="list_inp" v-model="form.zhanghao" placeholder="用户账号"
                                type="text"
									:readonly="true" />
							</el-form-item>
						</el-col>
						<el-col :span="12">
							<el-form-item label="医生账号" prop="yishengzhanghao">
								<el-input class="list_inp" v-model="form.yishengzhanghao" placeholder="医生账号"
                                type="text"
									:readonly="true" />
							</el-form-item>
						</el-col>
						<el-col :span="12">
							<el-form-item label="通知类型" prop="tongzhileixing">
								<el-select class="list_sel" v-model="form.tongzhileixing" placeholder="通知类型" :disabled="true">
									<el-option label="预约成功通知" :value="1"></el-option>
									<el-option label="就诊前一天提醒" :value="2"></el-option>
									<el-option label="就诊当天提醒" :value="3"></el-option>
								</el-select>
							</el-form-item>
						</el-col>
						<el-col :span="24">
							<el-form-item label="通知内容" prop="tongzhineirong">
								<el-input class="list_inp" v-model="form.tongzhineirong" placeholder="通知内容"
                                type="textarea" :rows="4"
									:readonly="true" />
							</el-form-item>
						</el-col>
						<el-col :span="12">
							<el-form-item label="发送状态" prop="fasongzhuangtai">
								<el-select class="list_sel" v-model="form.fasongzhuangtai" placeholder="发送状态" :disabled="true">
									<el-option label="待发送" :value="0"></el-option>
									<el-option label="发送成功" :value="1"></el-option>
									<el-option label="发送失败" :value="2"></el-option>
								</el-select>
							</el-form-item>
						</el-col>
						<el-col :span="12">
							<el-form-item label="发送时间" prop="fasongshijian">
								<el-input class="list_inp" v-model="form.fasongshijian" placeholder="发送时间"
                                type="text"
									:readonly="true" />
							</el-form-item>
						</el-col>
						<el-col :span="12">
							<el-form-item label="重试次数" prop="chongshicishu">
								<el-input class="list_inp" v-model="form.chongshicishu" placeholder="重试次数"
                                type="text"
									:readonly="true" />
							</el-form-item>
						</el-col>
						<el-col :span="24" v-if="form.shibaiyuanyin">
							<el-form-item label="失败原因" prop="shibaiyuanyin">
								<el-input class="list_inp" v-model="form.shibaiyuanyin" placeholder="失败原因"
                                type="textarea" :rows="3"
									:readonly="true" style="color: #f56c6c;" />
							</el-form-item>
						</el-col>
					</el-row>
				</el-form>
			</div>
			<template #footer>
				<span class="formModel_btn_box">
					<el-button class="cancel_btn" @click="closeClick">关闭</el-button>
					<el-button v-if="form.fasongzhuangtai==2" class="confirm_btn" type="primary" @click="retryClick">
						重试发送
					</el-button>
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
	const disabledForm = ref({
        yuyuebianhao : false,
        yishengzhanghao : false,
        zhanghao : false,
        tongzhileixing : false,
        tongzhineirong : false,
        fasongzhuangtai : false,
        fasongshijian : false,
        shibaiyuanyin : false,
        chongshicishu : false,
        jiuzhenshijian : false,
	})
	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
    
	const rules = ref({
		yuyuebianhao: [
		],
		yishengzhanghao: [
		],
		zhanghao: [
		],
		tongzhileixing: [
		],
		tongzhineirong: [
		],
		fasongzhuangtai: [
		],
		fasongshijian: [
		],
		shibaiyuanyin: [
		],
		chongshicishu: [
		],
		jiuzhenshijian: [
		],
	})
	//表单验证
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')

	//获取唯一标识
	const getUUID =()=> {
      return new Date().getTime();
    }
	//重置
	const resetForm = () => {
		form.value = {
			yuyuebianhao: '',
			yishengzhanghao: '',
			zhanghao: '',
			tongzhileixing: '',
			tongzhineirong: '',
			fasongzhuangtai: 0,
			fasongshijian: '',
			shibaiyuanyin: '',
			chongshicishu: 0,
			jiuzhenshijian: '',
		}
	}
	//获取info
	const getInfo = ()=>{
		context?.$http({
			url: `${tableName}/info/${id.value}`,
			method: 'get'
		}).then(res => {
			let reg=new RegExp('../../../file','g')
			form.value = res.data.data
			formVisible.value = true
		})
	}
	//关闭
	const closeClick = () => {
		formVisible.value = false
	}

	//重试发送
	const retryClick = () => {
		context?.$http({
			url: `${tableName}/retry/${id.value}`,
			method: 'post'
		}).then(res => {
			context?.$toolUtil.message('已加入重试队列', 'success')
			emit('formModelChange')
			closeClick()
		})
	}

	//初始化
	const init = (formId=null,formType='add',row=null) => {
		resetForm()
		id.value = formId
		type.value = formType
		isAdd.value = formType=='add'?true:false
		if(formType=='info'){
			formTitle.value = '查看通知记录'
			getInfo()
		}
	}
	defineExpose({
		init
	})
</script>
<style lang="scss" scoped>
	.formModel_dialog{
		.formModel_form{
		}
	}
</style>
