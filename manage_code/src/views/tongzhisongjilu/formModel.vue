<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="60%" destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row >
					<el-col :span="12">
						<el-form-item label="通知编号" prop="tongzhibianhao">
							<el-input class="list_inp" v-model="form.tongzhibianhao" :readonly="true" placeholder="通知编号" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="预约编号" prop="yuyuebianhao">
							<el-input class="list_inp" v-model="form.yuyuebianhao" :readonly="true" placeholder="预约编号" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="医生账号" prop="yishengzhanghao">
							<el-input class="list_inp" v-model="form.yishengzhanghao" :readonly="true" placeholder="医生账号" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="用户账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" :readonly="true" placeholder="用户账号" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="手机号" prop="shouji">
							<el-input class="list_inp" v-model="form.shouji" :readonly="true" placeholder="手机号" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="通知类型" prop="tongzhileixing">
							<el-input class="list_inp" v-model="form.tongzhileixing" :readonly="true" placeholder="通知类型" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知内容" prop="tongzhineirong">
							<el-input class="list_inp" type="textarea" :rows="3" v-model="form.tongzhineirong" :readonly="true" placeholder="通知内容" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="计划发送时间" prop="jihuafasongshijian">
							<el-input class="list_inp" v-model="form.jihuafasongshijian" :readonly="true" placeholder="计划发送时间" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="实际发送时间" prop="shijifasongshijian">
							<el-input class="list_inp" v-model="form.shijifasongshijian" :readonly="true" placeholder="实际发送时间" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="发送状态" prop="fasongzhuangtai">
							<el-tag :type="getFasongStatusTag(form.fasongzhuangtai)">{{form.fasongzhuangtai}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="接收状态" prop="jieshouzhuangtai">
							<el-tag :type="getJieshouStatusTag(form.jieshouzhuangtai)">{{form.jieshouzhuangtai}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="重试次数" prop="zhongcishu">
							<el-input class="list_inp" v-model="form.zhongcishu" :readonly="true" placeholder="重试次数" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="最后重试时间" prop="zuizhongshijian">
							<el-input class="list_inp" v-model="form.zuizhongshijian" :readonly="true" placeholder="最后重试时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="错误信息" prop="cuowuxinxi">
							<el-input class="list_inp" type="textarea" :rows="2" v-model="form.cuowuxinxi" :readonly="true" placeholder="错误信息" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="处理状态" prop="chulizhuangtai">
							<el-tag :type="getChuliStatusTag(form.chulizhuangtai)">{{form.chulizhuangtai}}</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="处理人" prop="chuliren">
							<el-input class="list_inp" v-model="form.chuliren" :readonly="true" placeholder="处理人" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="处理时间" prop="chulishijian">
							<el-input class="list_inp" v-model="form.chulishijian" :readonly="true" placeholder="处理时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="处理备注" prop="chulibeizhu">
							<el-input class="list_inp" type="textarea" :rows="2" v-model="form.chulibeizhu" :readonly="true" placeholder="处理备注" />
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
	const formVisible = ref(false)
	const formTitle = ref('')
    const isAdd = ref(false)
    
	const rules = ref({})
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')

	const getFasongStatusTag = (status) => {
		const map = {
			'待发送': 'info',
			'发送中': 'warning',
			'发送成功': 'success',
			'发送失败': 'danger'
		}
		return map[status] || 'info'
	}

	const getJieshouStatusTag = (status) => {
		const map = {
			'未知': 'info',
			'已接收': 'success',
			'未接收': 'danger'
		}
		return map[status] || 'info'
	}

	const getChuliStatusTag = (status) => {
		const map = {
			'未处理': 'warning',
			'已处理': 'success',
			'已忽略': 'info'
		}
		return map[status] || 'info'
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
