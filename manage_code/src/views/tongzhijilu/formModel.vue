<template>
	<el-dialog :title="formTitle" v-model="formVisible" :before-close="handleClose" :append-to-body="true">
		<el-form :model="form" label-width="120px" :disabled="formDisabled">
			<el-form-item label="用户账号">
				<el-input v-model="form.zhanghao" readonly></el-input>
			</el-form-item>
			<el-form-item label="医生账号">
				<el-input v-model="form.yishengzhanghao" readonly></el-input>
			</el-form-item>
			<el-form-item label="通知类型">
				<el-tag v-if="form.tongzhileixing==1" type="success">预约成功</el-tag>
				<el-tag v-else-if="form.tongzhileixing==2" type="warning">前一天提醒</el-tag>
				<el-tag v-else-if="form.tongzhileixing==3" type="primary">当天提醒</el-tag>
				<el-tag v-else>未知</el-tag>
			</el-form-item>
			<el-form-item label="通知内容">
				<el-input type="textarea" v-model="form.tongzhineirong" :rows="4" readonly></el-input>
			</el-form-item>
			<el-form-item label="发送状态">
				<el-tag v-if="form.fasongzhuangtai==0" type="info">待发送</el-tag>
				<el-tag v-else-if="form.fasongzhuangtai==1" type="success">发送成功</el-tag>
				<el-tag v-else-if="form.fasongzhuangtai==2" type="danger">发送失败</el-tag>
			</el-form-item>
			<el-form-item label="计划发送时间">
				<el-input v-model="form.jihuafasongshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="实际发送时间">
				<el-input v-model="form.fasongshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="重试次数">
				<el-input v-model="form.zhongshicishu" readonly></el-input>
			</el-form-item>
			<el-form-item label="失败原因" v-if="form.fasongzhuangtai==2">
				<el-input type="textarea" v-model="form.shibaiyuanyin" :rows="3" readonly style="color: #F56C6C;"></el-input>
			</el-form-item>
			<el-form-item label="就诊时间">
				<el-input v-model="form.jiuzhenshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="创建时间">
				<el-input v-model="form.addtime" readonly></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="dialog-footer">
				<el-button @click="handleClose">关闭</el-button>
			</span>
		</template>
	</el-dialog>
</template>

<script setup>
import { ref, reactive, getCurrentInstance } from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties;
const tableName = 'tongzhijilu'
const formName = '通知记录'

const formVisible = ref(false)
const formTitle = ref('')
const formDisabled = ref(false)
const form = reactive({
	id: null,
	zhanghao: '',
	yishengzhanghao: '',
	tongzhileixing: null,
	tongzhineirong: '',
	fasongzhuangtai: null,
	jihuafasongshijian: '',
	fasongshijian: '',
	zhongshicishu: 0,
	shibaiyuanyin: '',
	jiuzhenshijian: '',
	addtime: ''
})

const init = (id, type) => {
	formVisible.value = true
	if (type === 'info') {
		formTitle.value = '查看' + formName
		formDisabled.value = true
		getInfo(id)
	}
}

const getInfo = (id) => {
	context.$http({
		url: `${tableName}/info/${id}`,
		method: 'get'
	}).then(res => {
		Object.assign(form, res.data.data)
	})
}

const handleClose = () => {
	formVisible.value = false
	resetForm()
}

const resetForm = () => {
	form.id = null
	form.zhanghao = ''
	form.yishengzhanghao = ''
	form.tongzhileixing = null
	form.tongzhineirong = ''
	form.fasongzhuangtai = null
	form.jihuafasongshijian = ''
	form.fasongshijian = ''
	form.zhongshicishu = 0
	form.shibaiyuanyin = ''
	form.jiuzhenshijian = ''
	form.addtime = ''
}

defineExpose({
	init
})
</script>

<style scoped>
</style>
