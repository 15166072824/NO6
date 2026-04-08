<template>
	<el-dialog :title="!form.id?'新增':'修改'" v-model="visible" :before-close="handleClose">
		<el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
			<el-form-item label="预约编号" prop="yuyuebianhao">
				<el-input v-model="form.yuyuebianhao" placeholder="预约编号"></el-input>
			</el-form-item>
			<el-form-item label="通知类型" prop="tongzhileixing">
				<el-select v-model="form.tongzhileixing" placeholder="请选择通知类型">
					<el-option label="预约成功通知" :value="1"></el-option>
					<el-option label="就诊前24小时提醒" :value="2"></el-option>
					<el-option label="就诊前1小时提醒" :value="3"></el-option>
					<el-option label="就诊前15分钟提醒" :value="4"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="通知内容" prop="tongzhineirong">
				<el-input type="textarea" v-model="form.tongzhineirong" rows="4" placeholder="通知内容"></el-input>
			</el-form-item>
			<el-form-item label="用户账号" prop="zhanghao">
				<el-input v-model="form.zhanghao" placeholder="用户账号"></el-input>
			</el-form-item>
			<el-form-item label="用户手机" prop="shouji">
				<el-input v-model="form.shouji" placeholder="用户手机"></el-input>
			</el-form-item>
			<el-form-item label="医生账号" prop="yishengzhanghao">
				<el-input v-model="form.yishengzhanghao" placeholder="医生账号"></el-input>
			</el-form-item>
			<el-form-item label="就诊时间" prop="jiuzhenshijian">
				<el-date-picker v-model="form.jiuzhenshijian" type="datetime" placeholder="选择就诊时间"></el-date-picker>
			</el-form-item>
			<el-form-item label="计划发送时间" prop="jihuafasongshijian">
				<el-date-picker v-model="form.jihuafasongshijian" type="datetime" placeholder="选择计划发送时间"></el-date-picker>
			</el-form-item>
			<el-form-item label="发送状态" prop="fasongzhuangtai">
				<el-select v-model="form.fasongzhuangtai" placeholder="请选择发送状态">
					<el-option label="待发送" :value="0"></el-option>
					<el-option label="发送成功" :value="1"></el-option>
					<el-option label="发送失败" :value="2"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="接收状态" prop="jieshouzhuangtai">
				<el-select v-model="form.jieshouzhuangtai" placeholder="请选择接收状态">
					<el-option label="未接收" :value="0"></el-option>
					<el-option label="已接收" :value="1"></el-option>
					<el-option label="已读" :value="2"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="失败原因" prop="shibaiyuanyin">
				<el-input type="textarea" v-model="form.shibaiyuanyin" rows="2" placeholder="失败原因"></el-input>
			</el-form-item>
			<el-form-item label="处理状态" prop="chulizhuangtai">
				<el-select v-model="form.chulizhuangtai" placeholder="请选择处理状态">
					<el-option label="未处理" :value="0"></el-option>
					<el-option label="处理中" :value="1"></el-option>
					<el-option label="已处理" :value="2"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="处理备注" prop="chulibeizhu">
				<el-input type="textarea" v-model="form.chulibeizhu" rows="3" placeholder="处理备注"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="handleClose">取消</el-button>
			<el-button type="primary" @click="submitForm">确定</el-button>
		</template>
	</el-dialog>
</template>
<script setup>
import { ref, reactive, getCurrentInstance, nextTick } from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties
const emit = defineEmits(['formModelChange'])

const visible = ref(false)
const formRef = ref(null)
const form = reactive({
	id: null,
	yuyuebianhao: '',
	tongzhileixing: 1,
	tongzhineirong: '',
	zhanghao: '',
	shouji: '',
	yishengzhanghao: '',
	jiuzhenshijian: null,
	jihuafasongshijian: null,
	fasongzhuangtai: 0,
	jieshouzhuangtai: 0,
	shibaiyuanyin: '',
	chulizhuangtai: 0,
	chulibeizhu: ''
})

const rules = {
	yuyuebianhao: [{ required: true, message: '请输入预约编号', trigger: 'blur' }],
	tongzhileixing: [{ required: true, message: '请选择通知类型', trigger: 'change' }],
	zhanghao: [{ required: true, message: '请输入用户账号', trigger: 'blur' }],
	shouji: [{ required: true, message: '请输入用户手机', trigger: 'blur' }]
}

const init = (id = null, type = 'add') => {
	visible.value = true
	nextTick(() => {
		formRef.value?.resetFields()
		if (id) {
			// 获取详情
			context.$http({
				url: `tongzhijilu/info/${id}`,
				method: 'get'
			}).then(res => {
				Object.assign(form, res.data.data)
			})
		} else {
			// 新增
			Object.assign(form, {
				id: null,
				yuyuebianhao: '',
				tongzhileixing: 1,
				tongzhineirong: '',
				zhanghao: '',
				shouji: '',
				yishengzhanghao: '',
				jiuzhenshijian: null,
				jihuafasongshijian: null,
				fasongzhuangtai: 0,
				jieshouzhuangtai: 0,
				shibaiyuanyin: '',
				chulizhuangtai: 0,
				chulibeizhu: ''
			})
		}
	})
}

const handleClose = () => {
	visible.value = false
	formRef.value?.resetFields()
}

const submitForm = () => {
	formRef.value.validate(valid => {
		if (valid) {
			const url = form.id ? 'tongzhijilu/update' : 'tongzhijilu/save'
			context.$http({
				url: url,
				method: 'post',
				data: form
			}).then(res => {
				context?.$toolUtil.message(form.id ? '修改成功' : '新增成功', 'success')
				visible.value = false
				emit('formModelChange')
			})
		}
	})
}

defineExpose({
	init
})
</script>
