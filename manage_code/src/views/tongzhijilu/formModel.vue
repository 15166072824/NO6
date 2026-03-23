<template>
	<el-dialog :title="title" v-model="formVisible" :before-close="cancelClick" width="700px">
		<div class="form_view">
			<el-form :model="form" label-width="120px" ref="formRef">
				<el-form-item label="预约编号">
					<el-input v-model="form.yuyuebianhao" readonly></el-input>
				</el-form-item>
				<el-form-item label="医生账号">
					<el-input v-model="form.yishengzhanghao" readonly></el-input>
				</el-form-item>
				<el-form-item label="用户账号">
					<el-input v-model="form.zhanghao" readonly></el-input>
				</el-form-item>
				<el-form-item label="通知类型">
					<el-tag v-if="form.tongzhileixing==1" type="success">预约成功通知</el-tag>
					<el-tag v-else-if="form.tongzhileixing==2" type="warning">就诊前一天提醒</el-tag>
					<el-tag v-else-if="form.tongzhileixing==3" type="danger">就诊当天提醒</el-tag>
					<span v-else>-</span>
				</el-form-item>
				<el-form-item label="通知内容">
					<el-input type="textarea" :rows="4" v-model="form.tongzhineirong" readonly></el-input>
				</el-form-item>
				<el-form-item label="发送状态">
					<el-tag v-if="form.fasongzhuangtai==0" type="info">待发送</el-tag>
					<el-tag v-else-if="form.fasongzhuangtai==1" type="success">发送成功</el-tag>
					<el-tag v-else-if="form.fasongzhuangtai==2" type="danger">发送失败</el-tag>
					<span v-else>-</span>
				</el-form-item>
				<el-form-item label="发送时间">
					<el-input v-model="form.fasongshijian" readonly></el-input>
				</el-form-item>
				<el-form-item label="重试次数">
					<el-input v-model="form.chongshicishu" readonly></el-input>
				</el-form-item>
				<el-form-item label="接收状态">
					<el-tag v-if="form.jieshouzhuangtai==0" type="info">未接收</el-tag>
					<el-tag v-else-if="form.jieshouzhuangtai==1" type="warning">已接收</el-tag>
					<el-tag v-else-if="form.jieshouzhuangtai==2" type="success">已读</el-tag>
					<span v-else>-</span>
				</el-form-item>
				<el-form-item label="接收时间">
					<el-input v-model="form.jieshoushijian" readonly></el-input>
				</el-form-item>
				<el-form-item label="就诊时间">
					<el-input v-model="form.jiuzhenshijian" readonly></el-input>
				</el-form-item>
				<el-form-item label="失败原因" v-if="form.shibaiyuanyin">
					<el-input type="textarea" :rows="3" v-model="form.shibaiyuanyin" readonly style="color: #f56c6c;"></el-input>
				</el-form-item>
			</el-form>
		</div>
		<template #footer>
			<span class="dialog-footer">
				<el-button @click="cancelClick">关闭</el-button>
				<el-button type="warning" v-if="form.fasongzhuangtai==2" @click="retryClick">重试发送</el-button>
			</span>
		</template>
	</el-dialog>
</template>

<script setup>
import { ref, reactive, getCurrentInstance, nextTick } from 'vue'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['formModelChange'])
const context = getCurrentInstance()?.appContext.config.globalProperties
const formVisible = ref(false)
const form = ref({})
const title = ref('通知详情')
const formRef = ref(null)
const tableName = 'tongzhijilu'

// 初始化
const init = (id, type = 'info') => {
	form.value = {}
	if (id) {
		context.$http({
			url: `${tableName}/info/${id}`,
			method: 'get'
		}).then(res => {
			form.value = res.data.data
			formVisible.value = true
		})
	} else {
		formVisible.value = true
	}
}

// 取消
const cancelClick = () => {
	formVisible.value = false
	form.value = {}
}

// 重试
const retryClick = () => {
	context.$http({
		url: `${tableName}/retry/${form.value.id}`,
		method: 'post'
	}).then(res => {
		ElMessage.success('重试成功')
		formVisible.value = false
		// 触发父组件刷新
		emit('formModelChange')
	})
}

// 暴露方法
defineExpose({
	init
})
</script>

<style scoped lang="scss">
.form_view {
	padding: 20px;
}
</style>
