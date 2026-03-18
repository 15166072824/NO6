<template>
	<el-dialog :title="title" v-model="formVisible" :before-close="clearForm" width="60%">
		<el-form ref="formRef" :model="form" label-width="120px">
			<el-form-item label="预约编号" prop="yuyuebianhao">
				<el-input v-model="form.yuyuebianhao" placeholder="预约编号" readonly></el-input>
			</el-form-item>
			<el-form-item label="医生账号" prop="yishengzhanghao">
				<el-input v-model="form.yishengzhanghao" placeholder="医生账号" readonly></el-input>
			</el-form-item>
			<el-form-item label="用户账号" prop="zhanghao">
				<el-input v-model="form.zhanghao" placeholder="用户账号" readonly></el-input>
			</el-form-item>
			<el-form-item label="通知类型" prop="tongzhileixing">
				<el-select v-model="form.tongzhileixing" placeholder="通知类型" disabled style="width: 100%">
					<el-option label="预约成功通知" :value="1"></el-option>
					<el-option label="就诊前一天提醒" :value="2"></el-option>
					<el-option label="就诊前一小时提醒" :value="3"></el-option>
					<el-option label="就诊当天提醒" :value="4"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="通知内容" prop="tongzhineirong">
				<el-input v-model="form.tongzhineirong" type="textarea" :rows="4" placeholder="通知内容" readonly></el-input>
			</el-form-item>
			<el-form-item label="发送状态" prop="fasongzhuangtai">
				<el-select v-model="form.fasongzhuangtai" placeholder="发送状态" disabled style="width: 100%">
					<el-option label="待发送" :value="0"></el-option>
					<el-option label="发送成功" :value="1"></el-option>
					<el-option label="发送失败" :value="2"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="计划发送时间" prop="jihuafasongshijian">
				<el-input v-model="form.jihuafasongshijian" placeholder="计划发送时间" readonly></el-input>
			</el-form-item>
			<el-form-item label="实际发送时间" prop="shijifasongshijian">
				<el-input v-model="form.shijifasongshijian" placeholder="实际发送时间" readonly></el-input>
			</el-form-item>
			<el-form-item label="重试次数" prop="chongshicishu">
				<el-input v-model="form.chongshicishu" placeholder="重试次数" readonly></el-input>
			</el-form-item>
			<el-form-item label="失败原因" prop="shibaiyuanyin" v-if="form.fasongzhuangtai==2">
				<el-input v-model="form.shibaiyuanyin" type="textarea" :rows="2" placeholder="失败原因" readonly></el-input>
			</el-form-item>
			<el-form-item label="就诊时间" prop="jiuzhenshijian">
				<el-input v-model="form.jiuzhenshijian" placeholder="就诊时间" readonly></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="formModel_btn_box">
				<el-button class="cancel_btn" @click="clearForm">取消</el-button>
				<el-button class="confirm_btn" type="warning" @click="retry" v-if="form.fasongzhuangtai==2">重试发送</el-button>
			</span>
		</template>
	</el-dialog>
</template>
<script setup>
import {
	ref,
	reactive,
	getCurrentInstance,
	nextTick
} from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties;
const emit = defineEmits(['formModelChange'])

//表单
const form = ref({
	yuyuebianhao: '',
	yishengzhanghao: '',
	zhanghao: '',
	tongzhileixing: 1,
	tongzhineirong: '',
	fasongzhuangtai: 0,
	jihuafasongshijian: '',
	shijifasongshijian: '',
	chongshicishu: 0,
	shibaiyuanyin: '',
	jiuzhenshijian: ''
})

const formRef = ref(null)
const formVisible = ref(false)
const title = ref('')
const tableName = 'tongzhijilu'

// 初始化
const init = (id, type) => {
	formVisible.value = true
	if (type == 'info') {
		title.value = '查看通知发送记录'
	} else if (type == 'edit') {
		title.value = '编辑通知发送记录'
	}
	if (id) {
		getInfo(id)
	}
}

// 获取详情
const getInfo = (id) => {
	context?.$http({
		url: `${tableName}/info/${id}`,
		method: 'get'
	}).then(res => {
		if (res.data.code == 0) {
			form.value = res.data.data
		}
	})
}

// 关闭表单
const clearForm = () => {
	formVisible.value = false
	form.value = {
		yuyuebianhao: '',
		yishengzhanghao: '',
		zhanghao: '',
		tongzhileixing: 1,
		tongzhineirong: '',
		fasongzhuangtai: 0,
		jihuafasongshijian: '',
		shijifasongshijian: '',
		chongshicishu: 0,
		shibaiyuanyin: '',
		jiuzhenshijian: ''
	}
}

// 重试发送
const retry = () => {
	context?.$http({
		url: `${tableName}/retry/${form.value.id}`,
		method: 'post'
	}).then(res => {
		if (res.data.code == 0) {
			context?.$toolUtil.message(res.data.msg, 'success', () => {
				clearForm()
				emit('formModelChange')
			})
		} else {
			context?.$toolUtil.message(res.data.msg, 'error')
		}
	})
}

defineExpose({
	init,
	clearForm
})
</script>
<style lang="scss" scoped>
.formModel_btn_box {
	display: flex;
	justify-content: center;
	.cancel_btn {
		margin-right: 20px;
	}
	.confirm_btn {
	}
}
</style>
