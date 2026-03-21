<template>
	<el-dialog :title="formTitle" v-model="formVisible" width="70%">
		<el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="预约编号" prop="yuyuebianhao">
						<el-input v-model="form.yuyuebianhao" placeholder="预约编号" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="通知类型" prop="tongzhileixingmingcheng">
						<el-input v-model="form.tongzhileixingmingcheng" placeholder="通知类型" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="用户账号" prop="zhanghao">
						<el-input v-model="form.zhanghao" placeholder="用户账号" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="用户手机" prop="shouji">
						<el-input v-model="form.shouji" placeholder="用户手机" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="医生账号" prop="yishengzhanghao">
						<el-input v-model="form.yishengzhanghao" placeholder="医生账号" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="就诊时间" prop="jiuzhenshijian">
						<el-input v-model="form.jiuzhenshijian" placeholder="就诊时间" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="通知内容" prop="tongzhineirong">
				<el-input type="textarea" v-model="form.tongzhineirong" rows="4" placeholder="通知内容" :disabled="true"></el-input>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="发送状态" prop="fasongzhuangtai">
						<el-select v-model="form.fasongzhuangtai" placeholder="发送状态" :disabled="true" style="width: 100%">
							<el-option label="待发送" :value="0"></el-option>
							<el-option label="发送成功" :value="1"></el-option>
							<el-option label="发送失败" :value="2"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="发送时间" prop="fasongshijian">
						<el-input v-model="form.fasongshijian" placeholder="发送时间" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="重试次数" prop="chongshicishu">
						<el-input v-model="retryCountDisplay" placeholder="重试次数" :disabled="true"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="处理状态" prop="chulizhuangtai">
						<el-select v-model="form.chulizhuangtai" placeholder="处理状态" :disabled="true" style="width: 100%">
							<el-option label="未处理" :value="0"></el-option>
							<el-option label="已处理" :value="1"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="失败原因" prop="shibaiyuanyin" v-if="form.fasongzhuangtai === 2">
				<el-input type="textarea" v-model="form.shibaiyuanyin" rows="3" placeholder="失败原因" :disabled="true" style="color: red;"></el-input>
			</el-form-item>
			<el-form-item label="处理备注" prop="chulibeizhu" v-if="form.chulizhuangtai === 1">
				<el-input type="textarea" v-model="form.chulibeizhu" rows="3" placeholder="处理备注" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="处理时间" prop="chulishijian" v-if="form.chulizhuangtai === 1">
				<el-input v-model="form.chulishijian" placeholder="处理时间" :disabled="true"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="formModel_btn_box">
				<el-button class="cancel_btn" @click="formVisible=false">取消</el-button>
				<el-button class="confirm_btn" type="primary" @click="submit" v-if="type=='edit'">确定</el-button>
			</span>
		</template>
	</el-dialog>
</template>
<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance,
		nextTick,
		computed
	} from 'vue'
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const emit = defineEmits(['formModelChange'])
	//基础信息
	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	//基础信息
	//表单
	const form = reactive({
		id: null,
		yuyuebianhao: '',
		tongzhileixing: null,
		tongzhileixingmingcheng: '',
		zhanghao: '',
		shouji: '',
		yishengzhanghao: '',
		jiuzhenshijian: '',
		tongzhineirong: '',
		fasongzhuangtai: 0,
		fasongshijian: '',
		shibaiyuanyin: '',
		chongshicishu: 0,
		zuidachongshicishu: 3,
		chulizhuangtai: 0,
		chulibeizhu: '',
		chulishijian: ''
	})
	const formRef = ref(null)
	const formVisible = ref(false)
	const formTitle = ref('')
	const type = ref('')
	const rules = ref({})
	//表单

	// 重试次数显示
	const retryCountDisplay = computed(() => {
		return `${form.chongshicishu}/${form.zuidachongshicishu}`
	})

	//初始化
	const init = (id=null,type='') => {
		formVisible.value = true
		formTitle.value = type=='edit'?'修改'+formName:type=='info'?'查看'+formName:'新增'+formName
		if(type=='edit'||type=='info'){
			getInfo(id)
		}
		type.value = type
	}
	// 获取详情
	const getInfo = (id) => {
		context?.$http({
			url: `${tableName}/info/${id}`,
			method: 'get'
		}).then(res => {
			if(res.data && res.data.code === 0){
				Object.assign(form, res.data.data)
			}
		})
	}
	//提交
	const submit = () => {
		formRef.value.validate((valid) => {
			if (valid) {
				context?.$http({
					url: `${tableName}/update`,
					method: 'post',
					data: form
				}).then(res => {
					if(res.data.code === 0){
						context?.$toolUtil.message('修改成功', 'success')
						formVisible.value = false
						emit('formModelChange')
					}else{
						context?.$toolUtil.message(res.data.msg, 'error')
					}
				})
			}
		})
	}
	defineExpose({
		init
	})
</script>
<style scoped lang="scss">
</style>
